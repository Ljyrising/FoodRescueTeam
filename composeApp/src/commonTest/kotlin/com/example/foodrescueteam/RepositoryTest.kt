package com.example.foodrescueteam

import com.example.foodrescueteam.data.local.RecipeCacheCodec
import com.example.foodrescueteam.data.local.StorageKeys
import com.example.foodrescueteam.data.remote.TheMealDbMapper
import com.example.foodrescueteam.data.repository.CoreLoadResult
import com.example.foodrescueteam.data.repository.CoreRepository
import com.example.foodrescueteam.data.repository.DetailOutcome
import com.example.foodrescueteam.data.repository.OpResult
import com.example.foodrescueteam.data.repository.PlanOutcomeStatus
import com.example.foodrescueteam.data.repository.ProductLookupResult
import com.example.foodrescueteam.data.repository.ProductRepository
import com.example.foodrescueteam.data.repository.RecipeRepository
import com.example.foodrescueteam.domain.model.AppSnapshot
import com.example.foodrescueteam.domain.model.FoodItem
import com.example.foodrescueteam.domain.model.FoodStatus
import com.example.foodrescueteam.domain.model.ProductMemory
import com.example.foodrescueteam.domain.model.QueryStatus
import com.example.foodrescueteam.domain.model.RecipeCache
import com.example.foodrescueteam.domain.model.RecipeSummary
import com.example.foodrescueteam.domain.model.RecordAction
import com.example.foodrescueteam.domain.model.StorageLocation
import com.example.foodrescueteam.domain.rules.DateMath
import com.example.foodrescueteam.domain.rules.ExpiryRules
import com.example.foodrescueteam.domain.rules.LocalDayParts
import com.example.foodrescueteam.platform.DateProvider
import com.example.foodrescueteam.platform.HttpEngine
import com.example.foodrescueteam.platform.HttpResult
import com.example.foodrescueteam.platform.IdGenerator
import com.example.foodrescueteam.platform.LocalStore
import com.example.foodrescueteam.platform.NetworkException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

// ---------- 测试替身 ----------

private class FakeLocalStore : LocalStore {
    val data = LinkedHashMap<String, String>()
    var failReads = false
    var failWrites = false
    var failDeletes = false
    var writes = 0
    val deleted = ArrayList<String>()

    override suspend fun read(key: String): String? {
        if (failReads) throw Exception("read boom")
        return data[key]
    }

    override suspend fun write(key: String, value: String) {
        if (failWrites) throw Exception("write boom")
        writes += 1
        data[key] = value
    }

    override suspend fun delete(key: String) {
        if (failDeletes) throw Exception("delete boom")
        deleted.add(key)
        data.remove(key)
    }
}

private class FixedDateProvider(
    private val millis: Long = 1_749_600_000_000L, // 2025-06-10 前后，仅作为固定时间戳
    private val today: Long = DateMath.daysFromCivil(2025, 6, 10),
) : DateProvider {
    override fun nowMillis(): Long = millis
    override fun todayEpochDay(): Long = today
    override fun localParts(epochMillis: Long): LocalDayParts = LocalDayParts(2025, 6, 10, 12, 0)
}

private class SeqIdGenerator : IdGenerator {
    private var n = 0
    override fun nextId(): String {
        n += 1
        return "id-$n"
    }
}

private class FakeHttpEngine(
    private val handler: (String) -> HttpResult,
) : HttpEngine {
    private val mutex = Mutex()
    val requests = ArrayList<String>()
    override suspend fun get(url: String, headers: Map<String, String>): HttpResult {
        // 菜谱查询在 Dispatchers.Default 上并行执行，记录请求需互斥
        mutex.withLock { requests.add(url) }
        return handler(url)
    }
}

private fun ok(body: String) = HttpResult(200, body.encodeToByteArray())

private fun sampleFood(
    id: String,
    name: String,
    daysLeft: Long,
    today: Long = DateMath.daysFromCivil(2025, 6, 10),
) = FoodItem(
    id = id,
    name = name,
    category = "其他",
    quantity = 1.0,
    unit = "份",
    location = StorageLocation.REFRIGERATED,
    expiryEpochDay = today + daysLeft,
    createdAt = 1_700_000_000_000L,
)

class RepositoryTest {

