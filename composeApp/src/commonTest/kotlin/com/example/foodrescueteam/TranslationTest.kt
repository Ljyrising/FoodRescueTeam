package com.example.foodrescueteam

import com.example.foodrescueteam.data.local.StorageKeys
import com.example.foodrescueteam.data.local.TranslationCacheCodec
import com.example.foodrescueteam.data.remote.MyMemoryMapper
import com.example.foodrescueteam.data.repository.TranslationOutcome
import com.example.foodrescueteam.data.repository.TranslationRepository
import com.example.foodrescueteam.domain.model.RecipeDetail
import com.example.foodrescueteam.domain.model.RecipeIngredient
import com.example.foodrescueteam.domain.rules.LocalDayParts
import com.example.foodrescueteam.domain.rules.RecipeSteps
import com.example.foodrescueteam.domain.rules.isUsableFor
import com.example.foodrescueteam.platform.DateProvider
import com.example.foodrescueteam.platform.HttpEngine
import com.example.foodrescueteam.platform.HttpResult
import com.example.foodrescueteam.platform.LocalStore
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

// ---------- 测试替身 ----------

private class TransFakeStore : LocalStore {
    val data = LinkedHashMap<String, String>()
    val deleted = ArrayList<String>()
    var failWrites = false

    override suspend fun read(key: String): String? = data[key]

    override suspend fun write(key: String, value: String) {
        if (failWrites) throw Exception("write boom")
        data[key] = value
    }

    override suspend fun delete(key: String) {
        deleted.add(key)
        data.remove(key)
    }
}

private class TransDateProvider : DateProvider {
    override fun nowMillis(): Long = 1_790_000_000_000L
    override fun todayEpochDay(): Long = 20_000L
    override fun localParts(epochMillis: Long): LocalDayParts = LocalDayParts(2026, 12, 25, 12, 0)
}

private class TransFakeHttp(
    private val handler: (String) -> HttpResult,
) : HttpEngine {
    private val mutex = Mutex()
    val requests = ArrayList<String>()

    override suspend fun get(url: String, headers: Map<String, String>): HttpResult {
        mutex.withLock { requests.add(url) }
        return handler(url)
    }
}

private fun decodeQuery(url: String): String {
    val start = url.indexOf("q=") + 2
    val end = url.indexOf("&langpair=")
    val raw = url.substring(start, end)
    val bytes = ArrayList<Byte>()
    var i = 0
    while (i < raw.length) {
        val c = raw[i]
        when {
            c == '%' && i + 2 < raw.length -> {
                bytes.add(raw.substring(i + 1, i + 3).toInt(16).toByte())
                i += 3
            }
            c == '+' -> {
                bytes.add(' '.code.toByte())
                i++
            }
            else -> {
                bytes.addAll(c.toString().encodeToByteArray().toList())
                i++
            }
        }
    }
    return bytes.toByteArray().decodeToString()
}

private fun escapeJsonText(text: String): String = buildString {
    for (ch in text) {
        when (ch) {
            '\\' -> append("\\\\")
            '"' -> append("\\\"")
            '\n' -> append("\\n")
            '\r' -> append("\\r")
            else -> append(ch)
        }
    }
}

private fun myMemoryOk(text: String): HttpResult = HttpResult(
    200,
    """{"responseData":{"translatedText":"${escapeJsonText(text)}"},"responseStatus":200,"quotaFinished":false}"""
        .encodeToByteArray(),
)

private fun fishCurryDetail(steps: String = "1. Combine the sauce.\n2. Simmer the fish."): RecipeDetail =
    RecipeDetail(
        id = "6",
        name = "Fish Curry",
        imageUrl = "",
        category = "Seafood",
        area = "Thai",
        instructions = steps,
        ingredients = listOf(
            RecipeIngredient("Coconut Milk", "1 cup", true),
            RecipeIngredient("Fish", "200g", false),
        ),
    )

// ---------- 步骤解析与译文匹配 ----------

class RecipeStepsTest {

    @Test
    fun parsesStepsStrippingLeadingNumbersAndEmptyLines() {
        val raw = "1. Combine the sauce.\r\n\r\n2) Simmer the fish.\nStep 3: Serve hot.\n"
        assertEquals(
            listOf("Combine the sauce.", "Simmer the fish.", "Serve hot."),
            RecipeSteps.parse(raw),
        )
    }

