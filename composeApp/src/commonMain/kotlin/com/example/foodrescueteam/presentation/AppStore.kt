package com.example.foodrescueteam.presentation

import com.example.foodrescueteam.data.repository.CoreLoadResult
import com.example.foodrescueteam.data.repository.CoreRepository
import com.example.foodrescueteam.data.repository.DetailOutcome
import com.example.foodrescueteam.data.repository.OpResult
import com.example.foodrescueteam.data.repository.PlanOutcomeStatus
import com.example.foodrescueteam.data.repository.ProductLookupResult
import com.example.foodrescueteam.data.repository.ProductRepository
import com.example.foodrescueteam.data.repository.RecipeRepository
import com.example.foodrescueteam.data.repository.SettingsRepository
import com.example.foodrescueteam.data.repository.TranslationOutcome
import com.example.foodrescueteam.data.repository.TranslationRepository
import com.example.foodrescueteam.domain.model.FoodItem
import com.example.foodrescueteam.domain.model.FoodSource
import com.example.foodrescueteam.domain.model.FoodStatus
import com.example.foodrescueteam.domain.model.ProductMemory
import com.example.foodrescueteam.domain.model.QueryStatus
import com.example.foodrescueteam.domain.model.RecipeCache
import com.example.foodrescueteam.domain.model.RecipeDetail
import com.example.foodrescueteam.domain.model.RecipeSummary
import com.example.foodrescueteam.domain.model.RecordAction
import com.example.foodrescueteam.domain.model.StorageLocation
import com.example.foodrescueteam.domain.rules.CategoryClassifier
import com.example.foodrescueteam.domain.rules.DateMath
import com.example.foodrescueteam.domain.rules.ExpiryRules
import com.example.foodrescueteam.domain.rules.IngredientCatalog
import com.example.foodrescueteam.domain.rules.StatsRules
import com.example.foodrescueteam.domain.rules.isUsableFor
import com.example.foodrescueteam.domain.rules.Validation
import com.example.foodrescueteam.platform.PlatformDependencies
import com.example.foodrescueteam.util.Formatters
import com.example.foodrescueteam.util.ImageLoader
import kotlin.concurrent.Volatile
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * 应用级状态持有者：编排页面状态、用例与数据仓库。
 * 页面只读取不可变 UiState 并发送事件，不直接访问 Repository 或平台能力。
 */
class AppStore(deps: PlatformDependencies) {

    private val dateProvider = deps.dateProvider
    private val idGenerator = deps.idGenerator

    private val coreRepository = CoreRepository(deps.localStore, deps.dateProvider, deps.idGenerator)
    private val recipeRepository = RecipeRepository(deps.httpEngine, deps.localStore, deps.dateProvider)
    private val productRepository = ProductRepository(deps.httpEngine, coreRepository, deps.dateProvider)
    private val translationRepository =
        TranslationRepository(deps.httpEngine, deps.localStore, deps.dateProvider)
    private val settingsRepository = SettingsRepository(coreRepository, recipeRepository, translationRepository)
    val imageLoader = ImageLoader(deps.httpEngine)

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    // ---------- 全局状态 ----------
    private val _coreState = MutableStateFlow<CoreUiState>(CoreUiState.Loading)
    val coreState: StateFlow<CoreUiState> = _coreState.asStateFlow()

    private val _tab = MutableStateFlow(BottomTab.FRIDGE)
    val tab: StateFlow<BottomTab> = _tab.asStateFlow()