    private val today = DateMath.daysFromCivil(2025, 6, 10)

    // ==================== CoreRepository ====================

    @Test
    fun coreLoadsEmptyThenPersistsFoodAndMemory() = runTest {
        val store = FakeLocalStore()
        val core = CoreRepository(store, FixedDateProvider(), SeqIdGenerator())

        val loaded = core.load()
        assertIs<CoreLoadResult.Ready>(loaded)
        assertEquals(AppSnapshot.EMPTY, core.currentSnapshot())

        val food = sampleFood("f1", "鸡蛋", 2)
        val memory = ProductMemory(
            barcode = "6901234567890",
            name = "鲜鸡蛋",
            brand = "某品牌",
            specification = "10枚",
            category = "蛋类",
            imageUrl = "",
            shelfLifeDays = 30,
            updatedAt = 1_700_000_000_000L,
        )
        assertEquals(OpResult.Success, core.saveFood(food, memory))
        assertNotNull(store.data[StorageKeys.SNAPSHOT])

        // 用同一份存储重新加载，数据一致
        val reloaded = CoreRepository(store, FixedDateProvider(), SeqIdGenerator())
        assertIs<CoreLoadResult.Ready>(reloaded.load())
        val snapshot = reloaded.currentSnapshot()!!
        assertEquals(listOf(food), snapshot.foods)
        assertEquals(listOf(memory), snapshot.productMemories)
        assertEquals(memory, reloaded.findProductMemory("6901234567890"))

        // 再次保存同 id 为编辑而非新增
        assertEquals(OpResult.Success, core.saveFood(food.copy(name = "土鸡蛋"), null))
        assertEquals(listOf("土鸡蛋"), core.currentSnapshot()!!.foods.map { it.name })
        assertEquals(1, core.currentSnapshot()!!.productMemories.size)
    }

    @Test
    fun writeFailureKeepsPreviousSnapshot() = runTest {
        val store = FakeLocalStore()
        val core = CoreRepository(store, FixedDateProvider(), SeqIdGenerator())
        core.load()
        val food = sampleFood("f1", "牛奶", 1)
        core.saveFood(food, null)
        val persistedBefore = store.data[StorageKeys.SNAPSHOT]
        val snapshotBefore = core.currentSnapshot()

        store.failWrites = true
        val result = core.saveFood(food.copy(name = "酸奶"), null)
        assertIs<OpResult.Failure>(result)
        assertContains(result.message, "保存失败")
        assertEquals(snapshotBefore, core.currentSnapshot())
        assertEquals(persistedBefore, store.data[StorageKeys.SNAPSHOT])
        assertEquals("牛奶", core.currentSnapshot()!!.foods.single().name)
    }

    @Test
    fun handledActionsGenerateRecordsAndCompleteRescueIsAtomic() = runTest {
        val store = FakeLocalStore()
        val core = CoreRepository(store, FixedDateProvider(), SeqIdGenerator())
        core.load()
        core.saveFood(sampleFood("a", "鸡蛋", 0), null)
        core.saveFood(sampleFood("b", "番茄", 1), null)
        core.saveFood(sampleFood("c", "牛奶", 2), null)

        // 丢弃生成一条记录
        assertEquals(OpResult.Success, core.markDiscarded("c"))
        val afterDiscard = core.currentSnapshot()!!
        assertEquals(FoodStatus.DISCARDED, afterDiscard.foods.first { it.id == "c" }.status)
        val discardRecord = afterDiscard.rescueRecords.single()
        assertEquals(RecordAction.DISCARDED, discardRecord.action)
        assertEquals("牛奶", discardRecord.foodName)
        // 已处理食材不能再次处理
        assertIs<OpResult.Failure>(core.markEaten("c"))

        // 完成救援：一次写入，勾选两种食材生成两条记录
        val writesBefore = store.writes
        assertEquals(OpResult.Success, core.completeRescue(listOf("a", "b"), "52772", "Teriyaki"))
        assertEquals(writesBefore + 1, store.writes)
        val afterRescue = core.currentSnapshot()!!
        assertEquals(FoodStatus.RESCUED, afterRescue.foods.first { it.id == "a" }.status)
        assertEquals(FoodStatus.RESCUED, afterRescue.foods.first { it.id == "b" }.status)
        assertEquals(FoodStatus.DISCARDED, afterRescue.foods.first { it.id == "c" }.status)
        val rescueRecords = afterRescue.rescueRecords.filter { it.action == RecordAction.RESCUED }
        assertEquals(listOf("鸡蛋", "番茄"), rescueRecords.map { it.foodName })
        assertTrue(rescueRecords.all { it.recipeId == "52772" && it.recipeName == "Teriyaki" })
        assertEquals(3, afterRescue.rescueRecords.size)

        // 非在库食材无法再次完成救援；空选择被拒绝
        assertIs<OpResult.Failure>(core.completeRescue(listOf("a"), "1", "X"))
        assertIs<OpResult.Failure>(core.completeRescue(emptyList(), "1", "X"))

        // 重启后记录与状态仍在
        val reloaded = CoreRepository(store, FixedDateProvider(), SeqIdGenerator())
        reloaded.load()
        assertEquals(afterRescue, reloaded.currentSnapshot())
    }