    @Test
    fun keepsLinesThatOnlyLookNumeric() {
        val raw = "350°F is the target temperature.\n1 cup of water added.\n3-4 minutes until golden."
        assertEquals(
            listOf("350°F is the target temperature.", "1 cup of water added.", "3-4 minutes until golden."),
            RecipeSteps.parse(raw),
        )
    }

    @Test
    fun translationIsUsableOnlyWhenStructureMatches() {
        val detail = fishCurryDetail()
        val translation = com.example.foodrescueteam.domain.model.RecipeTranslation(
            recipeId = "6",
            title = "咖喱鱼",
            steps = listOf("混合酱汁。", "炖煮鱼肉。"),
            ingredientNames = listOf("椰奶", "鱼"),
            ingredientMeasures = listOf("1杯", "200克"),
        )
        assertTrue(translation.isUsableFor(detail))
        assertFalse(translation.copy(steps = listOf("只有一步")).isUsableFor(detail))
        assertFalse(translation.copy(ingredientNames = listOf("椰奶")).isUsableFor(detail))
        assertFalse(translation.copy(recipeId = "other").isUsableFor(detail))
    }
}

// ---------- MyMemory 接口适配 ----------

class MyMemoryMapperTest {

    @Test
    fun buildsEncodedTranslateUrl() {
        val url = MyMemoryMapper.translateUrl("Heat the oil & add fish.")
        assertTrue(url.startsWith(MyMemoryMapper.BASE_URL))
        assertContains(url, "langpair=en%7Czh-CN")
        assertContains(url, "q=Heat%20the%20oil%20%26%20add%20fish.")
    }

    @Test
    fun parsesSuccessAndDecodesHtmlEntities() {
        val body = """{"responseData":{"translatedText":"Mix &quot;fish&quot; &amp; sauce &#38; serve&#33;"},"responseStatus":200,"quotaFinished":false}"""
        val parsed = assertIs<MyMemoryMapper.Parsed.Success>(MyMemoryMapper.parseResponse(body))
        assertEquals("Mix \"fish\" & sauce & serve!", parsed.text)
    }

    @Test
    fun reportsRateLimitAndQuotaFailures() {
        assertIs<MyMemoryMapper.Parsed.Failure>(
            MyMemoryMapper.parseResponse("""{"responseStatus":429,"responseData":{"translatedText":"TOO MANY REQUESTS"}}"""),
        )
        val warning = MyMemoryMapper.parseResponse(
            """{"responseStatus":"200","quotaFinished":false,"responseData":{"translatedText":"MYMEMORY WARNING: YOU USED ALL AVAILABLE FREE TRANSLATIONS FOR TODAY"}}""",
        )
        assertTrue((warning as MyMemoryMapper.Parsed.Failure).message.contains("额度"))
        assertIs<MyMemoryMapper.Parsed.Failure>(
            MyMemoryMapper.parseResponse("""{"responseStatus":200,"responseData":{"translatedText":""}}"""),
        )
        assertIs<MyMemoryMapper.Parsed.Failure>(MyMemoryMapper.parseResponse("not json"))
    }

    @Test
    fun shortTextIsOneChunk() {
        assertEquals(listOf("Heat the oil."), MyMemoryMapper.chunkText("Heat the oil."))
    }

    @Test
    fun longTextSplitsWithinByteLimitAndKeepsAllSentences() {
        val sentence = "Add the fish cubes and kaffir lime leaves to the skillet, submerging them fully in the sauce. "
        val text = (sentence.repeat(6)).trim()
        val chunks = MyMemoryMapper.chunkText(text)
        assertTrue(chunks.size >= 2)
        assertTrue(chunks.all { MyMemoryMapper.utf8Length(it) <= MyMemoryMapper.MAX_QUERY_BYTES })
        val normalized = chunks.joinToString(" ").replace(Regex("\\s+"), " ")
        assertEquals(text.replace(Regex("\\s+"), " "), normalized)
    }

    @Test
    fun singleLongWordFallsBackToHardSplit() {
        val text = "a".repeat(1200)
        val chunks = MyMemoryMapper.chunkText(text)
        assertTrue(chunks.all { MyMemoryMapper.utf8Length(it) <= MyMemoryMapper.MAX_QUERY_BYTES })
        assertEquals(text, chunks.joinToString(""))
    }

