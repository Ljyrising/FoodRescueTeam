package com.example.foodrescueteam.data.repository

import com.example.foodrescueteam.data.local.SnapshotCodec
import com.example.foodrescueteam.data.local.SnapshotDecodeResult
import com.example.foodrescueteam.data.local.StorageKeys
import com.example.foodrescueteam.domain.model.AppSnapshot
import com.example.foodrescueteam.domain.model.FoodItem
import com.example.foodrescueteam.domain.model.FoodStatus
import com.example.foodrescueteam.domain.model.ProductMemory
import com.example.foodrescueteam.domain.model.RecordAction
import com.example.foodrescueteam.domain.model.RescueRecord
import com.example.foodrescueteam.domain.model.UserSettings
import com.example.foodrescueteam.domain.rules.DemoData
import com.example.foodrescueteam.platform.DateProvider
import com.example.foodrescueteam.platform.IdGenerator
import com.example.foodrescueteam.platform.LocalStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

sealed interface OpResult {
    data object Success : OpResult
    data class Failure(val message: String) : OpResult
}

sealed interface CoreLoadResult {
    data class Ready(val snapshot: AppSnapshot) : CoreLoadResult
    data class RecoverableError(val message: String) : CoreLoadResult
}

/**
 * 核心数据仓库：食材、个人商品记忆、救援记录、设置的唯一写入口。
 * 每次变更先构造完整新快照，整体写入成功后才替换内存状态，失败保留操作前快照。
 */