    @Test
    fun corruptedOrFutureDataIsRecoverableWithoutClearingStore() = runTest {
        val store = FakeLocalStore()
        store.data[StorageKeys.SNAPSHOT] = "{broken"
        val core = CoreRepository(store, FixedDateProvider(), SeqIdGenerator())
        val result = core.load()
        assertIs<CoreLoadResult.RecoverableError>(result)
        assertContains(result.message, "损坏")
        assertEquals("{broken", store.data[StorageKeys.SNAPSHOT])

        store.data[StorageKeys.SNAPSHOT] =
            """{"schemaVersion":99,"foods":[],"productMemories":[],"rescueRecords":[],"settings":{"expiryThresholdDays":3}}"""
        val future = core.load()
        assertIs<CoreLoadResult.RecoverableError>(future)
        assertContains(future.message, "版本")
    }

    @Test
    fun readFailureReturnsRecoverableError() = runTest {
        val store = FakeLocalStore()
        store.failReads = true
        val core = CoreRepository(store, FixedDateProvider(), SeqIdGenerator())
        assertIs<CoreLoadResult.RecoverableError>(core.load())
    }

    @Test
    fun thresholdValidatesRangeAndPersists() = runTest {
        val store = FakeLocalStore()
        val core = CoreRepository(store, FixedDateProvider(), SeqIdGenerator())
        core.load()
        assertIs<OpResult.Failure>(core.updateThreshold(0))
        assertIs<OpResult.Failure>(core.updateThreshold(8))
        assertEquals(3, core.currentSnapshot()!!.settings.expiryThresholdDays)

        assertEquals(OpResult.Success, core.updateThreshold(7))
        assertEquals(7, core.currentSnapshot()!!.settings.expiryThresholdDays)
        val reloaded = CoreRepository(store, FixedDateProvider(), SeqIdGenerator())
        reloaded.load()
        assertEquals(7, reloaded.currentSnapshot()!!.settings.expiryThresholdDays)
    }

    @Test
    fun demoImportAndRestoreKeepMemoriesAndSettings() = runTest {
        val store = FakeLocalStore()
        val core = CoreRepository(store, FixedDateProvider(), SeqIdGenerator())
        core.load()
        core.updateThreshold(5)
        val memory = ProductMemory("6901234567890", "鲜鸡蛋", "品牌", "10枚", "蛋类", "", 30, 1L)
        core.saveFood(sampleFood("custom", "自制辣酱", 1), memory)
        core.markEaten("custom")

        // 导入演示食材：追加而非替换
        assertEquals(OpResult.Success, core.importDemoFoods())
        val afterImport = core.currentSnapshot()!!
        assertEquals(9, afterImport.foods.size)
        assertEquals(8, afterImport.foods.count { it.name != "自制辣酱" })
        val demo = afterImport.foods.filter { it.name != "自制辣酱" }
        assertEquals(today - 1, demo.first { it.name == "菠菜" }.expiryEpochDay)
        assertEquals(today, demo.first { it.name == "番茄" }.expiryEpochDay)
        assertEquals(today + 2, demo.first { it.name == "鸡蛋" }.expiryEpochDay)
        // 1 种已过期、1 种今天到期
        assertEquals(1, ExpiryRules.expiredCount(demo, today))
        assertEquals(1, ExpiryRules.todayExpiringCount(demo, today))

        // 恢复演示数据：替换全部食材、清空记录，但保留记忆与设置
        assertEquals(OpResult.Success, core.restoreDemoData())
        val restored = core.currentSnapshot()!!
        assertEquals(8, restored.foods.size)
        assertTrue(restored.rescueRecords.isEmpty())
        assertEquals(listOf(memory), restored.productMemories)
        assertEquals(5, restored.settings.expiryThresholdDays)
    }