    @Test
    fun decodesNumericEntitiesAndKeepsEmojiIntact() {
        assertEquals("温度 350°F", MyMemoryMapper.decodeHtmlEntities("温度&#32;&#51;50°F"))
        assertEquals("😀!", MyMemoryMapper.decodeHtmlEntities("&#128512;!"))
        assertEquals("😀", MyMemoryMapper.decodeHtmlEntities("&#x1F600;"))
        val chunks = MyMemoryMapper.chunkText("😀".repeat(200))
        assertTrue(chunks.size >= 2)
        assertTrue(chunks.all { MyMemoryMapper.utf8Length(it) <= MyMemoryMapper.MAX_QUERY_BYTES })
        assertEquals("😀".repeat(200), chunks.joinToString(""))
    }
}

// ---------- 译文缓存编解码 ----------

class TranslationCacheCodecTest {

    @Test
    fun roundTripsAndIgnoresBrokenContent() {
        val items = mapOf(
            "6" to com.example.foodrescueteam.domain.model.RecipeTranslation(
                recipeId = "6",
                title = "咖喱鱼",
                steps = listOf("步骤一", "步骤二"),
                ingredientNames = listOf("椰奶", "鱼肉"),
                ingredientMeasures = listOf("1杯", "200克"),
                translatedAt = 123L,
            ),
        )
        val decoded = TranslationCacheCodec.decode(TranslationCacheCodec.encode(items))
        assertEquals(items, decoded)
        assertTrue(TranslationCacheCodec.decode("broken").isEmpty())
        assertTrue(TranslationCacheCodec.decode("""{"version":1,"items":{}}""").isEmpty())
    }
}

// ---------- 翻译仓库 ----------

class TranslationRepositoryTest {

    @Test
    fun translatesTitleStepsAndIngredientsThenReusesCache() = runTest {
        val store = TransFakeStore()
        val http = TransFakeHttp { url ->
            val q = decodeQuery(url)
            when {
                url == MyMemoryMapper.translateUrl("Fish Curry") -> myMemoryOk("咖喱鱼")
                q == "Coconut Milk\nFish" -> myMemoryOk("椰奶\n鱼肉")
                q == "1 cup\n200g" -> myMemoryOk("1杯\n200克")
                q == "Combine the sauce." -> myMemoryOk("混合酱汁。")
                q == "Simmer the fish." -> myMemoryOk("炖煮鱼肉。")
                else -> HttpResult(500, ByteArray(0))
            }
        }
        val date = TransDateProvider()
        val repo = TranslationRepository(http, store, date)
        val detail = fishCurryDetail()

        val outcome = assertIs<TranslationOutcome.Success>(repo.translateRecipe(detail))
        val translation = outcome.translation
        assertEquals("6", translation.recipeId)
        assertEquals("咖喱鱼", translation.title)
        assertEquals(listOf("混合酱汁。", "炖煮鱼肉。"), translation.steps)
        assertEquals(listOf("椰奶", "鱼肉"), translation.ingredientNames)
        assertEquals(listOf("1杯", "200克"), translation.ingredientMeasures)
        assertEquals(date.nowMillis(), translation.translatedAt)
        // 标题 1 次 + 步骤 2 次 + 食材名 1 批 + 用量 1 批
        assertEquals(5, http.requests.size)
        assertNotNull(store.data[StorageKeys.RECIPE_TRANSLATIONS])

        // 内存缓存命中：不再请求
        val again = assertIs<TranslationOutcome.Success>(repo.translateRecipe(detail))
        assertEquals(translation, again.translation)
        assertEquals(5, http.requests.size)

        // 新实例读本地缓存：不再请求
        val repo2 = TranslationRepository(http, store, date)
        val persisted = assertIs<TranslationOutcome.Success>(repo2.translateRecipe(detail))
        assertEquals(translation, persisted.translation)
        assertEquals(5, http.requests.size)
        val cached = repo2.cachedTranslation(detail)
        assertNotNull(cached)
        assertEquals("咖喱鱼", cached.title)
    }

    @Test
    fun failsAtomicallyWhenServiceRejectsAndSavesNothing() = runTest {
        val store = TransFakeStore()
        val http = TransFakeHttp {
            HttpResult(200, """{"responseStatus":429,"responseData":{"translatedText":"TOO MANY REQUESTS"}}""".encodeToByteArray())
        }
        val repo = TranslationRepository(http, store, TransDateProvider())
        val outcome = assertIs<TranslationOutcome.Failure>(repo.translateRecipe(fishCurryDetail()))
        assertTrue(outcome.message.contains("频繁"))
        assertNull(store.data[StorageKeys.RECIPE_TRANSLATIONS])
        assertNull(repo.cachedTranslation(fishCurryDetail()))
    }

