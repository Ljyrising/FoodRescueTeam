package com.example.foodrescueteam.presentation

import com.example.foodrescueteam.domain.model.FoodItem
import com.example.foodrescueteam.domain.model.FoodSource
import com.example.foodrescueteam.domain.model.ProductSuggestion
import com.example.foodrescueteam.domain.model.QueryStatus
import com.example.foodrescueteam.domain.model.RecipeCache
import com.example.foodrescueteam.domain.model.RecipeDetail
import com.example.foodrescueteam.domain.model.RecipeSummary
import com.example.foodrescueteam.domain.model.RecipeTranslation
import com.example.foodrescueteam.domain.model.RecordAction
import com.example.foodrescueteam.domain.model.StorageLocation
import com.example.foodrescueteam.domain.rules.ExpiryGroup
import com.example.foodrescueteam.domain.rules.RescueCandidate

sealed interface CoreUiState {
    data object Loading : CoreUiState
    data object Ready : CoreUiState
    data class RecoverableError(val message: String) : CoreUiState
}

enum class BottomTab(val label: String, val emoji: String) {
    FRIDGE("冰箱", "🧊"),
    RESCUE("救援", "🚑"),
    STATS("战绩", "🏆"),
}

sealed interface SubRoute {
    data class FoodEditor(val editingFoodId: String? = null) : SubRoute
    data class RecipeDetailRoute(val recipe: RecipeSummary) : SubRoute
    data object Settings : SubRoute
}

// ---------- 冰箱 ----------

sealed interface FoodConfirmAction {
    val food: FoodItem
    data class Eat(override val food: FoodItem) : FoodConfirmAction
    data class Discard(override val food: FoodItem) : FoodConfirmAction
}

data class FoodCardModel(
    val food: FoodItem,
    val daysLeft: Long,
    val group: ExpiryGroup,
    val countdown: String,
    val canEat: Boolean,
)

data class FridgeGroupModel(
    val group: ExpiryGroup,
    val items: List<FoodCardModel>,
)

data class FridgeUiState(
    val todayRescueCount: Int = 0,
    val expiredCount: Int = 0,
    val inStockTotal: Int = 0,
    val filter: StorageLocation? = null,
    val groups: List<FridgeGroupModel> = emptyList(),
    val isEmptyInventory: Boolean = false,
    val isFilterEmpty: Boolean = false,
    val confirm: FoodConfirmAction? = null,
    val processing: Boolean = false,
)

// ---------- 添加 / 编辑食材 ----------

enum class EditorMode { ADD, EDIT }

enum class EditorInputMode { MANUAL, BARCODE }

enum class EditorField { NAME, QUANTITY, EXPIRY, BARCODE, SHELF_LIFE }

sealed interface BarcodeQueryState {
    data object Idle : BarcodeQueryState
    data object Loading : BarcodeQueryState
    data class Success(val name: String) : BarcodeQueryState
    data object NotFound : BarcodeQueryState
    data class Failed(val reason: String) : BarcodeQueryState
}

data class EditorUiState(
    val mode: EditorMode = EditorMode.ADD,
    val editingFoodId: String? = null,
    val inputMode: EditorInputMode = EditorInputMode.MANUAL,
    val name: String = "",
    val quantityText: String = "1",
    val unit: String = "个",
    val location: StorageLocation = StorageLocation.REFRIGERATED,
    val expiryEpochDay: Long? = null,
    val expiryEstimated: Boolean = false,
    val barcode: String = "",
    val brand: String = "",
    val specification: String = "",
    val productCategory: String = "",
    val imageUrl: String = "",
    val shelfLifeText: String = "",
    val source: FoodSource = FoodSource.MANUAL,
    val errors: Map<EditorField, String> = emptyMap(),
    val barcodeState: BarcodeQueryState = BarcodeQueryState.Idle,
    val suggestion: ProductSuggestion? = null,
    val saving: Boolean = false,
    val saveError: String? = null,
)

// ---------- 救援 ----------

data class RescueCandidateModel(
    val candidate: RescueCandidate,
    val selected: Boolean = false,
    val status: QueryStatus = QueryStatus.WAITING,
)

enum class PlanStatus { IDLE, LOADING, SUCCESS, PARTIAL_SUCCESS, OFFLINE_CACHE, FAILED }

data class RescueUiState(
    val thresholdDays: Int = 3,
    val candidates: List<RescueCandidateModel> = emptyList(),
    val allInStockCount: Int = 0,
    val unmappedNames: List<String> = emptyList(),
    val expiredCount: Int = 0,
    val selectedCount: Int = 0,
    val planStatus: PlanStatus = PlanStatus.IDLE,
    val recipes: List<RecipeSummary> = emptyList(),
    val failedFoodIds: List<String> = emptyList(),
    val failedFoodNames: List<String> = emptyList(),
    val cachedAt: Long? = null,
    val cachedPlan: RecipeCache? = null,
    val errorMessage: String? = null,
)

// ---------- 菜谱详情 ----------

data class ConsumableFood(
    val foodId: String,
    val name: String,
    val countdown: String,
    val checked: Boolean,
)

data class DetailUiState(
    val recipeId: String = "",
    val name: String = "",
    val imageUrl: String = "",
    val category: String = "",
    val matchedFoodNames: List<String> = emptyList(),
    val matchedKeys: Set<String> = emptySet(),
    val loading: Boolean = true,
    val detail: RecipeDetail? = null,
    val error: String? = null,
    val showCompleteDialog: Boolean = false,
    val consumables: List<ConsumableFood> = emptyList(),
    val dialogError: String? = null,
    val completing: Boolean = false,
    val translation: RecipeTranslation? = null,
    val showTranslation: Boolean = false,
    val translating: Boolean = false,
    val translationError: String? = null,
)

// ---------- 战绩 ----------

data class DailyBarModel(
    val epochDay: Long,
    val label: String,
    val count: Int,
)

data class HistoryRecordModel(
    val id: String,
    val foodName: String,
    val action: RecordAction,
    val subtitle: String,
    val timeText: String,
)

data class StatsUiState(
    val hasAnyRecord: Boolean = false,
    val monthLabel: String = "",
    val monthRescued: Int = 0,
    val monthDiscarded: Int = 0,
    val rescueRatePercent: Int? = null,
    val last7Days: List<DailyBarModel> = emptyList(),
    val history: List<HistoryRecordModel> = emptyList(),
)

// ---------- 设置 ----------

sealed interface SettingsConfirm {
    data object ClearCache : SettingsConfirm
    data object RestoreDemo : SettingsConfirm
}

data class SettingsUiState(
    val thresholdDays: Int = 3,
    val confirm: SettingsConfirm? = null,
    val busy: Boolean = false,
)