    // ==================== RecipeRepository ====================

    private fun candidateFoods() = listOf(
        sampleFood("egg", "鸡蛋", 0),
        sampleFood("tomato", "番茄", 1),
        sampleFood("milk", "牛奶", 2),
    )

    @Test
    fun partialFailureKeepsOtherResultsAndWritesCache() = runTest {
        val store = FakeLocalStore()
        val engine = FakeHttpEngine { url ->
            when {
                url == TheMealDbMapper.filterUrl("egg") ->
                    ok("""{"meals":[{"idMeal":"1","strMeal":"Egg Fried Rice","strMealThumb":"","strCategory":"Main"}]}""")
                url == TheMealDbMapper.filterUrl("tomato") -> throw NetworkException("网络不可用")
                url == TheMealDbMapper.filterUrl("milk") ->
                    ok("""{"meals":[{"idMeal":"2","strMeal":"Milk Pudding","strMealThumb":"","strCategory":"Dessert"}]}""")
                else -> error("unexpected url $url")
            }
        }
        val repo = RecipeRepository(engine, store, FixedDateProvider())
        val candidates = ExpiryRules.rescueCandidates(candidateFoods(), today, 3)
        val statuses = LinkedHashMap<String, QueryStatus>()

        val outcome = repo.generatePlan(candidates, 3) { id, status -> statuses[id] = status }

        assertEquals(PlanOutcomeStatus.PARTIAL_SUCCESS, outcome.status)
        assertEquals(listOf("番茄"), outcome.failedFoodNames)
        assertEquals(listOf("tomato"), outcome.failedFoodIds)
        assertEquals(listOf("1", "2"), outcome.recipes.map { it.id })
        assertEquals(4, outcome.recipes[0].urgencyScore) // 鸡蛋：3 - 0 + 1
        assertEquals(2, outcome.recipes[1].urgencyScore) // 牛奶：3 - 2 + 1
        assertEquals(QueryStatus.SUCCESS, statuses["egg"])
        assertEquals(QueryStatus.FAILED, statuses["tomato"])
        assertEquals(QueryStatus.SUCCESS, statuses["milk"])
        assertEquals(3, engine.requests.size)

        val cached = repo.readCache()
        assertNotNull(cached)
        assertEquals(listOf("egg", "tomato", "milk"), cached.ingredientKeys)
        assertEquals(listOf("1", "2"), cached.recipes.map { it.id })
        assertEquals(cached.cachedAt, outcome.cachedAt)
    }

    @Test
    fun allFailedFallsBackToExistingCacheWithoutOverwriting() = runTest {
        val store = FakeLocalStore()
        val cached = RecipeCache(
            ingredientKeys = listOf("egg"),
            recipes = listOf(
                RecipeSummary(
                    id = "cached-1", name = "Cached Omelette", imageUrl = "", category = "",
                    matchedFoodIds = listOf("egg"), matchedFoodNames = listOf("鸡蛋"),
                    matchedIngredientKeys = listOf("egg"), urgencyScore = 4,
                ),
            ),
            cachedAt = 1_600_000_000_000L,
        )
        store.data[StorageKeys.RECIPE_CACHE] = RecipeCacheCodec.encode(cached)
        val engine = FakeHttpEngine { throw NetworkException("网络不可用") }
        val repo = RecipeRepository(engine, store, FixedDateProvider())

        val outcome = repo.generatePlan(
            ExpiryRules.rescueCandidates(candidateFoods(), today, 3),
            3,
        ) { _, _ -> }

        assertEquals(PlanOutcomeStatus.OFFLINE_CACHE, outcome.status)
        assertEquals(cached.recipes, outcome.recipes)
        assertEquals(cached.cachedAt, outcome.cachedAt)
        assertEquals(3, outcome.failedFoodNames.size)
        // 原缓存未被覆盖
        assertEquals(RecipeCacheCodec.encode(cached), store.data[StorageKeys.RECIPE_CACHE])
    }