    @Test
    fun fallsBackToLineByLineWhenBatchLineCountMismatches() = runTest {
        val store = TransFakeStore()
        var batchSeen = false
        val http = TransFakeHttp { url ->
            val q = decodeQuery(url)
            when {
                q == "Fish Curry" -> myMemoryOk("咖喱鱼")
                q == "Combine the sauce." -> myMemoryOk("混合酱汁。")
                q == "Simmer the fish." -> myMemoryOk("炖煮鱼肉。")
                q == "Coconut Milk\nFish" -> { batchSeen = true; myMemoryOk("椰奶和鱼肉") }
                q == "Coconut Milk" -> myMemoryOk("椰奶")
                q == "Fish" -> myMemoryOk("鱼肉")
                q == "1 cup\n200g" -> myMemoryOk("1杯\n200克")
                else -> HttpResult(404, ByteArray(0))
            }
        }
        val repo = TranslationRepository(http, store, TransDateProvider())
        val outcome = assertIs<TranslationOutcome.Success>(repo.translateRecipe(fishCurryDetail()))
        assertTrue(batchSeen)
        assertEquals(listOf("椰奶", "鱼肉"), outcome.translation.ingredientNames)
        assertEquals(listOf("1杯", "200克"), outcome.translation.ingredientMeasures)
    }

    @Test
    fun longStepIsChunkedAndJoined() = runTest {
        val store = TransFakeStore()
        val longStep = ("Stir the sauce slowly and keep it warm until serving. ").repeat(10).trim()
        val http = TransFakeHttp { url ->
            val q = decodeQuery(url)
            when {
                q == "Fish Curry" -> myMemoryOk("咖喱鱼")
                q == "Coconut Milk\nFish" -> myMemoryOk("椰奶\n鱼肉")
                q == "1 cup\n200g" -> myMemoryOk("1杯\n200克")
                else -> myMemoryOk("译:" + q)
            }
        }
        val repo = TranslationRepository(http, store, TransDateProvider())
        val detail = fishCurryDetail(steps = "1. $longStep")
        val outcome = assertIs<TranslationOutcome.Success>(repo.translateRecipe(detail))
        val translatedStep = outcome.translation.steps.single()
        assertTrue(translatedStep.startsWith("译:"))
        // 按分片顺序完整拼接，不丢内容
        val expected = MyMemoryMapper.chunkText(longStep).joinToString("") { "译:$it" }
        assertEquals(expected, translatedStep)
        assertTrue(http.requests.all { url ->
            url.contains("langpair") && decodeQuery(url).encodeToByteArray().size <= MyMemoryMapper.MAX_QUERY_BYTES
        })
        // 标题 1 次 + 长步骤分片 N 次 + 两批食材各 1 次
        val chunkCount = MyMemoryMapper.chunkText(longStep).size
        assertTrue(chunkCount >= 2)
        assertEquals(3 + chunkCount, http.requests.size)
    }

    @Test
    fun staleCacheWithDifferentStepCountIsIgnored() = runTest {
        val store = TransFakeStore()
        store.data[StorageKeys.RECIPE_TRANSLATIONS] = TranslationCacheCodec.encode(
            mapOf(
                "6" to com.example.foodrescueteam.domain.model.RecipeTranslation(
                    recipeId = "6",
                    title = "旧译文",
                    steps = listOf("只有一步"),
                    ingredientNames = listOf("椰奶", "鱼肉"),
                    ingredientMeasures = listOf("1杯", "200克"),
                ),
            ),
        )
        val http = TransFakeHttp { HttpResult(500, ByteArray(0)) }
        val repo = TranslationRepository(http, store, TransDateProvider())
        assertNull(repo.cachedTranslation(fishCurryDetail()))
        assertIs<TranslationOutcome.Failure>(repo.translateRecipe(fishCurryDetail()))
    }

    @Test
    fun clearCacheRemovesPersistedTranslations() = runTest {
        val store = TransFakeStore()
        store.data[StorageKeys.RECIPE_TRANSLATIONS] = "{}"
        val repo = TranslationRepository(TransFakeHttp { HttpResult(500, ByteArray(0)) }, store, TransDateProvider())
        assertTrue(repo.clearCache())
        assertNull(store.data[StorageKeys.RECIPE_TRANSLATIONS])
        assertTrue(store.deleted.contains(StorageKeys.RECIPE_TRANSLATIONS))
    }
}
