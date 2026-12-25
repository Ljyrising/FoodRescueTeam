package com.example.foodrescueteam

import com.example.foodrescueteam.data.local.RecipeCacheCodec
import com.example.foodrescueteam.data.local.SnapshotCodec
import com.example.foodrescueteam.data.local.SnapshotDecodeResult
import com.example.foodrescueteam.domain.model.AppSnapshot
import com.example.foodrescueteam.domain.model.FoodItem
import com.example.foodrescueteam.domain.model.FoodSource
import com.example.foodrescueteam.domain.model.FoodStatus
import com.example.foodrescueteam.domain.model.ProductMemory
import com.example.foodrescueteam.domain.model.RecipeCache
import com.example.foodrescueteam.domain.model.RecipeSummary
import com.example.foodrescueteam.domain.model.RecordAction
import com.example.foodrescueteam.domain.model.RescueRecord
import com.example.foodrescueteam.domain.model.StorageLocation
import com.example.foodrescueteam.domain.model.UserSettings
import com.example.foodrescueteam.domain.rules.DateMath
import com.example.foodrescueteam.domain.rules.ExpiryGroup
import com.example.foodrescueteam.domain.rules.ExpiryRules
import com.example.foodrescueteam.domain.rules.FetchedMeal
import com.example.foodrescueteam.domain.rules.LocalDayParts
import com.example.foodrescueteam.domain.rules.RecipeRanking
import com.example.foodrescueteam.domain.rules.StatsRules
import com.example.foodrescueteam.domain.rules.Validation
import com.example.foodrescueteam.util.Base64
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DomainRulesTest {

    private val today = DateMath.daysFromCivil(2025, 6, 10)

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
        unit = "份",
        location = location,
        expiryEpochDay = today + daysLeft,
        status = status,
        createdAt = 1_700_000_000_000L,
    )

    // ---------- DateMath ----------

    @Test
    fun dateMathMatchesKnownCalendarDates() {
        assertEquals(0L, DateMath.daysFromCivil(1970, 1, 1))
        assertEquals("1970-01-01", DateMath.formatDate(0L))
        assertEquals(3, DateMath.dayOfWeek(0L)) // 1970-01-01 为周四
        assertEquals("周四", DateMath.weekdayLabel(0L))

        val leapDay = DateMath.daysFromCivil(2024, 2, 29)
        assertEquals(29, DateMath.daysInMonth(2024, 2))
        assertEquals(28, DateMath.daysInMonth(2025, 2))
        assertEquals(Triple(2024, 2, 29), DateMath.civilFromDays(leapDay).let { Triple(it.year, it.month, it.day) })

        // 跨年与负 epochDay（1969-12-31）
        assertEquals(-1L, DateMath.daysFromCivil(1969, 12, 31))
        assertEquals(Triple(1969, 12, 31), DateMath.civilFromDays(-1L).let { Triple(it.year, it.month, it.day) })

        // 连续 8000 天往返一致
        var day = DateMath.daysFromCivil(2000, 1, 1)
        repeat(8000) {
            val c = DateMath.civilFromDays(day)
            assertEquals(day, DateMath.daysFromCivil(c.year, c.month, c.day))
            day += 1
        }
    }

    // ---------- ExpiryRules ----------

    @Test
    fun expiryGroupsFollowThresholdBoundaries() {
        assertEquals(ExpiryGroup.EXPIRED, ExpiryRules.groupOf(-1))
        assertEquals(ExpiryGroup.TODAY, ExpiryRules.groupOf(0))
        assertEquals(ExpiryGroup.WITHIN_3_DAYS, ExpiryRules.groupOf(1))
        assertEquals(ExpiryGroup.WITHIN_3_DAYS, ExpiryRules.groupOf(3))
        assertEquals(ExpiryGroup.WITHIN_WEEK, ExpiryRules.groupOf(4))
        assertEquals(ExpiryGroup.WITHIN_WEEK, ExpiryRules.groupOf(7))
        assertEquals(ExpiryGroup.SAFE, ExpiryRules.groupOf(8))
        assertEquals("已过期 2 天", ExpiryRules.countdownText(-2))
        assertEquals("今天到期", ExpiryRules.countdownText(0))
        assertEquals("还剩 3 天", ExpiryRules.countdownText(3))
    }

    @Test
    fun overviewCountsOnlyInStockItems() {
        val foods = listOf(
            food("1", "鸡蛋", 0),
            food("2", "酸奶", -1),
            food("3", "牛奶", -3),
            food("4", "面包", 2),
            food("5", "番茄", 0, status = FoodStatus.RESCUED),
            food("6", "苹果", -1, status = FoodStatus.DISCARDED),
        )
        assertEquals(1, ExpiryRules.todayExpiringCount(foods, today))
        assertEquals(2, ExpiryRules.expiredCount(foods, today))
    }

    @Test
    fun rescueCandidatesFilterByStatusAndThreshold() {
        val foods = listOf(
            food("safe", "苹果", 10),
            food("expired", "酸奶", -1),
            food("unmapped", "自制辣酱", 1),
            food("d3", "面包", 3),
            food("d1", "番茄", 1),
            food("d0", "鸡蛋", 0),
            food("rescued", "牛奶", 1, status = FoodStatus.RESCUED),
            food("frozen", "牛肉", 2, location = StorageLocation.FROZEN),
        )

        val candidates = ExpiryRules.rescueCandidates(foods, today, 3)
        assertEquals(listOf("鸡蛋", "番茄", "牛肉", "面包"), candidates.map { it.food.name })
        assertEquals(listOf(0L, 1L, 2L, 3L), candidates.map { it.daysLeft })
        assertEquals(listOf(4, 3, 2, 1), candidates.map { it.urgencyWeight })
        assertEquals("tomato", candidates[1].ingredientKey)
        assertEquals("Tomato", candidates[1].ingredientLabel)
        assertEquals("beef", candidates[2].ingredientKey)

        assertEquals(listOf("鸡蛋"), ExpiryRules.rescueCandidates(foods, today, 0).map { it.food.name })
        assertEquals(listOf("自制辣酱"), ExpiryRules.unmappedNearExpiry(foods, today, 3).map { it.name })
        assertEquals(listOf("酸奶"), ExpiryRules.expiredInStock(foods, today).map { it.name })
    }

    @Test
    fun inStockItemsGroupedAndFilteredByLocation() {
        val foods = listOf(
            food("a", "面包", 5),
            food("b", "鸡蛋", 0),
            food("c", "苹果", 30),
            food("d", "酸奶", -2),
            food("e", "牛奶", 2, location = StorageLocation.FROZEN),
            food("f", "番茄", 1, status = FoodStatus.DISCARDED),
        )

        val grouped = ExpiryRules.groupInStock(foods, today, null)
        assertEquals(
            listOf(
                ExpiryGroup.EXPIRED,
                ExpiryGroup.TODAY,
                ExpiryGroup.WITHIN_3_DAYS,
                ExpiryGroup.WITHIN_WEEK,
                ExpiryGroup.SAFE,
            ),
            grouped.map { it.first },
        )
        assertEquals(listOf("酸奶"), grouped[0].second.map { it.name })

        val frozen = ExpiryRules.groupInStock(foods, today, StorageLocation.FROZEN)
        assertEquals(listOf(ExpiryGroup.WITHIN_3_DAYS to listOf("牛奶")), frozen.map { it.first to it.second.map(FoodItem::name) })
    }

    // ---------- RecipeRanking ----------

    @Test
    fun urgencyWeightFollowsThresholdFormula() {
        val c = ExpiryRules.rescueCandidates(
            listOf(food("x", "鸡蛋", 2)),
            today,
            5,
        ).single()
        // 阈值 T 在候选中已体现：5 - 2 + 1 = 4
        assertEquals(4, c.urgencyWeight)
        assertEquals(4, RecipeRanking.weightOf(c, 5))
        assertEquals(4, RecipeRanking.weightOf(c, 0)) // 未传阈值时回退到候选自身权重
    }

    @Test
    fun recipesRankByMatchedCountThenUrgencyThenName() {
        val foods = listOf(
            food("egg", "鸡蛋", 0),
            food("tomato", "番茄", 1),
            food("milk", "牛奶", 2),
        )
        val candidates = ExpiryRules.rescueCandidates(foods, today, 3)
        // 权重：鸡蛋 4、番茄 3、牛奶 2

        val mealsByFood = mapOf(
            "egg" to listOf(
                FetchedMeal("m2", "Tomato Omelette", "", "Breakfast"),
                FetchedMeal("m1", "Egg Fried Rice", "", "Main"),
                FetchedMeal("m2", "Tomato Omelette", "", "Breakfast"), // 同一接口结果内重复
            ),
            "tomato" to listOf(
                FetchedMeal("m2", "Tomato Omelette", "", "Breakfast"),
                FetchedMeal("m3", "Tomato Soup", "", "Starter"),
            ),
            "milk" to listOf(
                FetchedMeal("m4", "Milk Pudding", "", "Dessert"),
                FetchedMeal("m3", "Tomato Soup", "", "Starter"),
            ),
        )

        val ranked = RecipeRanking.mergeAndRank(candidates, mealsByFood, 3)
        // 命中数：m2=2、m3=2，按紧急总分 m2(4+3=7) > m3(3+2=5)
        assertEquals(listOf("m2", "m3", "m1", "m4"), ranked.map { it.id })
        assertEquals(listOf("egg", "tomato"), ranked[0].matchedFoodIds)
        assertEquals(listOf("鸡蛋", "番茄"), ranked[0].matchedFoodNames)
        assertEquals(7, ranked[0].urgencyScore)
        assertEquals(listOf("egg", "tomato"), ranked[0].matchedIngredientKeys)
        assertEquals(2, ranked[1].matchedFoodIds.size)
        assertEquals(5, ranked[1].urgencyScore)
        // 同为命中数 1、权重 4 时按名称排序
        assertEquals("Egg Fried Rice", ranked[2].name)
        assertEquals("Milk Pudding", ranked[3].name)
    }

    @Test
    fun rankingReturnsEmptyWhenNoMeals() {
        val candidates = ExpiryRules.rescueCandidates(listOf(food("egg", "鸡蛋", 0)), today, 3)
        assertTrue(RecipeRanking.mergeAndRank(candidates, emptyMap(), 3).isEmpty())
    }

    // ---------- StatsRules ----------

    @Test
    fun monthlyStatsDeriveFromRecords() {
        val dayMs = 86_400_000L
        // 以 UTC 口径构造本地日期映射，避免测试依赖时区
        val toDay: (Long) -> Long = { it / dayMs }
        fun record(id: String, action: RecordAction, day: Long) = RescueRecord(
            id = id,
            foodId = "f-$id",
            foodName = "食材$id",
            action = action,
            processedAt = day * dayMs + 3_600_000L,
        )

        val records = listOf(
            record("1", RecordAction.RESCUED, today),
            record("2", RecordAction.RESCUED, today - 2),
            record("3", RecordAction.DISCARDED, today - 1),
            record("4", RecordAction.RESCUED, today - 7),
            record("5", RecordAction.RESCUED, DateMath.daysFromCivil(2025, 5, 20)), // 上个月
            record("6", RecordAction.DISCARDED, DateMath.daysFromCivil(2025, 5, 21)),
        )

        val summary = StatsRules.summarize(records, today, toDay)
        assertEquals(2025, summary.monthly.year)
        assertEquals(6, summary.monthly.month)
        assertEquals(3, summary.monthly.rescuedCount)
        assertEquals(1, summary.monthly.discardedCount)
        assertEquals(75, summary.monthly.rescueRatePercent) // 3/4 = 75%

        assertEquals(7, summary.last7Days.size)
        assertEquals(today - 6, summary.last7Days.first().epochDay)
        assertEquals(today, summary.last7Days.last().epochDay)
        assertEquals(listOf(0, 0, 0, 0, 1, 0, 1), summary.last7Days.map { it.count })

        assertTrue(summary.hasAnyRecord)
        assertEquals(listOf("1", "3", "2", "4", "6", "5"), summary.history.map { it.id })
    }

    @Test
    fun monthlyStatsEmptyMonthShowsNoRate() {
        val summary = StatsRules.summarize(emptyList(), today) { it / 86_400_000L }
        assertNull(summary.monthly.rescueRatePercent)
        assertEquals(0, summary.monthly.rescuedCount)
        assertEquals(0, summary.monthly.discardedCount)
        assertFalse(summary.hasAnyRecord)
        assertTrue(summary.last7Days.all { it.count == 0 })
    }

    @Test
    fun localEpochDayUsesProvidedLocalParts() {
        val ms = 1_700_000_000_000L
        val day = StatsRules.localEpochDayOf(ms) { LocalDayParts(2024, 3, 15, 10, 0) }
        assertEquals(DateMath.daysFromCivil(2024, 3, 15), day)
    }

    // ---------- Validation ----------

    @Test
    fun inputValidationCoversBoundaries() {
        assertNotNull(Validation.validateName("   "))
        assertNull(Validation.validateName("鸡蛋"))
        assertNull(Validation.validateName("a".repeat(Validation.NAME_MAX_LENGTH)))
        assertNotNull(Validation.validateName("a".repeat(Validation.NAME_MAX_LENGTH + 1)))

        assertNotNull(Validation.validateQuantity(""))
        assertNotNull(Validation.validateQuantity("abc"))
        assertNotNull(Validation.validateQuantity("0"))
        assertNotNull(Validation.validateQuantity("-1"))
        assertNotNull(Validation.validateQuantity("1000"))
        assertNull(Validation.validateQuantity("0.5"))
        assertNull(Validation.validateQuantity("999"))

        assertNotNull(Validation.validateBarcode("1234567"))
        assertNotNull(Validation.validateBarcode("1234567a"))
        assertNotNull(Validation.validateBarcode("1".repeat(15)))
        assertNull(Validation.validateBarcode("12345678"))
        assertNull(Validation.validateBarcode("1".repeat(14)))

        assertNotNull(Validation.validateExpiry(null))
        assertNull(Validation.validateExpiry(0L))

        assertNull(Validation.validateShelfLife(""))
        assertNotNull(Validation.validateShelfLife("0"))
        assertNotNull(Validation.validateShelfLife("abc"))
        assertNotNull(Validation.validateShelfLife("3651"))
        assertNull(Validation.validateShelfLife("3650"))

        assertNotNull(Validation.validateThreshold(0))
        assertNotNull(Validation.validateThreshold(8))
        assertNull(Validation.validateThreshold(1))
        assertNull(Validation.validateThreshold(7))

        assertNotNull(Validation.validateSelectionCount(0))
        assertNotNull(Validation.validateSelectionCount(6))
        assertNull(Validation.validateSelectionCount(1))
        assertNull(Validation.validateSelectionCount(5))
    }

    // ---------- SnapshotCodec ----------

    @Test
    fun snapshotRoundTripPreservesAllFields() {
        val snapshot = AppSnapshot(
            foods = listOf(
                FoodItem(
                    id = "f1",
                    name = "鸡蛋",
                    category = "蛋类",
                    quantity = 2.5,
                    unit = "盒",
                    location = StorageLocation.REFRIGERATED,
                    expiryEpochDay = 20_600L,
                    barcode = "6901234567890",
                    imageUrl = "https://example.com/egg.jpg",
                    status = FoodStatus.IN_STOCK,
                    source = FoodSource.BARCODE,
                    createdAt = 1_700_000_000_000L,
                ),
            ),
            productMemories = listOf(
                ProductMemory(
                    barcode = "6901234567890",
                    name = "某品牌鸡蛋",
                    brand = "某品牌",
                    specification = "10枚",
                    category = "蛋类",
                    imageUrl = "",
                    shelfLifeDays = 30,
                    updatedAt = 1_700_000_100_000L,
                ),
            ),
            rescueRecords = listOf(
                RescueRecord(
                    id = "r1",
                    foodId = "f1",
                    foodName = "鸡蛋",
                    action = RecordAction.RESCUED,
                    recipeId = "52772",
                    recipeName = "Teriyaki",
                    processedAt = 1_700_000_200_000L,
                ),
            ),
            settings = UserSettings(expiryThresholdDays = 6),
        )

        val encoded = SnapshotCodec.encode(snapshot)
        val decoded = SnapshotCodec.decode(encoded)
        assertTrue(decoded is SnapshotDecodeResult.Success, "解码应成功: $decoded")
        val restored = (decoded as SnapshotDecodeResult.Success).snapshot
        assertEquals(snapshot, restored)
    }

    @Test
    fun corruptedOrFutureSnapshotFailsLoudly() {
        assertTrue(SnapshotCodec.decode("{not json") is SnapshotDecodeResult.Failure)
        assertTrue(SnapshotCodec.decode("[]") is SnapshotDecodeResult.Failure)
        assertTrue(SnapshotCodec.decode("{}") is SnapshotDecodeResult.Failure)
        val future = """{"schemaVersion":99,"foods":[],"productMemories":[],"rescueRecords":[],"settings":{"expiryThresholdDays":3}}"""
        val result = SnapshotCodec.decode(future)
        assertTrue(result is SnapshotDecodeResult.Failure)
        assertTrue(result.reason.contains("版本"))
    }

    @Test
    fun recipeCacheRoundTrip() {
        val cache = RecipeCache(
            ingredientKeys = listOf("egg", "tomato"),
            recipes = listOf(
                RecipeSummary(
                    id = "52772",
                    name = "Teriyaki Chicken Casserole",
                    imageUrl = "https://example.com/1.jpg",
                    category = "Chicken",
                    matchedFoodIds = listOf("f1"),
                    matchedFoodNames = listOf("鸡蛋"),
                    matchedIngredientKeys = listOf("egg"),
                    urgencyScore = 4,
                ),
            ),
            cachedAt = 1_700_000_300_000L,
        )
        val decoded = RecipeCacheCodec.decode(RecipeCacheCodec.encode(cache))
        assertNotNull(decoded)
        assertEquals(cache, decoded)
        assertNull(RecipeCacheCodec.decode("broken"))
    }

    // ---------- Base64（鸿蒙桥接传输载荷） ----------

    @Test
    fun base64RoundTripHandlesUtf8AndPadding() {
        val samples = listOf("", "a", "ab", "abc", "{\"meals\":[]}", "鸡蛋 100g\n番茄")
        for (s in samples) {
            val bytes = s.encodeToByteArray()
            val encoded = Base64.encode(bytes)
            assertTrue(Base64.decode(encoded).contentEquals(bytes), "roundtrip failed for $s")
        }
    }
}