    @Test
    fun allFailedWithoutCacheReportsFailure() = runTest {
        val store = FakeLocalStore()
        val engine = FakeHttpEngine { HttpResult(503, "busy".encodeToByteArray()) }
        val repo = RecipeRepository(engine, store, FixedDateProvider())

        val outcome = repo.generatePlan(
            ExpiryRules.rescueCandidates(candidateFoods(), today, 3),
            3,
        ) { _, _ -> }

        assertEquals(PlanOutcomeStatus.FAILED, outcome.status)
        assertTrue(outcome.recipes.isEmpty())
        assertNull(store.data[StorageKeys.RECIPE_CACHE])
    }

    @Test
    fun clearCacheDeletesOnlyRecipeCache() = runTest {
        val store = FakeLocalStore()
        val core = CoreRepository(store, FixedDateProvider(), SeqIdGenerator())
        core.load()
        core.saveFood(sampleFood("egg", "鸡蛋", 0), null)
        val repo = RecipeRepository(FakeHttpEngine { ok("""{"meals":[]}""") }, store, FixedDateProvider())
        store.data[StorageKeys.RECIPE_CACHE] = """{"ingredientKeys":[],"recipes":[],"cachedAt":1}"""
        val coreTextBefore = store.data[StorageKeys.SNAPSHOT]

        assertTrue(repo.clearCache())
        assertEquals(listOf(StorageKeys.RECIPE_CACHE), store.deleted)
        assertNull(store.data[StorageKeys.RECIPE_CACHE])
        assertEquals(coreTextBefore, store.data[StorageKeys.SNAPSHOT])
        assertEquals("鸡蛋", core.currentSnapshot()!!.foods.single().name)

        // 删除失败返回 false
        store.failDeletes = true
        assertTrue(!repo.clearCache())
        assertNull(repo.readCache())
    }

    @Test
    fun recipeDetailSuccessCachesInMemoryAndMarksMatchedIngredients() = runTest {
        val detailJson = """
            {"meals":[{"idMeal":"1","strMeal":"Egg Fried Rice","strMealThumb":"https://img/1.jpg",
            "strCategory":"Main","strArea":"Chinese","strInstructions":"Cook it.",
            "strIngredient1":"Egg","strMeasure1":"2",
            "strIngredient2":"Milk","strMeasure2":"100ml",
            "strIngredient3":"","strMeasure3":""}]}
        """.trimIndent()
        val store = FakeLocalStore()
        var calls = 0
        val engine = FakeHttpEngine { url ->
            assertEquals(TheMealDbMapper.lookupUrl("1"), url)
            calls += 1
            if (calls == 1) ok(detailJson) else throw NetworkException("网络不可用")
        }
        val repo = RecipeRepository(engine, store, FixedDateProvider())

        val first = repo.loadRecipeDetail("1", setOf("egg"))
        assertIs<DetailOutcome.Success>(first)
        assertEquals("Egg Fried Rice", first.detail.name)
        assertEquals("Chinese", first.detail.area)
        assertEquals(listOf("Egg", "Milk"), first.detail.ingredients.map { it.name })
        assertEquals(listOf(true, false), first.detail.ingredients.map { it.matched })
        assertEquals(listOf("2", "100ml"), first.detail.ingredients.map { it.measure })

        // 第二次即使断网也命中内存缓存
        val second = repo.loadRecipeDetail("1", setOf("milk"))
        assertIs<DetailOutcome.Success>(second)
        assertEquals(calls, 1)
        assertEquals(listOf(false, true), second.detail.ingredients.map { it.matched })
    }

    @Test
    fun recipeDetailFailureMapsErrorMessages() = runTest {
        val store = FakeLocalStore()
        val repoHttpError = RecipeRepository(
            FakeHttpEngine { HttpResult(500, "oops".encodeToByteArray()) },
            store,
            FixedDateProvider(),
        )
        val httpFailure = repoHttpError.loadRecipeDetail("1", emptySet())
        assertIs<DetailOutcome.Failure>(httpFailure)
        assertContains(httpFailure.message, "HTTP 500")

        val repoOffline = RecipeRepository(
            FakeHttpEngine { throw NetworkException("网络不可用") },
            store,
            FixedDateProvider(),
        )
        val offline = repoOffline.loadRecipeDetail("1", emptySet())
        assertIs<DetailOutcome.Failure>(offline)
        assertContains(offline.message, "网络不可用")

        val repoMalformed = RecipeRepository(
            FakeHttpEngine { ok("not json") },
            store,
            FixedDateProvider(),
        )
        assertIs<DetailOutcome.Failure>(repoMalformed.loadRecipeDetail("1", emptySet()))
    }

