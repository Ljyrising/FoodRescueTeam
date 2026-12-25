package com.example.foodrescueteam

import com.example.foodrescueteam.data.local.RecipeCacheCodec
import com.example.foodrescueteam.data.local.SnapshotCodec
import com.example.foodrescueteam.data.local.StorageKeys
import com.example.foodrescueteam.data.remote.MyMemoryMapper
import com.example.foodrescueteam.data.remote.TheMealDbMapper
import com.example.foodrescueteam.data.repository.RecipeRepository
import com.example.foodrescueteam.domain.model.AppSnapshot
import com.example.foodrescueteam.domain.model.FoodItem
import com.example.foodrescueteam.domain.model.FoodSource
import com.example.foodrescueteam.domain.model.FoodStatus
import com.example.foodrescueteam.domain.model.RecipeCache
import com.example.foodrescueteam.domain.model.RecipeSummary
import com.example.foodrescueteam.domain.model.StorageLocation
import com.example.foodrescueteam.domain.model.UserSettings
import com.example.foodrescueteam.domain.rules.DateMath
import com.example.foodrescueteam.domain.rules.ExpiryGroup
import com.example.foodrescueteam.domain.rules.LocalDayParts
import com.example.foodrescueteam.platform.DateProvider
import com.example.foodrescueteam.platform.HttpEngine
import com.example.foodrescueteam.platform.HttpResult
import com.example.foodrescueteam.platform.IdGenerator
import com.example.foodrescueteam.platform.LocalStore
import com.example.foodrescueteam.platform.NetworkException
import com.example.foodrescueteam.platform.PlatformDependencies
import com.example.foodrescueteam.presentation.AppStore
import com.example.foodrescueteam.presentation.BarcodeQueryState
import com.example.foodrescueteam.presentation.BottomTab
import com.example.foodrescueteam.presentation.CoreUiState
import com.example.foodrescueteam.presentation.EditorField
import com.example.foodrescueteam.presentation.EditorInputMode
import com.example.foodrescueteam.presentation.PlanStatus
import com.example.foodrescueteam.presentation.SettingsConfirm
import com.example.foodrescueteam.presentation.SubRoute
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlin.concurrent.Volatile
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

// ---------- 页面状态测试替身 ----------

private class AppFakeStore : LocalStore {
    val data = LinkedHashMap<String, String>()
    var failWrites = false
    var writes = 0

    override suspend fun read(key: String): String? = data[key]

    override suspend fun write(key: String, value: String) {
        if (failWrites) throw Exception("write boom")
        writes += 1
        data[key] = value
    }

    override suspend fun delete(key: String) {
        data.remove(key)
    }
}

private class AppFakeHttp(private val handler: (String) -> HttpResult) : HttpEngine {
    private val mutex = Mutex()
    val requests = ArrayList<String>()
    override suspend fun get(url: String, headers: Map<String, String>): HttpResult {
        mutex.withLock { requests.add(url) }
        return handler(url)
    }
}

private class AppDateProvider(
    private val today: Long = DateMath.daysFromCivil(2025, 6, 10),
) : DateProvider {
    override fun nowMillis(): Long = 1_749_600_000_000L
    override fun todayEpochDay(): Long = today
    override fun localParts(epochMillis: Long): LocalDayParts = LocalDayParts(2025, 6, 10, 12, 0)
}

private class AppIdGenerator : IdGenerator {
    private var n = 0
    override fun nextId(): String {
        n += 1
        return "id-$n"
    }
}

private fun mealJson(id: String, name: String): String =
    """{"meals":[{"idMeal":"$id","strMeal":"$name","strMealThumb":"https://img/$id.jpg","strCategory":"Main"}]}"""

private fun lookupJson(id: String, name: String): String = """
    {"meals":[{"idMeal":"$id","strMeal":"$name","strMealThumb":"https://img/$id.jpg",
    "strCategory":"Main","strArea":"TestArea","strInstructions":"Cook.",
    "strIngredient1":"Egg","strMeasure1":"2","strIngredient2":"Milk","strMeasure2":"1 cup"}]}
""".trimIndent()

private fun httpOk(body: String) = HttpResult(200, body.encodeToByteArray())


private fun translationOk(text: String): HttpResult {
    val escaped = buildString {
        for (ch in text) {
            when (ch) {
                '\\' -> append("\\\\")
                '"' -> append("\\\"")
                '\n' -> append("\\n")
                else -> append(ch)
            }
        }
    }
    return httpOk("""{"responseData":{"translatedText":"$escaped"},"responseStatus":200,"quotaFinished":false}""")
}