class CoreRepository(
    private val localStore: LocalStore,
    private val dateProvider: DateProvider,
    private val idGenerator: IdGenerator,
) {
    private val mutex = Mutex()
    private var snapshot: AppSnapshot? = null

    fun currentSnapshot(): AppSnapshot? = snapshot

    suspend fun load(): CoreLoadResult {
        val text = try {
            localStore.read(StorageKeys.SNAPSHOT)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return CoreLoadResult.RecoverableError("无法读取本地数据：${e.message ?: "存储不可用"}。原始数据未被清空。")
        }
        if (text.isNullOrBlank()) {
            val empty = AppSnapshot.EMPTY
            snapshot = empty
            return CoreLoadResult.Ready(empty)
        }
        return when (val decoded = SnapshotCodec.decode(text)) {
            is SnapshotDecodeResult.Success -> {
                snapshot = decoded.snapshot
                CoreLoadResult.Ready(decoded.snapshot)
            }
            is SnapshotDecodeResult.Failure -> CoreLoadResult.RecoverableError(decoded.reason)
        }
    }

    private suspend fun mutate(
        noChangeMessage: String = "数据未发生变更",
        transform: (AppSnapshot) -> AppSnapshot?,
    ): OpResult = mutex.withLock {
        val current = snapshot ?: return OpResult.Failure("本地数据尚未加载完成，请稍后重试")
        val next = transform(current) ?: return OpResult.Failure(noChangeMessage)
        try {
            localStore.write(StorageKeys.SNAPSHOT, SnapshotCodec.encode(next))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return OpResult.Failure("保存失败，原有数据已保留，请重试")
        }
        snapshot = next
        OpResult.Success
    }

    /** 新增或编辑食材；同时可按需写入个人商品记忆（同一次原子写入）。 */
    suspend fun saveFood(food: FoodItem, memory: ProductMemory?): OpResult = mutate { current ->
        val existingIndex = current.foods.indexOfFirst { it.id == food.id }
        val foods = if (existingIndex >= 0) {
            current.foods.toMutableList().also { it[existingIndex] = food }
        } else {
            current.foods + food
        }
        val memories = if (memory != null) {
            current.productMemories.filterNot { it.barcode == memory.barcode } + memory
        } else {
            current.productMemories
        }
        current.copy(foods = foods, productMemories = memories)
    }

    /** 标记“吃掉了”：状态改为已救援并生成一条无菜谱关联的救援记录。 */
    suspend fun markEaten(foodId: String): OpResult = markHandled(foodId, RecordAction.RESCUED, recipeId = "", recipeName = "")

    /** 标记丢弃。 */
    suspend fun markDiscarded(foodId: String): OpResult =
        markHandled(foodId, RecordAction.DISCARDED, recipeId = "", recipeName = "")

    private suspend fun markHandled(
        foodId: String,
        action: RecordAction,
        recipeId: String,
        recipeName: String,
    ): OpResult = mutate(noChangeMessage = "该食材已处理或不存在，请刷新后重试") { current ->
        val target = current.foods.firstOrNull { it.id == foodId } ?: return@mutate null
        if (target.status != FoodStatus.IN_STOCK) return@mutate null
        val newStatus = if (action == RecordAction.RESCUED) FoodStatus.RESCUED else FoodStatus.DISCARDED
        val now = dateProvider.nowMillis()
        AppSnapshot(
            schemaVersion = current.schemaVersion,
            foods = current.foods.map { if (it.id == foodId) it.copy(status = newStatus) else it },
            productMemories = current.productMemories,
            rescueRecords = current.rescueRecords + RescueRecord(
                id = idGenerator.nextId(),
                foodId = target.id,
                foodName = target.name,
                action = action,
                recipeId = recipeId,
                recipeName = recipeName,
                processedAt = now,
            ),
            settings = current.settings,
        )
    }

    /**
     * 完成救援：勾选的临期食材状态改为已救援，并为每种食材生成关联菜谱的救援记录。
     * 状态与记录作为一次完整快照写入。
     */
    suspend fun completeRescue(foodIds: List<String>, recipeId: String, recipeName: String): OpResult {
        if (foodIds.isEmpty()) return OpResult.Failure("请至少勾选一种实际用掉的食材")
        return mutate(noChangeMessage = "所选食材已不在库存中，无法完成救援") { current ->
            val idSet = foodIds.toSet()
            val targets = current.foods.filter { it.id in idSet && it.status == FoodStatus.IN_STOCK }
            if (targets.isEmpty()) return@mutate null
            val now = dateProvider.nowMillis()
            val records = targets.map { food ->
                RescueRecord(
                    id = idGenerator.nextId(),
                    foodId = food.id,
                    foodName = food.name,
                    action = RecordAction.RESCUED,
                    recipeId = recipeId,
                    recipeName = recipeName,
                    processedAt = now,
                )
            }
            AppSnapshot(
                schemaVersion = current.schemaVersion,
                foods = current.foods.map { food ->
                    if (food.id in idSet && food.status == FoodStatus.IN_STOCK) {
                        food.copy(status = FoodStatus.RESCUED)
                    } else {
                        food
                    }
                },
                productMemories = current.productMemories,
                rescueRecords = current.rescueRecords + records,
                settings = current.settings,
            )
        }
    }

    /** 空库存时首次导入演示食材：追加一组相对今天日期的演示样本。 */
    suspend fun importDemoFoods(): OpResult = mutate { current ->
        val demo = DemoData.buildDemoFoods(
            todayEpochDay = dateProvider.todayEpochDay(),
            nowMillis = dateProvider.nowMillis(),
            newId = { idGenerator.nextId() },
        )
        current.copy(foods = current.foods + demo)
    }

    /**
     * 恢复演示数据：用新的演示食材替换当前全部食材，并清空救援历史记录，
     * 保留个人商品记忆与设置，避免重复叠加。
     */
    suspend fun restoreDemoData(): OpResult = mutate { current ->
        val demo = DemoData.buildDemoFoods(
            todayEpochDay = dateProvider.todayEpochDay(),
            nowMillis = dateProvider.nowMillis(),
            newId = { idGenerator.nextId() },
        )
        current.copy(foods = demo, rescueRecords = emptyList())
    }

    suspend fun updateThreshold(days: Int): OpResult {
        if (days !in UserSettings.MIN_EXPIRY_THRESHOLD_DAYS..UserSettings.MAX_EXPIRY_THRESHOLD_DAYS) {
            return OpResult.Failure("临期阈值必须为 1 至 7 天")
        }
        return mutate { current -> current.copy(settings = current.settings.copy(expiryThresholdDays = days)) }
    }

    fun findProductMemory(barcode: String): ProductMemory? =
        snapshot?.productMemories?.firstOrNull { it.barcode == barcode }
}