    // ==================== ProductRepository ====================

    @Test
    fun productLookupMapsSuccessAndNotFound() = runTest {
        val store = FakeLocalStore()
        val core = CoreRepository(store, FixedDateProvider(), SeqIdGenerator())
        core.load()
        val json = """
            {"status":1,"product":{"product_name":"Eggs","product_name_zh":"鲜鸡蛋","brands":"BrandA",
            "quantity":"10枚","categories":"Dairy,Eggs","image_url":"http://img"}}
        """.trimIndent()
        val engine = FakeHttpEngine { ok(json) }
        val repo = ProductRepository(engine, core, FixedDateProvider())

        val result = repo.lookup("6901234567890")
        assertIs<ProductLookupResult.Success>(result)
        assertEquals("鲜鸡蛋", result.product.name)
        assertEquals("BrandA", result.product.brand)
        assertEquals("10枚", result.product.specification)
        assertEquals("Dairy", result.product.category)
        assertEquals("http://img", result.product.imageUrl)
        assertTrue(engine.requests.single().contains("6901234567890"))

        // status=0 视为查无结果
        val notFoundJson = """{"status":0,"status_verbose":"product not found"}"""
        val notFound = ProductRepository(FakeHttpEngine { ok(notFoundJson) }, core, FixedDateProvider())
            .lookup("6901234567890")
        assertIs<ProductLookupResult.NotFound>(notFound)

        // HTTP 404 同样是查无结果
        val http404 = ProductRepository(FakeHttpEngine { HttpResult(404, ByteArray(0)) }, core, FixedDateProvider())
            .lookup("6901234567890")
        assertIs<ProductLookupResult.NotFound>(http404)
    }

    @Test
    fun productLookupMapsNetworkAndMalformedErrors() = runTest {
        val store = FakeLocalStore()
        val core = CoreRepository(store, FixedDateProvider(), SeqIdGenerator())
        core.load()

        val offline = ProductRepository(
            FakeHttpEngine { throw NetworkException("网络不可用") },
            core,
            FixedDateProvider(),
        ).lookup("6901234567890")
        assertIs<ProductLookupResult.NetworkError>(offline)
        assertContains(offline.message, "网络不可用")

        val http500 = ProductRepository(
            FakeHttpEngine { HttpResult(500, ByteArray(0)) },
            core,
            FixedDateProvider(),
        ).lookup("6901234567890")
        assertIs<ProductLookupResult.NetworkError>(http500)
        assertContains(http500.message, "500")

        val malformed = ProductRepository(
            FakeHttpEngine { ok("<html>") },
            core,
            FixedDateProvider(),
        ).lookup("6901234567890")
        assertIs<ProductLookupResult.NetworkError>(malformed)
    }

    @Test
    fun productSuggestionUsesSavedMemoryAndToday() = runTest {
        val store = FakeLocalStore()
        val core = CoreRepository(store, FixedDateProvider(), SeqIdGenerator())
        core.load()
        val repo = ProductRepository(FakeHttpEngine { ok("{}") }, core, FixedDateProvider())

        assertNull(repo.suggestionFor("6901234567890"))

        val memory = ProductMemory(
            barcode = "6901234567890",
            name = "鲜鸡蛋",
            brand = "BrandA",
            specification = "10枚",
            category = "蛋类",
            imageUrl = "",
            shelfLifeDays = 30,
            updatedAt = 1L,
        )
        core.saveFood(sampleFood("f1", "鸡蛋", 2), memory)

        val suggestion = repo.suggestionFor("6901234567890")
        assertNotNull(suggestion)
        assertEquals(30, suggestion.shelfLifeDays)
        assertEquals(today + 30, suggestion.suggestedEpochDay)
        assertEquals("鲜鸡蛋", suggestion.name)
    }
}
