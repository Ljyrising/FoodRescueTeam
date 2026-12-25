package com.example.foodrescueteam.domain.model

/**
 * 存放位置。用于库存筛选与展示。
 */
enum class StorageLocation(val label: String, val emoji: String) {
    REFRIGERATED("冷藏", "🧊"),
    FROZEN("冷冻", "❄️"),
    ROOM_TEMP("常温", "🏠"),
}

/**
 * 食材状态。注意：“已过期”不是存储状态，而是读取时由当前日期与到期日比较派生。
 */
enum class FoodStatus(val label: String) {
    IN_STOCK("在库"),
    RESCUED("已救援"),
    DISCARDED("已丢弃"),
}

enum class FoodSource(val label: String) {
    MANUAL("手动录入"),
    BARCODE("条码查询"),
}

enum class RecordAction(val label: String) {
    RESCUED("已救援"),
    DISCARDED("已丢弃"),
}

/**
 * 库存食材记录。到期日使用 epochDay，时间使用 epochMillis，避免双端日期字符串格式差异。
 */
data class FoodItem(
    val id: String,
    val name: String,
    val category: String,
    val quantity: Double,
    val unit: String,
    val location: StorageLocation,
    val expiryEpochDay: Long,
    val barcode: String = "",
    val imageUrl: String = "",
    val status: FoodStatus = FoodStatus.IN_STOCK,
    val source: FoodSource = FoodSource.MANUAL,
    val createdAt: Long,
)

/**
 * 个人商品记忆。以条码区分商品种类，保存上次保质期天数，用于给出“估算”建议日期。
 */
data class ProductMemory(
    val barcode: String,
    val name: String,
    val brand: String,
    val specification: String,
    val category: String,
    val imageUrl: String,
    val shelfLifeDays: Int,
    val updatedAt: Long,
)

/**
 * 救援/丢弃历史记录。保存食材名称快照，删除或编辑原食材后历史仍可读。
 */
data class RescueRecord(
    val id: String,
    val foodId: String,
    val foodName: String,
    val action: RecordAction,
    val recipeId: String = "",
    val recipeName: String = "",
    val processedAt: Long,
)

/**
 * 菜谱方案摘要。matchedFoodIds 记录命中的临期食材，urgencyScore 为紧急程度总分。
 */
data class RecipeSummary(
    val id: String,
    val name: String,
    val imageUrl: String,
    val category: String,
    val matchedFoodIds: List<String>,
    val matchedFoodNames: List<String>,
    val matchedIngredientKeys: List<String>,
    val urgencyScore: Int,
)

data class RecipeIngredient(
    val name: String,
    val measure: String,
    val matched: Boolean,
)

data class RecipeDetail(
    val id: String,
    val name: String,
    val imageUrl: String,
    val category: String,
    val area: String,
    val instructions: String,
    val ingredients: List<RecipeIngredient>,
)

/**
 * 单道菜谱的中文机器翻译结果，按索引与详情页原文一一对应。
 * 空字符串表示该项未翻译，界面回退显示原文。
 */
data class RecipeTranslation(
    val recipeId: String,
    val title: String = "",
    val steps: List<String> = emptyList(),
    val ingredientNames: List<String> = emptyList(),
    val ingredientMeasures: List<String> = emptyList(),
    val translatedAt: Long = 0L,
)

/**
 * 最近一次成功或部分成功的菜谱方案缓存。
 */
data class RecipeCache(
    val ingredientKeys: List<String>,
    val recipes: List<RecipeSummary>,
    val cachedAt: Long,
)

data class UserSettings(
    val expiryThresholdDays: Int = DEFAULT_EXPIRY_THRESHOLD_DAYS,
) {
    companion object {
        const val DEFAULT_EXPIRY_THRESHOLD_DAYS = 3
        const val MIN_EXPIRY_THRESHOLD_DAYS = 1
        const val MAX_EXPIRY_THRESHOLD_DAYS = 7
    }
}

/**
 * 单个食材的异步查询状态（用于并行查询救援方案时的进度展示）。
 */
enum class QueryStatus {
    WAITING,
    LOADING,
    SUCCESS,
    FAILED,
}

/**
 * 个人商品记忆给出的到期日建议。suggestedEpochDay 只是估算，必须经用户确认。
 */
data class ProductSuggestion(
    val barcode: String,
    val name: String,
    val shelfLifeDays: Int,
    val suggestedEpochDay: Long,
)

/**
 * 核心数据快照：整体读写，保证食材、商品记忆、救援记录与设置的一致性。
 */
data class AppSnapshot(
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val foods: List<FoodItem> = emptyList(),
    val productMemories: List<ProductMemory> = emptyList(),
    val rescueRecords: List<RescueRecord> = emptyList(),
    val settings: UserSettings = UserSettings(),
) {
    companion object {
        const val CURRENT_SCHEMA_VERSION = 1
        val EMPTY = AppSnapshot()
    }
}