class AppStoreTest {

    private val today = DateMath.daysFromCivil(2025, 6, 10)
    private lateinit var mainDispatcher: TestDispatcher
    private lateinit var deps: TestDeps

    private class TestDeps {
        val store = AppFakeStore()
        val date = AppDateProvider()
        var http: HttpEngine = AppFakeHttp { HttpResult(404, ByteArray(0)) }
        fun build() = PlatformDependencies(store, http, date, AppIdGenerator())
    }

    @BeforeTest
    fun setUp() {
        mainDispatcher = StandardTestDispatcher()
        Dispatchers.setMain(mainDispatcher)
        deps = TestDeps()
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun food(
        id: String,
        name: String,
        daysLeft: Long,
        location: StorageLocation = StorageLocation.REFRIGERATED,
        status: FoodStatus = FoodStatus.IN_STOCK,
    ) = FoodItem(
        id = id,
        name = name,
        category = "其他",
        quantity = 1.0,
        unit = "个",
        location = location,
        expiryEpochDay = today + daysLeft,
        status = status,
        createdAt = 1_700_000_000_000L,
    )

    private fun seed(vararg foods: FoodItem, thresholdDays: Int = 3) {
        val snapshot = AppSnapshot(
            foods = foods.toList(),
            settings = UserSettings(expiryThresholdDays = thresholdDays),
        )
        deps.store.data[StorageKeys.SNAPSHOT] = SnapshotCodec.encode(snapshot)
    }

    private fun buildStore(): AppStore = AppStore(deps.build())

    /** 等待真实线程（Dispatchers.Default 中的网络请求）完成，并在主测试调度器上推进后续任务。 */
    private suspend fun TestScope.waitFor(timeoutMs: Long = 5000, condition: () -> Boolean) {
        val attempts = (timeoutMs / 10).toInt()
        repeat(attempts) {
            testScheduler.advanceUntilIdle()
            if (condition()) return
            withContext(Dispatchers.Default) { delay(10) }
        }
        testScheduler.advanceUntilIdle()
        if (!condition()) error("等待条件超时")
    }

    // ==================== 初始化与冰箱 ====================

    @Test
    fun initializeBuildsFridgeOverviewAndSupportsLocationFilter() = runTest(mainDispatcher) {
        seed(
            food("egg", "鸡蛋", 0, StorageLocation.REFRIGERATED),
            food("milk", "牛奶", 2, StorageLocation.FROZEN),
            food("bread", "面包", 5, StorageLocation.ROOM_TEMP),
            food("yogurt", "酸奶", -1, StorageLocation.REFRIGERATED),
            food("tomato", "番茄", 0, StorageLocation.REFRIGERATED, status = FoodStatus.RESCUED),
        )
        val store = buildStore()
        store.initialize()
        advanceUntilIdle()

        assertEquals(CoreUiState.Ready, store.coreState.value)
        val fridge = store.fridge.value
        assertEquals(1, fridge.todayRescueCount)
        assertEquals(1, fridge.expiredCount)
        assertEquals(4, fridge.inStockTotal)
        assertEquals(
            listOf(ExpiryGroup.EXPIRED, ExpiryGroup.TODAY, ExpiryGroup.WITHIN_3_DAYS, ExpiryGroup.WITHIN_WEEK),
            fridge.groups.map { it.group },
        )
        assertEquals(listOf("酸奶"), fridge.groups.first().items.map { it.food.name })
        // 已过期食材不可直接“吃掉”
        assertEquals(false, fridge.groups.first().items.single().canEat)
        assertTrue(fridge.groups[1].items.single().canEat)
        assertEquals("还剩 2 天", fridge.groups[2].items.single().countdown)

        store.selectFridgeFilter(StorageLocation.FROZEN)
        assertEquals(StorageLocation.FROZEN, store.fridge.value.filter)
        assertEquals(listOf(ExpiryGroup.WITHIN_3_DAYS), store.fridge.value.groups.map { it.group })
        assertEquals(listOf("牛奶"), store.fridge.value.groups.single().items.map { it.food.name })

        store.selectFridgeFilter(StorageLocation.ROOM_TEMP)
        assertEquals(listOf("面包"), store.fridge.value.groups.single().items.map { it.food.name })
        assertEquals(ExpiryGroup.WITHIN_WEEK, store.fridge.value.groups.single().group)

        store.selectFridgeFilter(null)
        assertEquals(4, store.fridge.value.groups.sumOf { it.items.size })
    }

    @Test
    fun emptyInventoryAndEmptyFilterAreDistinguished() = runTest(mainDispatcher) {
        seed(food("egg", "鸡蛋", 0, StorageLocation.REFRIGERATED))
        val store = buildStore()
        store.initialize()
        advanceUntilIdle()
        assertEquals(false, store.fridge.value.isEmptyInventory)

        store.selectFridgeFilter(StorageLocation.FROZEN)
        assertTrue(store.fridge.value.groups.isEmpty())
        assertEquals(false, store.fridge.value.isEmptyInventory)
        assertTrue(store.fridge.value.isFilterEmpty)

        // 完全没有库存的店铺
        deps.store.data.clear()
        val emptyStore = buildStore()
        emptyStore.initialize()
        advanceUntilIdle()
        assertTrue(emptyStore.fridge.value.isEmptyInventory)
        assertEquals(false, emptyStore.fridge.value.isFilterEmpty)
    }

    // ==================== 添加 / 编辑食材 ====================

    @Test
    fun editorValidatesFieldsAndSavesNewFood() = runTest(mainDispatcher) {
        val store = buildStore()
        store.initialize()
        advanceUntilIdle()

        store.openAddFood()
        assertIs<SubRoute.FoodEditor>(store.subRoute.value)
        assertNull((store.subRoute.value as SubRoute.FoodEditor).editingFoodId)

        store.updateEditorName("   ")
        store.updateEditorQuantity("0")
        store.saveEditor()
        val errors = store.editor.value.errors
        assertContains(errors.keys, EditorField.NAME)
        assertContains(errors.keys, EditorField.QUANTITY)
        assertContains(errors.keys, EditorField.EXPIRY)
        assertTrue(store.fridge.value.isEmptyInventory)

        // 修正后保存
        store.updateEditorName("鸡蛋")
        assertEquals(null, store.editor.value.errors[EditorField.NAME])
        store.updateEditorQuantity("2")
        store.applyQuickExpiryDays(2)
        assertTrue(store.editor.value.expiryEstimated)
        assertEquals(today + 2, store.editor.value.expiryEpochDay)

        store.saveEditor()
        advanceUntilIdle()
        assertNull(store.subRoute.value)
        assertEquals(false, store.editor.value.saving)

        val fridge = store.fridge.value
        assertEquals(1, fridge.inStockTotal)
        val item = fridge.groups.single().items.single()
        assertEquals("鸡蛋", item.food.name)
        assertEquals(2.0, item.food.quantity)
        assertEquals("还剩 2 天", item.countdown)
        assertEquals(ExpiryGroup.WITHIN_3_DAYS, item.group)

        // 编辑已有食材复用表单
        store.openEditFood(item.food.id)
        val editRoute = store.subRoute.value
        assertIs<SubRoute.FoodEditor>(editRoute)
        assertEquals(item.food.id, editRoute.editingFoodId)
        store.updateEditorName("土鸡蛋")
        store.saveEditor()
        advanceUntilIdle()
        assertEquals("土鸡蛋", store.fridge.value.groups.single().items.single().food.name)
    }

    @Test
    fun barcodeNotFoundFallsBackToManualAndSuccessFillsForm() = runTest(mainDispatcher) {
        val http = AppFakeHttp { url ->
            when {
                url.contains("/product/6901234567890.json") -> httpOk(
                    """{"status":1,"product":{"product_name":"Eggs","product_name_zh":"鲜鸡蛋","brands":"BrandA","quantity":"10枚","categories":"Dairy,Eggs","image_url":"http://img"}}""",
                )
                url.contains("/product/12345678.json") -> httpOk("""{"status":0}""")
                else -> HttpResult(404, ByteArray(0))
            }
        }
        deps.http = http
        val store = buildStore()
        store.initialize()
        advanceUntilIdle()
        store.openAddFood()

        // 条码格式错误：不发请求，直接字段报错
        store.updateEditorBarcode("123")
        store.queryBarcode()
        assertNotNull(store.editor.value.errors[EditorField.BARCODE])
        assertTrue(http.requests.isEmpty())

        // 查无结果：转手动录入，条码保留
        store.setEditorInputMode(EditorInputMode.BARCODE)
        store.updateEditorBarcode("12345678")
        store.queryBarcode()
        advanceUntilIdle()
        var state = store.editor.value
        assertIs<BarcodeQueryState.NotFound>(state.barcodeState)
        assertEquals(EditorInputMode.MANUAL, state.inputMode)
        assertEquals("12345678", state.barcode)
        assertEquals(FoodSource.MANUAL, state.source)
        assertEquals("", state.name)
        assertEquals(1, http.requests.size)

        // 查询成功：填充商品信息并切到条码来源
        store.updateEditorBarcode("6901234567890")
        assertEquals(BarcodeQueryState.Idle, store.editor.value.barcodeState)
        store.queryBarcode()
        advanceUntilIdle()
        state = store.editor.value
        assertIs<BarcodeQueryState.Success>(state.barcodeState)
        assertEquals(EditorInputMode.BARCODE, state.inputMode)
        assertEquals("鲜鸡蛋", state.name)
        assertEquals("BrandA", state.brand)
        assertEquals("10枚", state.specification)
        assertEquals("Dairy", state.productCategory)
        assertEquals(FoodSource.BARCODE, state.source)
        assertEquals("http://img", state.imageUrl)

        // 填写保质期并保存：生成个人商品记忆
        store.updateEditorShelfLife("30")
        store.applyQuickExpiryDays(5)
        store.saveEditor()
        advanceUntilIdle()
        val saved = store.fridge.value.groups.single().items.single().food
        assertEquals("鲜鸡蛋", saved.name)
        assertEquals("6901234567890", saved.barcode)
        assertEquals(FoodSource.BARCODE, saved.source)
        assertEquals("Dairy", saved.category)

        // 再次录入同一条码：根据记忆给出估算到期日
        store.openAddFood()
        store.updateEditorBarcode("6901234567890")
        val suggestion = store.editor.value.suggestion
        assertNotNull(suggestion)
        assertEquals(30, suggestion.shelfLifeDays)
        assertEquals(today + 30, suggestion.suggestedEpochDay)
        store.adoptSuggestion()
        assertEquals(today + 30, store.editor.value.expiryEpochDay)
        assertTrue(store.editor.value.expiryEstimated)
    }

    // ==================== 救援页 ====================

    @Test
    fun rescueSelectionLimitsToFiveAndNoSelectionBlocksGeneration() = runTest(mainDispatcher) {
        seed(
            food("f1", "鸡蛋", 0),
            food("f2", "番茄", 1),
            food("f3", "牛奶", 2),
            food("f4", "面包", 2),
            food("f5", "菠菜", 2),
            food("f6", "苹果", 2),
            food("f7", "香蕉", 5), // 超出默认阈值 3，不进入候选
        )
        val http = AppFakeHttp { HttpResult(500, ByteArray(0)) }
        deps.http = http
        val store = buildStore()
        store.initialize()
        advanceUntilIdle()
        store.onTabSelected(BottomTab.RESCUE)
        advanceUntilIdle()

        val rescue = store.rescue.value
        assertEquals(3, rescue.thresholdDays)
        assertEquals(6, rescue.candidates.size)
        assertEquals(listOf("鸡蛋", "番茄", "牛奶", "苹果", "菠菜", "面包"), rescue.candidates.map { it.candidate.food.name })
        assertEquals(0, rescue.selectedCount)

        // 未选任何食材不发起请求
        store.generateRescuePlan()
        assertEquals(PlanStatus.IDLE, store.rescue.value.planStatus)
        assertTrue(http.requests.isEmpty())

        // 最多选择 5 种
        for (id in listOf("f1", "f2", "f3", "f4", "f5")) {
            store.toggleRescueSelection(id)
        }
        assertEquals(5, store.rescue.value.selectedCount)
        store.toggleRescueSelection("f6")
        assertEquals(5, store.rescue.value.selectedCount)
        assertEquals(5, store.rescue.value.candidates.count { it.selected })

        // 取消选择后恢复可选
        store.toggleRescueSelection("f1")
        assertEquals(4, store.rescue.value.selectedCount)
        store.toggleRescueSelection("f6")
        assertEquals(5, store.rescue.value.selectedCount)
        assertEquals(5, store.rescue.value.candidates.count { it.selected })
    }

    @Test
    fun rescueSuccessOpensDetailAndCompleteRescueSyncsInventoryStats() = runTest(mainDispatcher) {
        seed(
            food("egg", "鸡蛋", 0),
            food("tomato", "番茄", 1),
            food("milk", "牛奶", 2),
        )
        val http = AppFakeHttp { url ->
            when (url) {
                TheMealDbMapper.filterUrl("egg") -> httpOk(mealJson("1", "Egg Fried Rice"))
                TheMealDbMapper.filterUrl("tomato") -> httpOk(mealJson("2", "Tomato Soup"))
                TheMealDbMapper.filterUrl("milk") -> httpOk(mealJson("3", "Milk Pudding"))
                TheMealDbMapper.lookupUrl("1") -> httpOk(lookupJson("1", "Egg Fried Rice"))
                else -> HttpResult(404, ByteArray(0))
            }
        }
        deps.http = http
        val store = buildStore()
        store.initialize()
        advanceUntilIdle()
        store.onTabSelected(BottomTab.RESCUE)
        advanceUntilIdle()

        store.toggleRescueSelection("egg")
        store.toggleRescueSelection("tomato")
        store.generateRescuePlan()
        waitFor { store.rescue.value.planStatus == PlanStatus.SUCCESS }

        val rescue = store.rescue.value
        assertEquals(listOf("1", "2"), rescue.recipes.map { it.id })
        assertEquals("Egg Fried Rice", rescue.recipes[0].name)
        assertEquals(listOf("egg"), rescue.recipes[0].matchedFoodIds)
        assertNull(rescue.errorMessage)
        assertTrue(rescue.failedFoodNames.isEmpty())
        val statuses = rescue.candidates.associate { it.candidate.food.id to it.status }
        assertEquals(listOf("SUCCESS", "SUCCESS", "WAITING"), listOf("egg", "tomato", "milk").map { statuses[it].toString() })
        assertNotNull(rescue.cachedPlan)
        assertNotNull(deps.store.data[StorageKeys.RECIPE_CACHE])

        // 打开菜谱详情
        store.openRecipeDetail(rescue.recipes[0])
        advanceUntilIdle()
        assertIs<SubRoute.RecipeDetailRoute>(store.subRoute.value)
        var detail = store.detail.value
        assertEquals(false, detail.loading)
        assertEquals("Egg Fried Rice", detail.detail?.name)
        assertEquals(listOf("鸡蛋"), detail.matchedFoodNames)
        assertEquals(listOf(true, false), detail.detail?.ingredients?.map { it.matched })

        // 打开完成救援弹窗：默认勾选命中食材；全部取消时拒绝提交
        store.openCompleteDialog()
        detail = store.detail.value
        assertTrue(detail.showCompleteDialog)
        assertEquals(listOf("鸡蛋"), detail.consumables.map { it.name })
        assertTrue(detail.consumables.single().checked)

        store.toggleConsumable("egg")
        store.confirmCompleteRescue()
        detail = store.detail.value
        assertNotNull(detail.dialogError)
        assertTrue(detail.showCompleteDialog)
        val beforeDecoded = SnapshotCodec.decode(deps.store.data[StorageKeys.SNAPSHOT]!!)
        assertIs<com.example.foodrescueteam.data.local.SnapshotDecodeResult.Success>(beforeDecoded)
        assertTrue(beforeDecoded.snapshot.rescueRecords.isEmpty())

        store.toggleConsumable("egg")
        store.confirmCompleteRescue()
        advanceUntilIdle()

        // 完成后：回到战绩页，库存、记录、统计同步更新
        assertEquals(BottomTab.STATS, store.tab.value)
        assertNull(store.subRoute.value)
        assertEquals(false, store.detail.value.showCompleteDialog)
        assertEquals(2, store.fridge.value.inStockTotal)
        assertTrue(store.fridge.value.groups.none { group -> group.items.any { it.food.id == "egg" } })

        val stats = store.stats.value
        assertTrue(stats.hasAnyRecord)
        assertEquals(1, stats.monthRescued)
        assertEquals(0, stats.monthDiscarded)
        assertEquals(100, stats.rescueRatePercent)
        assertEquals(1, stats.last7Days.last().count)
        val record = stats.history.single()
        assertEquals("鸡蛋", record.foodName)
        assertEquals("通过菜谱「Egg Fried Rice」完成救援", record.subtitle)

        // 恢复演示数据会清空战绩并替换库存（保留设置）
        store.openSettings()
        store.requestRestoreDemo()
        assertEquals(SettingsConfirm.RestoreDemo, store.settings.value.confirm)
        store.confirmRestoreDemo()
        advanceUntilIdle()
        assertEquals(8, store.fridge.value.inStockTotal)
        assertEquals(false, store.stats.value.hasAnyRecord)
    }

    @Test
    fun rescuePartialFailureThenOfflineCacheThenFailedStates() = runTest(mainDispatcher) {
        seed(food("egg", "鸡蛋", 0), food("tomato", "番茄", 1))
        var failAll = false
        val http = AppFakeHttp { url ->
            when (url) {
                TheMealDbMapper.filterUrl("egg") -> if (failAll) throw NetworkException("网络不可用") else httpOk(mealJson("1", "Egg Fried Rice"))
                TheMealDbMapper.filterUrl("tomato") -> throw NetworkException("网络不可用")
                else -> HttpResult(404, ByteArray(0))
            }
        }
        deps.http = http
        val store = buildStore()
        store.initialize()
        advanceUntilIdle()
        store.onTabSelected(BottomTab.RESCUE)
        advanceUntilIdle()

        store.toggleRescueSelection("egg")
        store.toggleRescueSelection("tomato")
        store.generateRescuePlan()
        waitFor { store.rescue.value.planStatus == PlanStatus.PARTIAL_SUCCESS }

        var rescue = store.rescue.value
        assertEquals(listOf("1"), rescue.recipes.map { it.id })
        assertEquals(listOf("番茄"), rescue.failedFoodNames)
        val statuses = rescue.candidates.associate { it.candidate.food.id to it.status.toString() }
        assertEquals("SUCCESS", statuses["egg"])
        assertEquals("FAILED", statuses["tomato"])
        assertNotNull(rescue.cachedPlan)

        // 全部失败但有缓存 → 离线缓存方案
        failAll = true
        store.generateRescuePlan()
        waitFor { store.rescue.value.planStatus == PlanStatus.OFFLINE_CACHE }
        rescue = store.rescue.value
        assertEquals(listOf("1"), rescue.recipes.map { it.id })
        assertNotNull(rescue.cachedAt)
        assertEquals(listOf("鸡蛋", "番茄"), rescue.failedFoodNames)
        assertNull(rescue.errorMessage)

        // 清除缓存后再次全部失败 → 失败状态
        store.openSettings()
        store.requestClearCache()
        assertEquals(SettingsConfirm.ClearCache, store.settings.value.confirm)
        store.confirmClearCache()
        advanceUntilIdle()
        assertNull(deps.store.data[StorageKeys.RECIPE_CACHE])
        // 清除缓存不影响核心数据
        assertEquals(2, store.fridge.value.inStockTotal)

        store.onTabSelected(BottomTab.RESCUE)
        advanceUntilIdle()
        store.generateRescuePlan()
        waitFor { store.rescue.value.planStatus == PlanStatus.FAILED }
        rescue = store.rescue.value
        assertTrue(rescue.recipes.isEmpty())
        assertNotNull(rescue.errorMessage)
    }

    @Test
    fun regenerateCancelsPreviousRequestAndIgnoresStaleResult() = runTest(mainDispatcher) {
        seed(food("egg", "鸡蛋", 0))
        val gate = CompletableDeferred<Unit>()
        val http = GatedHttp(gate)
        deps.http = http
        val store = buildStore()
        store.initialize()
        advanceUntilIdle()
        store.onTabSelected(BottomTab.RESCUE)
        advanceUntilIdle()
        store.toggleRescueSelection("egg")

        // 第一次生成：请求被 gate 挂起
        store.generateRescuePlan()
        waitFor { http.eggCalls == 1 }
        assertEquals(PlanStatus.LOADING, store.rescue.value.planStatus)
        assertEquals("LOADING", store.rescue.value.candidates.single().status.toString())

        // 第二次生成：取消旧请求，立即拿到新结果
        store.generateRescuePlan()
        waitFor { store.rescue.value.planStatus == PlanStatus.SUCCESS }
        assertEquals("New Meal", store.rescue.value.recipes.single().name)
        assertEquals("2", store.rescue.value.recipes.single().id)
        assertTrue(http.eggCalls >= 2)

        // 放行旧请求：不得覆盖新方案
        gate.complete(Unit)
        advanceUntilIdle()
        withContext(Dispatchers.Default) { delay(30) }
        advanceUntilIdle()
        assertEquals(PlanStatus.SUCCESS, store.rescue.value.planStatus)
        assertEquals("New Meal", store.rescue.value.recipes.single().name)

        // 修改选择会清空旧方案并回到空闲状态
        store.toggleRescueSelection("egg")
        advanceUntilIdle()
        assertEquals(PlanStatus.IDLE, store.rescue.value.planStatus)
        assertTrue(store.rescue.value.recipes.isEmpty())
        assertEquals(0, store.rescue.value.selectedCount)
    }

    // ==================== 处理食材与设置 ====================

    @Test
    fun discardFoodCreatesRecordAndWriteFailureKeepsConfirm() = runTest(mainDispatcher) {
        seed(food("egg", "鸡蛋", 0), food("milk", "牛奶", 2))
        val store = buildStore()
        store.initialize()
        advanceUntilIdle()

        val egg = store.fridge.value.groups.flatMap { it.items }.first { it.food.id == "egg" }.food
        store.requestDiscard(egg)
        assertNotNull(store.fridge.value.confirm)

        // 模拟写入失败：确认框保留、库存不变、不产生记录
        deps.store.failWrites = true
        store.confirmFoodAction()
        advanceUntilIdle()
        assertEquals(false, store.fridge.value.processing)
        assertNotNull(store.fridge.value.confirm)
        assertEquals(2, store.fridge.value.inStockTotal)
        assertEquals(false, store.stats.value.hasAnyRecord)

        deps.store.failWrites = false
        store.confirmFoodAction()
        advanceUntilIdle()
        assertNull(store.fridge.value.confirm)
        assertEquals(1, store.fridge.value.inStockTotal)
        assertTrue(store.fridge.value.groups.none { group -> group.items.any { it.food.id == "egg" } })
        val stats = store.stats.value
        assertTrue(stats.hasAnyRecord)
        assertEquals(1, stats.monthDiscarded)
        assertEquals("标记丢弃", stats.history.single().subtitle)
        // 丢弃不计入救援数：救援率为 0%（分母不为 0）
        assertEquals(0, stats.rescueRatePercent)
    }

    @Test
    fun thresholdChangeRefreshesRescueCandidatesAndPersists() = runTest(mainDispatcher) {
        seed(food("egg", "鸡蛋", 0), food("milk", "牛奶", 5))
        val store = buildStore()
        store.initialize()
        advanceUntilIdle()
        store.onTabSelected(BottomTab.RESCUE)
        advanceUntilIdle()
        assertEquals(listOf("鸡蛋"), store.rescue.value.candidates.map { it.candidate.food.name })

        store.openSettings()
        assertEquals(SubRoute.Settings, store.subRoute.value)
        assertEquals(3, store.settings.value.thresholdDays)

        store.selectThreshold(7)
        advanceUntilIdle()
        assertEquals(7, store.settings.value.thresholdDays)
        assertEquals(false, store.settings.value.busy)
        assertEquals(listOf("鸡蛋", "牛奶"), store.rescue.value.candidates.map { it.candidate.food.name })
        val persisted = SnapshotCodec.decode(deps.store.data[StorageKeys.SNAPSHOT]!!)
        assertIs<com.example.foodrescueteam.data.local.SnapshotDecodeResult.Success>(persisted)
        assertEquals(7, persisted.snapshot.settings.expiryThresholdDays)

        // 越界阈值被拒绝
        store.selectThreshold(9)
        advanceUntilIdle()
        assertEquals(7, store.settings.value.thresholdDays)

        // 返回后刷新冰箱
        store.navigateBack()
        assertNull(store.subRoute.value)
    }

    // ==================== 菜谱翻译 ====================

    /** 打开蛋炒饭详情，并把 MyMemory 翻译请求路由到本地假实现。 */
    private fun translationRoute(url: String, translationFail: Boolean): HttpResult? = when (url) {
        MyMemoryMapper.translateUrl("Egg Fried Rice") ->
            if (translationFail) HttpResult(500, ByteArray(0)) else translationOk("蛋炒饭")
        MyMemoryMapper.translateUrl("Cook.") ->
            if (translationFail) HttpResult(500, ByteArray(0)) else translationOk("烹饪。")
        MyMemoryMapper.translateUrl("Egg\nMilk") -> translationOk("鸡蛋\n牛奶")
        MyMemoryMapper.translateUrl("2\n1 cup") -> translationOk("2个\n1杯")
        else -> null
    }

    @Test
    fun detailTranslationShowsChineseAndTogglesBackToOriginal() = runTest(mainDispatcher) {
        seed(food("egg", "鸡蛋", 0))
        val http = AppFakeHttp { url ->
            when {
                url == TheMealDbMapper.filterUrl("egg") -> httpOk(mealJson("1", "Egg Fried Rice"))
                url == TheMealDbMapper.lookupUrl("1") -> httpOk(lookupJson("1", "Egg Fried Rice"))
                else -> translationRoute(url, translationFail = false) ?: HttpResult(404, ByteArray(0))
            }
        }
        deps.http = http
        val store = buildStore()
        store.initialize()
        advanceUntilIdle()
        store.onTabSelected(BottomTab.RESCUE)
        advanceUntilIdle()
        store.toggleRescueSelection("egg")
        store.generateRescuePlan()
        waitFor { store.rescue.value.planStatus == PlanStatus.SUCCESS }

        store.openRecipeDetail(store.rescue.value.recipes[0])
        advanceUntilIdle()
        var detail = store.detail.value
        assertNull(detail.translation)
        assertFalse(detail.showTranslation)
        assertFalse(detail.translating)

        store.toggleTranslation()
        advanceUntilIdle()
        detail = store.detail.value
        assertTrue(detail.showTranslation)
        assertFalse(detail.translating)
        assertNull(detail.translationError)
        assertEquals("蛋炒饭", detail.translation?.title)
        assertEquals(listOf("烹饪。"), detail.translation?.steps)
        assertEquals(listOf("鸡蛋", "牛奶"), detail.translation?.ingredientNames)
        assertEquals(listOf("2个", "1杯"), detail.translation?.ingredientMeasures)
        assertNotNull(deps.store.data[StorageKeys.RECIPE_TRANSLATIONS])
        val requestCount = http.requests.size

        // 切回原文、再切回译文都不重新请求
        store.toggleTranslation()
        advanceUntilIdle()
        assertFalse(store.detail.value.showTranslation)
        assertNotNull(store.detail.value.translation)
        store.toggleTranslation()
        advanceUntilIdle()
        assertTrue(store.detail.value.showTranslation)
        assertEquals(requestCount, http.requests.size)
    }

    @Test
    fun detailTranslationFailureKeepsOriginalAndRetrySucceeds() = runTest(mainDispatcher) {
        seed(food("egg", "鸡蛋", 0))
        var translationFail = true
        val http = AppFakeHttp { url ->
            when {
                url == TheMealDbMapper.filterUrl("egg") -> httpOk(mealJson("1", "Egg Fried Rice"))
                url == TheMealDbMapper.lookupUrl("1") -> httpOk(lookupJson("1", "Egg Fried Rice"))
                else -> translationRoute(url, translationFail) ?: HttpResult(404, ByteArray(0))
            }
        }
        deps.http = http
        val store = buildStore()
        store.initialize()
        advanceUntilIdle()
        store.onTabSelected(BottomTab.RESCUE)
        advanceUntilIdle()
        store.toggleRescueSelection("egg")
        store.generateRescuePlan()
        waitFor { store.rescue.value.planStatus == PlanStatus.SUCCESS }

        store.openRecipeDetail(store.rescue.value.recipes[0])
        advanceUntilIdle()
        store.toggleTranslation()
        advanceUntilIdle()
        var detail = store.detail.value
        assertFalse(detail.translating)
        assertFalse(detail.showTranslation)
        assertNull(detail.translation)
        assertNotNull(detail.translationError)
        assertContains(detail.translationError!!, "翻译")
        assertEquals("Cook.", detail.detail?.instructions)

        // 重试：按钮在出错态下再次调用 toggleTranslation
        translationFail = false
        store.toggleTranslation()
        advanceUntilIdle()
        detail = store.detail.value
        assertNull(detail.translationError)
        assertTrue(detail.showTranslation)
        assertEquals("蛋炒饭", detail.translation?.title)
    }

    // ==================== 辅助 ====================

    private class GatedHttp(private val gate: CompletableDeferred<Unit>) : HttpEngine {
        private val mutex = Mutex()
        @Volatile
        var eggCalls = 0

        override suspend fun get(url: String, headers: Map<String, String>): HttpResult {
            if (url == TheMealDbMapper.filterUrl("egg")) {
                val call = mutex.withLock {
                    eggCalls += 1
                    eggCalls
                }
                if (call == 1) {
                    gate.await()
                    return httpOk(mealJson("1", "Old Meal"))
                }
                return httpOk(mealJson("2", "New Meal"))
            }
            return HttpResult(404, ByteArray(0))
        }
    }
}