    private val _subRoute = MutableStateFlow<SubRoute?>(null)
    val subRoute: StateFlow<SubRoute?> = _subRoute.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 16)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private fun emitMessage(text: String) {
        _messages.tryEmit(text)
    }

    // ---------- 页面状态 ----------
    private val _fridge = MutableStateFlow(FridgeUiState())
    val fridge: StateFlow<FridgeUiState> = _fridge.asStateFlow()

    private val _editor = MutableStateFlow(EditorUiState())
    val editor: StateFlow<EditorUiState> = _editor.asStateFlow()

    private val _rescue = MutableStateFlow(RescueUiState())
    val rescue: StateFlow<RescueUiState> = _rescue.asStateFlow()

    private val _detail = MutableStateFlow(DetailUiState())
    val detail: StateFlow<DetailUiState> = _detail.asStateFlow()

    private val _stats = MutableStateFlow(StatsUiState())
    val stats: StateFlow<StatsUiState> = _stats.asStateFlow()

    private val _settings = MutableStateFlow(SettingsUiState())
    val settings: StateFlow<SettingsUiState> = _settings.asStateFlow()

    // ---------- 异步竞态控制 ----------
    @Volatile
    private var rescueRequestSeq = 0
    private var rescueJob: Job? = null

    @Volatile
    private var barcodeRequestSeq = 0
    private var barcodeJob: Job? = null

    @Volatile
    private var detailRequestSeq = 0
    private var detailJob: Job? = null
    private var translationRequestSeq = 0
    private var translationJob: Job? = null
    private var activeRecipe: RecipeSummary? = null

    // ==================== 初始化与全局导航 ====================

    fun initialize() {
        scope.launch {
            _coreState.value = CoreUiState.Loading
            when (val result = coreRepository.load()) {
                is CoreLoadResult.Ready -> {
                    _coreState.value = CoreUiState.Ready
                    refreshFridge()
                    refreshStats()
                    refreshSettings()
                    rebuildRescue(keepSelection = false, keepPlan = false)
                }
                is CoreLoadResult.RecoverableError -> {
                    _coreState.value = CoreUiState.RecoverableError(result.message)
                }
            }
        }
    }

    fun retryLoadCore() = initialize()

    fun onTabSelected(target: BottomTab) {
        _tab.value = target
        when (target) {
            BottomTab.FRIDGE -> refreshFridge()
            BottomTab.STATS -> refreshStats()
            BottomTab.RESCUE -> scope.launch { rebuildRescue(keepSelection = true, keepPlan = true) }
        }
    }

    fun openSettings() {
        refreshSettings()
        _settings.update { it.copy(confirm = null, busy = false) }
        _subRoute.value = SubRoute.Settings
    }

    fun navigateBack() {
        when (val route = _subRoute.value) {
            is SubRoute.FoodEditor -> {
                if (_editor.value.saving) return
                _subRoute.value = null
                scope.launch { rebuildRescue(keepSelection = true, keepPlan = true) }
            }
            is SubRoute.RecipeDetailRoute -> {
                detailRequestSeq++
                detailJob?.cancel()
                translationRequestSeq++
                translationJob?.cancel()
                activeRecipe = null
                _subRoute.value = null
                scope.launch { rebuildRescue(keepSelection = true, keepPlan = true) }
            }
            SubRoute.Settings -> {
                _subRoute.value = null
                refreshFridge()
            }
            null -> Unit
        }
    }

    /** 核心数据变更后的统一刷新。 */
    private suspend fun refreshAfterCoreChange(resetPlan: Boolean, keepRescueSelection: Boolean) {
        refreshFridge()
        refreshStats()
        refreshSettings()
        rebuildRescue(keepSelection = keepRescueSelection, keepPlan = !resetPlan)
    }

    // ==================== 冰箱 ====================

    private fun refreshFridge(filter: StorageLocation? = _fridge.value.filter) {
        val snapshot = coreRepository.currentSnapshot() ?: return
        val today = dateProvider.todayEpochDay()
        val groups = ExpiryRules.groupInStock(snapshot.foods, today, filter).map { (group, items) ->
            FridgeGroupModel(
                group = group,
                items = items.map { food ->
                    val days = ExpiryRules.daysLeft(food.expiryEpochDay, today)
                    FoodCardModel(
                        food = food,
                        daysLeft = days,
                        group = group,
                        countdown = ExpiryRules.countdownText(days),
                        canEat = days >= 0L,
                    )
                },
            )
        }
        val inStock = snapshot.foods.count { it.status == FoodStatus.IN_STOCK }
        _fridge.value = _fridge.value.copy(
            todayRescueCount = ExpiryRules.todayExpiringCount(snapshot.foods, today),
            expiredCount = ExpiryRules.expiredCount(snapshot.foods, today),
            inStockTotal = inStock,
            filter = filter,
            groups = groups,
            isEmptyInventory = inStock == 0,
            isFilterEmpty = inStock > 0 && groups.isEmpty(),
        )
    }

    fun selectFridgeFilter(location: StorageLocation?) {
        refreshFridge(location)
    }

    fun requestEat(food: FoodItem) {
        _fridge.update { it.copy(confirm = FoodConfirmAction.Eat(food)) }
    }

    fun requestDiscard(food: FoodItem) {
        _fridge.update { it.copy(confirm = FoodConfirmAction.Discard(food)) }
    }

    fun dismissFoodConfirm() {
        if (_fridge.value.processing) return
        _fridge.update { it.copy(confirm = null) }
    }

    fun confirmFoodAction() {
        val action = _fridge.value.confirm ?: return
        if (_fridge.value.processing) return
        _fridge.update { it.copy(processing = true) }
        scope.launch {
            val result = when (action) {
                is FoodConfirmAction.Eat -> coreRepository.markEaten(action.food.id)
                is FoodConfirmAction.Discard -> coreRepository.markDiscarded(action.food.id)
            }
            when (result) {
                is OpResult.Success -> {
                    _fridge.update { it.copy(processing = false, confirm = null) }
                    refreshAfterCoreChange(resetPlan = true, keepRescueSelection = true)
                    val text = when (action) {
                        is FoodConfirmAction.Eat -> "已把「${action.food.name}」记为吃掉，救援战绩 +1"
                        is FoodConfirmAction.Discard -> "已把「${action.food.name}」记为丢弃"
                    }
                    emitMessage(text)
                }
                is OpResult.Failure -> {
                    _fridge.update { it.copy(processing = false) }
                    emitMessage(result.message)
                }
            }
        }
    }

    fun importDemoFoods() {
        scope.launch {
            when (val result = coreRepository.importDemoFoods()) {
                is OpResult.Success -> {
                    refreshAfterCoreChange(resetPlan = true, keepRescueSelection = true)
                    emitMessage("已导入 ${8} 种演示食材（到期日按今天生成）")
                }
                is OpResult.Failure -> emitMessage(result.message)
            }
        }
    }

    fun openAddFood() = openEditor(null)

    fun openEditFood(foodId: String) = openEditor(foodId)

    // ==================== 添加 / 编辑食材 ====================

    private fun openEditor(foodId: String?) {
        barcodeJob?.cancel()
        barcodeRequestSeq++
        if (foodId == null) {
            _editor.value = EditorUiState()
            _subRoute.value = SubRoute.FoodEditor(null)
            return
        }
        val snapshot = coreRepository.currentSnapshot() ?: return
        val food = snapshot.foods.firstOrNull { it.id == foodId }
        if (food == null) {
            emitMessage("未找到该食材，可能已被处理")
            refreshFridge()
            return
        }
        val memory = coreRepository.findProductMemory(food.barcode)
        val suggestion = if (food.barcode.isNotBlank()) productRepository.suggestionFor(food.barcode) else null
        _editor.value = EditorUiState(
            mode = EditorMode.EDIT,
            editingFoodId = food.id,
            inputMode = if (food.barcode.isNotBlank()) EditorInputMode.BARCODE else EditorInputMode.MANUAL,
            name = food.name,
            quantityText = Formatters.quantity(food.quantity),
            unit = food.unit,
            location = food.location,
            expiryEpochDay = food.expiryEpochDay,
            expiryEstimated = false,
            barcode = food.barcode,
            brand = "",
            specification = "",
            productCategory = food.category,
            imageUrl = food.imageUrl,
            shelfLifeText = memory?.shelfLifeDays?.takeIf { it > 0 }?.toString().orEmpty(),
            source = food.source,
            barcodeState = if (food.source == FoodSource.BARCODE && food.name.isNotBlank()) {
                BarcodeQueryState.Success(food.name)
            } else {
                BarcodeQueryState.Idle
            },
            suggestion = suggestion,
        )
        _subRoute.value = SubRoute.FoodEditor(food.id)
    }

    fun setEditorInputMode(mode: EditorInputMode) {
        _editor.update { state ->
            if (state.saving) state else state.copy(inputMode = mode)
        }
    }

    fun updateEditorName(value: String) {
        _editor.update { it.copy(name = value, errors = it.errors - EditorField.NAME) }
    }

    fun updateEditorQuantity(value: String) {
        _editor.update { it.copy(quantityText = value, errors = it.errors - EditorField.QUANTITY) }
    }

    fun updateEditorUnit(value: String) {
        _editor.update { it.copy(unit = value) }
    }

    fun updateEditorLocation(location: StorageLocation) {
        _editor.update { it.copy(location = location) }
    }

    fun updateEditorShelfLife(value: String) {
        _editor.update { it.copy(shelfLifeText = value, errors = it.errors - EditorField.SHELF_LIFE) }
    }

    fun applyQuickFoodName(name: String) {
        _editor.update { it.copy(name = name, errors = it.errors - EditorField.NAME) }
    }

    fun updateEditorBarcode(value: String) {
        _editor.update { state ->
            val changed = value.trim() != state.barcode.trim()
            val suggestion = if (Validation.validateBarcode(value) == null) {
                productRepository.suggestionFor(value.trim())
            } else {
                null
            }
            state.copy(
                barcode = value,
                errors = state.errors - EditorField.BARCODE,
                barcodeState = if (changed) BarcodeQueryState.Idle else state.barcodeState,
                brand = if (changed) "" else state.brand,
                specification = if (changed) "" else state.specification,
                productCategory = if (changed) "" else state.productCategory,
                imageUrl = if (changed) "" else state.imageUrl,
                source = if (changed) FoodSource.MANUAL else state.source,
                suggestion = suggestion,
            )
        }
    }

    fun clearEditorBarcode() {
        barcodeJob?.cancel()
        barcodeRequestSeq++
        _editor.update {
            it.copy(
                barcode = "",
                brand = "",
                specification = "",
                productCategory = "",
                imageUrl = "",
                barcodeState = BarcodeQueryState.Idle,
                suggestion = null,
                source = FoodSource.MANUAL,
                errors = it.errors - EditorField.BARCODE,
            )
        }
    }

    fun queryBarcode() {
        val state = _editor.value
        val barcode = state.barcode.trim()
        val error = Validation.validateBarcode(barcode)
        if (error != null) {
            _editor.update { it.copy(errors = it.errors + (EditorField.BARCODE to error)) }
            return
        }
        val seq = ++barcodeRequestSeq
        barcodeJob?.cancel()
        _editor.update {
            it.copy(
                barcodeState = BarcodeQueryState.Loading,
                errors = it.errors - EditorField.BARCODE,
                saveError = null,
            )
        }
        barcodeJob = scope.launch {
            val result = productRepository.lookup(barcode)
            if (seq != barcodeRequestSeq) return@launch
            _editor.update { current ->
                when (result) {
                    is ProductLookupResult.Success -> {
                        val product = result.product
                        current.copy(
                            inputMode = EditorInputMode.BARCODE,
                            name = product.name.ifBlank { current.name },
                            productCategory = product.category,
                            brand = product.brand,
                            specification = product.specification,
                            imageUrl = product.imageUrl,
                            source = FoodSource.BARCODE,
                            barcodeState = BarcodeQueryState.Success(product.name),
                            errors = current.errors - EditorField.NAME - EditorField.BARCODE,
                            suggestion = productRepository.suggestionFor(barcode),
                        )
                    }
                    ProductLookupResult.NotFound -> current.copy(
                        inputMode = EditorInputMode.MANUAL,
                        source = FoodSource.MANUAL,
                        barcodeState = BarcodeQueryState.NotFound,
                        suggestion = productRepository.suggestionFor(barcode),
                    )
                    is ProductLookupResult.NetworkError -> current.copy(
                        inputMode = EditorInputMode.MANUAL,
                        source = FoodSource.MANUAL,
                        barcodeState = BarcodeQueryState.Failed(result.message),
                        suggestion = productRepository.suggestionFor(barcode),
                    )
                }
            }
            if (result is ProductLookupResult.NotFound) {
                emitMessage("未找到该条码商品，已转为手动录入，条码已保留")
            } else if (result is ProductLookupResult.NetworkError) {
                emitMessage("${result.message}，已转为手动录入，条码已保留")
            }
        }
    }

    fun applyQuickExpiryDays(days: Int) {
        val date = dateProvider.todayEpochDay() + days
        _editor.update {
            it.copy(
                expiryEpochDay = date,
                expiryEstimated = true,
                errors = it.errors - EditorField.EXPIRY,
            )
        }
    }

    fun applyPickedExpiryDate(epochDay: Long) {
        _editor.update {
            it.copy(
                expiryEpochDay = epochDay,
                expiryEstimated = false,
                errors = it.errors - EditorField.EXPIRY,
            )
        }
    }

    fun adoptSuggestion() {
        val suggestion = _editor.value.suggestion ?: return
        _editor.update {
            it.copy(
                expiryEpochDay = suggestion.suggestedEpochDay,
                expiryEstimated = true,
                errors = it.errors - EditorField.EXPIRY,
            )
        }
        emitMessage("已填入估算日期，请核对包装后确认")
    }

    fun saveEditor() {
        val state = _editor.value
        if (state.saving) return
        val errors = LinkedHashMap<EditorField, String>()
        Validation.validateName(state.name)?.let { errors[EditorField.NAME] = it }
        Validation.validateQuantity(state.quantityText)?.let { errors[EditorField.QUANTITY] = it }
        Validation.validateExpiry(state.expiryEpochDay)?.let { errors[EditorField.EXPIRY] = it }
        if (state.barcode.isNotBlank()) {
            Validation.validateBarcode(state.barcode)?.let { errors[EditorField.BARCODE] = it }
        }
        Validation.validateShelfLife(state.shelfLifeText)?.let { errors[EditorField.SHELF_LIFE] = it }
        if (errors.isNotEmpty()) {
            _editor.update { it.copy(errors = errors, saveError = null) }
            emitMessage("请修正标红的字段后再保存")
            return
        }
        val snapshot = coreRepository.currentSnapshot()
        if (snapshot == null) {
            emitMessage("本地数据尚未加载完成，请稍后重试")
            return
        }
        val original = state.editingFoodId?.let { id -> snapshot.foods.firstOrNull { it.id == id } }
        val trimmedName = state.name.trim()
        val quantity = state.quantityText.trim().toDouble()
        val expiry = state.expiryEpochDay!!
        val barcode = state.barcode.trim()
        val category = when {
            state.productCategory.isNotBlank() -> state.productCategory.trim()
            original != null && original.name == trimmedName && original.category.isNotBlank() -> original.category
            else -> CategoryClassifier.of(trimmedName)
        }
        val now = dateProvider.nowMillis()
        val food = FoodItem(
            id = original?.id ?: idGenerator.nextId(),
            name = trimmedName,
            category = category,
            quantity = quantity,
            unit = state.unit.trim().ifBlank { "个" },
            location = state.location,
            expiryEpochDay = expiry,
            barcode = barcode,
            imageUrl = state.imageUrl.trim(),
            status = original?.status ?: FoodStatus.IN_STOCK,
            source = state.source,
            createdAt = original?.createdAt ?: now,
        )
        val shelfDays = state.shelfLifeText.trim().toIntOrNull()
        val memory = if (barcode.isNotEmpty() && shelfDays != null && shelfDays > 0) {
            ProductMemory(
                barcode = barcode,
                name = trimmedName,
                brand = state.brand.trim(),
                specification = state.specification.trim(),
                category = category,
                imageUrl = state.imageUrl.trim(),
                shelfLifeDays = shelfDays,
                updatedAt = now,
            )
        } else {
            null
        }

        _editor.update { it.copy(saving = true, saveError = null) }
        scope.launch {
            when (val result = coreRepository.saveFood(food, memory)) {
                is OpResult.Success -> {
                    _editor.update { it.copy(saving = false) }
                    _subRoute.value = null
                    refreshAfterCoreChange(resetPlan = true, keepRescueSelection = true)
                    val action = if (state.mode == EditorMode.EDIT) "已更新" else "已添加"
                    emitMessage("$action「$trimmedName」")
                }
                is OpResult.Failure -> {
                    _editor.update { it.copy(saving = false, saveError = result.message) }
                    emitMessage(result.message)
                }
            }
        }
    }

    // ==================== 救援方案 ====================

    private suspend fun rebuildRescue(keepSelection: Boolean, keepPlan: Boolean) {
        val snapshot = coreRepository.currentSnapshot() ?: return
        val today = dateProvider.todayEpochDay()
        val threshold = snapshot.settings.expiryThresholdDays
        val raw = ExpiryRules.rescueCandidates(snapshot.foods, today, threshold)
        val prev = _rescue.value
        val prevModels = prev.candidates.associateBy { it.candidate.food.id }
        val selectedIds = if (keepSelection) {
            prev.candidates.filter { it.selected }.map { it.candidate.food.id }.toSet()
        } else {
            emptySet()
        }
        val models = raw.map { candidate ->
            val old = prevModels[candidate.food.id]
            RescueCandidateModel(
                candidate = candidate,
                selected = candidate.food.id in selectedIds,
                status = if (keepPlan && old != null) old.status else QueryStatus.WAITING,
            )
        }
        var next = prev.copy(
            thresholdDays = threshold,
            candidates = models,
            allInStockCount = snapshot.foods.count { it.status == FoodStatus.IN_STOCK },
            unmappedNames = ExpiryRules.unmappedNearExpiry(snapshot.foods, today, threshold).map { it.name },
            expiredCount = ExpiryRules.expiredInStock(snapshot.foods, today).size,
            selectedCount = models.count { it.selected },
        )
        if (!keepPlan) {
            rescueJob?.cancel()
            rescueJob = null
            rescueRequestSeq++
            next = next.copy(
                planStatus = PlanStatus.IDLE,
                recipes = emptyList(),
                failedFoodIds = emptyList(),
                failedFoodNames = emptyList(),
                cachedAt = null,
                cachedPlan = recipeRepository.readCache(),
                errorMessage = null,
            )
        }
        _rescue.value = next
    }

    fun toggleRescueSelection(foodId: String) {
        val state = _rescue.value
        val target = state.candidates.firstOrNull { it.candidate.food.id == foodId } ?: return
        val selecting = !target.selected
        if (selecting && state.selectedCount >= Validation.MAX_RESCUE_SELECTION) {
            emitMessage("最多选择 ${Validation.MAX_RESCUE_SELECTION} 种临期食材")
            return
        }
        if (state.planStatus == PlanStatus.LOADING) {
            rescueJob?.cancel()
            rescueJob = null
            rescueRequestSeq++
        }
        val newSelected = if (selecting) state.selectedCount + 1 else state.selectedCount - 1
        val models = state.candidates.map { model ->
            val isTarget = model.candidate.food.id == foodId
            RescueCandidateModel(
                candidate = model.candidate,
                selected = if (isTarget) selecting else model.selected,
                status = QueryStatus.WAITING,
            )
        }
        // 选择变化后旧方案失效，回到空闲状态（保留最近缓存展示）。
        val reset = state.copy(
            candidates = models,
            selectedCount = newSelected,
            planStatus = PlanStatus.IDLE,
            recipes = emptyList(),
            failedFoodIds = emptyList(),
            failedFoodNames = emptyList(),
            cachedAt = null,
            errorMessage = null,
        )
        _rescue.value = reset
        scope.launch {
            // 刷新最近缓存（可能在设置中被清除）
            val cache = recipeRepository.readCache()
            if (_rescue.value.candidates == models) {
                _rescue.update { it.copy(cachedPlan = cache) }
            }
        }
    }

    fun generateRescuePlan() {
        val state = _rescue.value
        val selected = state.candidates.filter { it.selected }.map { it.candidate }
        val selectionError = Validation.validateSelectionCount(selected.size)
        if (selectionError != null) {
            emitMessage(selectionError)
            return
        }
        val seq = ++rescueRequestSeq
        rescueJob?.cancel()
        _rescue.update { current ->
            current.copy(
                planStatus = PlanStatus.LOADING,
                recipes = emptyList(),
                failedFoodIds = emptyList(),
                failedFoodNames = emptyList(),
                cachedAt = null,
                errorMessage = null,
                candidates = current.candidates.map { model ->
                    model.copy(
                        status = if (model.selected) QueryStatus.WAITING else QueryStatus.WAITING,
                    )
                },
            )
        }
        val threshold = state.thresholdDays
        rescueJob = scope.launch {
            val outcome = recipeRepository.generatePlan(
                selected = selected,
                thresholdDays = threshold,
                onFoodStatus = { foodId, status ->
                    if (seq == rescueRequestSeq) {
                        _rescue.update { current ->
                            current.copy(
                                candidates = current.candidates.map { model ->
                                    if (model.candidate.food.id == foodId) model.copy(status = status) else model
                                },
                            )
                        }
                    }
                },
            )
            if (seq != rescueRequestSeq) return@launch
            _rescue.update { current ->
                when (outcome.status) {
                    PlanOutcomeStatus.SUCCESS, PlanOutcomeStatus.PARTIAL_SUCCESS -> {
                        val cache = RecipeCache(
                            ingredientKeys = outcome.ingredientKeys,
                            recipes = outcome.recipes,
                            cachedAt = outcome.cachedAt ?: dateProvider.nowMillis(),
                        )
                        current.copy(
                            planStatus = if (outcome.status == PlanOutcomeStatus.SUCCESS) {
                                PlanStatus.SUCCESS
                            } else {
                                PlanStatus.PARTIAL_SUCCESS
                            },
                            recipes = outcome.recipes,
                            failedFoodIds = outcome.failedFoodIds,
                            failedFoodNames = outcome.failedFoodNames,
                            cachedAt = outcome.cachedAt,
                            cachedPlan = cache,
                            errorMessage = null,
                        )
                    }
                    PlanOutcomeStatus.OFFLINE_CACHE -> current.copy(
                        planStatus = PlanStatus.OFFLINE_CACHE,
                        recipes = outcome.recipes,
                        failedFoodIds = outcome.failedFoodIds,
                        failedFoodNames = outcome.failedFoodNames,
                        cachedAt = outcome.cachedAt,
                        errorMessage = null,
                    )
                    PlanOutcomeStatus.FAILED -> current.copy(
                        planStatus = PlanStatus.FAILED,
                        recipes = emptyList(),
                        failedFoodIds = outcome.failedFoodIds,
                        failedFoodNames = outcome.failedFoodNames,
                        cachedAt = null,
                        errorMessage = "无法连接菜谱服务，且本地没有可用的缓存方案。请检查网络后重试。",
                    )
                }
            }
        }
    }

    fun retryRescuePlan() = generateRescuePlan()

    // ==================== 菜谱详情与完成救援 ====================

    fun openRecipeDetail(recipe: RecipeSummary) {
        activeRecipe = recipe
        translationRequestSeq++
        translationJob?.cancel()
        val snapshot = coreRepository.currentSnapshot()
        val matchedKeys = recipe.matchedIngredientKeys.toMutableSet()
        if (matchedKeys.isEmpty()) {
            recipe.matchedFoodIds.forEach { id ->
                snapshot?.foods?.firstOrNull { it.id == id }?.let { food ->
                    IngredientCatalog.findByName(food.name)?.let { matchedKeys.add(it.lookupKey) }
                }
            }
        }
        _detail.value = DetailUiState(
            recipeId = recipe.id,
            name = recipe.name,
            imageUrl = recipe.imageUrl,
            category = recipe.category,
            matchedFoodNames = recipe.matchedFoodNames,
            matchedKeys = matchedKeys,
            loading = true,
        )
        _subRoute.value = SubRoute.RecipeDetailRoute(recipe)
        loadRecipeDetail(recipe.id, matchedKeys)
    }

    fun retryRecipeDetail() {
        val state = _detail.value
        if (state.recipeId.isEmpty()) return
        loadRecipeDetail(state.recipeId, state.matchedKeys)
    }

    private fun loadRecipeDetail(recipeId: String, matchedKeys: Set<String>) {
        val seq = ++detailRequestSeq
        detailJob?.cancel()
        _detail.update { it.copy(loading = true, error = null) }
        detailJob = scope.launch {
            val outcome = recipeRepository.loadRecipeDetail(recipeId, matchedKeys)
            if (seq != detailRequestSeq) return@launch
            when (outcome) {
                is DetailOutcome.Success -> {
                    val cachedTranslation = translationRepository.cachedTranslation(outcome.detail)
                    _detail.update {
                        it.copy(
                            loading = false,
                            detail = outcome.detail,
                            error = null,
                            translation = cachedTranslation ?: it.translation,
                        )
                    }
                }
                is DetailOutcome.Failure -> {
                    _detail.update { it.copy(loading = false, error = outcome.message) }
                }
            }
        }
    }

    /** 切换译文/原文；尚未翻译或译文已失效时发起翻译（失败后再次调用即为重试）。 */
    fun toggleTranslation() {
        val state = _detail.value
        if (state.translating) return
        if (state.showTranslation) {
            _detail.update { it.copy(showTranslation = false) }
            return
        }
        val detail = state.detail ?: return
        val cached = state.translation
        if (cached != null && cached.isUsableFor(detail)) {
            _detail.update { it.copy(showTranslation = true, translationError = null) }
            return
        }
        startTranslation(detail)
    }

    private fun startTranslation(detail: RecipeDetail) {
        val seq = ++translationRequestSeq
        translationJob?.cancel()
        _detail.update { it.copy(translating = true, translationError = null) }
        translationJob = scope.launch {
            val outcome = translationRepository.translateRecipe(detail)
            if (seq != translationRequestSeq) return@launch
            when (outcome) {
                is TranslationOutcome.Success -> _detail.update {
                    it.copy(
                        translating = false,
                        translation = outcome.translation,
                        showTranslation = true,
                        translationError = null,
                    )
                }
                is TranslationOutcome.Failure -> _detail.update {
                    it.copy(translating = false, translationError = outcome.message)
                }
            }
        }
    }

    fun openCompleteDialog() {
        val state = _detail.value
        if (state.detail == null || state.showCompleteDialog) return
        val snapshot = coreRepository.currentSnapshot() ?: return
        val today = dateProvider.todayEpochDay()
        val recipe = activeRecipe
        val matchedIds = recipe?.matchedFoodIds.orEmpty().toSet()
        var matchedFoods = snapshot.foods.filter { it.status == FoodStatus.IN_STOCK && it.id in matchedIds }
        if (matchedFoods.isEmpty() && state.matchedKeys.isNotEmpty()) {
            matchedFoods = snapshot.foods.filter { food ->
                food.status == FoodStatus.IN_STOCK &&
                    IngredientCatalog.findByName(food.name)?.lookupKey in state.matchedKeys
            }
        }
        if (matchedFoods.isEmpty()) {
            emitMessage("关联的临期食材已不在库存中")
            return
        }
        val consumables = matchedFoods.map { food ->
            ConsumableFood(
                foodId = food.id,
                name = food.name,
                countdown = ExpiryRules.countdownText(ExpiryRules.daysLeft(food.expiryEpochDay, today)),
                checked = true,
            )
        }
        _detail.update {
            it.copy(showCompleteDialog = true, consumables = consumables, dialogError = null)
        }
    }

    fun dismissCompleteDialog() {
        if (_detail.value.completing) return
        _detail.update { it.copy(showCompleteDialog = false, dialogError = null) }
    }

    fun toggleConsumable(foodId: String) {
        _detail.update { state ->
            state.copy(
                consumables = state.consumables.map { item ->
                    if (item.foodId == foodId) item.copy(checked = !item.checked) else item
                },
                dialogError = null,
            )
        }
    }

    fun confirmCompleteRescue() {
        val state = _detail.value
        if (state.completing) return
        val chosen = state.consumables.filter { it.checked }
        if (chosen.isEmpty()) {
            _detail.update { it.copy(dialogError = "请至少勾选一种实际用掉的食材") }
            return
        }
        val recipeId = state.recipeId
        val recipeName = state.name
        _detail.update { it.copy(completing = true, dialogError = null) }
        scope.launch {
            when (val result = coreRepository.completeRescue(chosen.map { it.foodId }, recipeId, recipeName)) {
                is OpResult.Success -> {
                    _detail.update { it.copy(completing = false, showCompleteDialog = false) }
                    activeRecipe = null
                    _subRoute.value = null
                    _tab.value = BottomTab.STATS
                    refreshAfterCoreChange(resetPlan = true, keepRescueSelection = false)
                    emitMessage("救援成功！${chosen.size} 种食材已记入战绩")
                }
                is OpResult.Failure -> {
                    _detail.update { it.copy(completing = false, dialogError = result.message) }
                }
            }
        }
    }

    // ==================== 战绩 ====================

    private fun refreshStats() {
        val snapshot = coreRepository.currentSnapshot() ?: return
        val today = dateProvider.todayEpochDay()
        val summary = StatsRules.summarize(snapshot.rescueRecords, today) { millis ->
            val parts = dateProvider.localParts(millis)
            DateMath.daysFromCivil(parts.year, parts.month, parts.day)
        }
        val bars = summary.last7Days.map { day ->
            DailyBarModel(
                epochDay = day.epochDay,
                label = DateMath.formatShortDate(day.epochDay),
                count = day.count,
            )
        }
        val history = summary.history.map { record ->
            val subtitle = when {
                record.action == RecordAction.RESCUED && record.recipeName.isNotBlank() ->
                    "通过菜谱「${record.recipeName}」完成救援"
                record.action == RecordAction.RESCUED -> "标记为吃掉，完成救援"
                else -> "标记丢弃"
            }
            HistoryRecordModel(
                id = record.id,
                foodName = record.foodName,
                action = record.action,
                subtitle = subtitle,
                timeText = Formatters.shortDateTime(record.processedAt) { dateProvider.localParts(it) },
            )
        }
        val monthly = summary.monthly
        _stats.value = StatsUiState(
            hasAnyRecord = summary.hasAnyRecord,
            monthLabel = DateMath.formatYearMonth(monthly.year, monthly.month),
            monthRescued = monthly.rescuedCount,
            monthDiscarded = monthly.discardedCount,
            rescueRatePercent = monthly.rescueRatePercent,
            last7Days = bars,
            history = history,
        )
    }

    // ==================== 设置 ====================

    private fun refreshSettings() {
        val snapshot = coreRepository.currentSnapshot() ?: return
        _settings.update {
            it.copy(thresholdDays = snapshot.settings.expiryThresholdDays)
        }
    }

    fun selectThreshold(days: Int) {
        val error = Validation.validateThreshold(days)
        if (error != null) {
            emitMessage(error)
            return
        }
        if (_settings.value.busy) return
        if (days == _settings.value.thresholdDays) return
        _settings.update { it.copy(busy = true) }
        scope.launch {
            when (val result = settingsRepository.updateThreshold(days)) {
                is OpResult.Success -> {
                    _settings.update { it.copy(busy = false, thresholdDays = days) }
                    refreshAfterCoreChange(resetPlan = true, keepRescueSelection = true)
                    emitMessage("临期阈值已更新为 $days 天，救援页候选已刷新")
                }
                is OpResult.Failure -> {
                    _settings.update { it.copy(busy = false) }
                    emitMessage(result.message)
                }
            }
        }
    }

    fun requestClearCache() {
        _settings.update { it.copy(confirm = SettingsConfirm.ClearCache) }
    }

    fun requestRestoreDemo() {
        _settings.update { it.copy(confirm = SettingsConfirm.RestoreDemo) }
    }

    fun dismissSettingsConfirm() {
        if (_settings.value.busy) return
        _settings.update { it.copy(confirm = null) }
    }

    fun confirmClearCache() {
        if (_settings.value.busy) return
        _settings.update { it.copy(confirm = null, busy = true) }
        scope.launch {
            when (val result = settingsRepository.clearRecipeCache()) {
                is OpResult.Success -> {
                    _settings.update { it.copy(busy = false) }
                    rebuildRescue(keepSelection = true, keepPlan = false)
                    emitMessage("菜谱缓存已清除，食材与战绩不受影响")
                }
                is OpResult.Failure -> {
                    _settings.update { it.copy(busy = false) }
                    emitMessage(result.message)
                }
            }
        }
    }

    fun confirmRestoreDemo() {
        if (_settings.value.busy) return
        _settings.update { it.copy(confirm = null, busy = true) }
        scope.launch {
            when (val result = settingsRepository.restoreDemoData()) {
                is OpResult.Success -> {
                    _settings.update { it.copy(busy = false) }
                    refreshAfterCoreChange(resetPlan = true, keepRescueSelection = false)
                    emitMessage("演示数据已恢复（到期日按今天重新生成）")
                }
                is OpResult.Failure -> {
                    _settings.update { it.copy(busy = false) }
                    emitMessage(result.message)
                }
            }
        }
    }
}
