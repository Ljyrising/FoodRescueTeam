package com.example.foodrescueteam.data.local

import com.example.foodrescueteam.data.Json
import com.example.foodrescueteam.data.JsonParseException
import com.example.foodrescueteam.data.JsonValue
import com.example.foodrescueteam.data.asObject
import com.example.foodrescueteam.data.jsonObj
import com.example.foodrescueteam.data.optArray
import com.example.foodrescueteam.data.optDouble
import com.example.foodrescueteam.data.optInt
import com.example.foodrescueteam.data.optLong
import com.example.foodrescueteam.data.optObject
import com.example.foodrescueteam.data.optString
import com.example.foodrescueteam.data.toJson
import com.example.foodrescueteam.domain.model.AppSnapshot
import com.example.foodrescueteam.domain.model.FoodItem
import com.example.foodrescueteam.domain.model.FoodSource
import com.example.foodrescueteam.domain.model.FoodStatus
import com.example.foodrescueteam.domain.model.ProductMemory
import com.example.foodrescueteam.domain.model.RecipeCache
import com.example.foodrescueteam.domain.model.RecipeSummary
import com.example.foodrescueteam.domain.model.RecipeTranslation
import com.example.foodrescueteam.domain.model.RecordAction
import com.example.foodrescueteam.domain.model.RescueRecord
import com.example.foodrescueteam.domain.model.StorageLocation
import com.example.foodrescueteam.domain.model.UserSettings

object StorageKeys {
    const val SNAPSHOT = "app_snapshot_v1"
    const val RECIPE_CACHE = "recipe_cache_v1"
    const val RECIPE_TRANSLATIONS = "recipe_translations_v1"
}

sealed interface SnapshotDecodeResult {
    data class Success(val snapshot: AppSnapshot) : SnapshotDecodeResult
    data class Failure(val reason: String) : SnapshotDecodeResult
}

private class CodecException(message: String) : Exception(message)

/**
 * 核心数据快照的版本化编解码。读取时检查版本号：
 * - 当前版本：直接使用；
 * - 旧版本：按迁移规则补齐默认字段；
 * - 高于当前版本或数据损坏：返回失败（不得静默清空）。
 */
object SnapshotCodec {

    fun encode(snapshot: AppSnapshot): String {
        val root = jsonObj(
            "schemaVersion" to snapshot.schemaVersion.toJson(),
            "foods" to JsonValue.Arr(snapshot.foods.map { encodeFood(it) }),
            "productMemories" to JsonValue.Arr(snapshot.productMemories.map { encodeMemory(it) }),
            "rescueRecords" to JsonValue.Arr(snapshot.rescueRecords.map { encodeRecord(it) }),
            "settings" to jsonObj(
                "expiryThresholdDays" to snapshot.settings.expiryThresholdDays.toJson(),
            ),
        )
        return Json.stringify(root)
    }

    fun decode(text: String): SnapshotDecodeResult {
        val root = try {
            Json.parse(text).asObject() ?: return SnapshotDecodeResult.Failure("本地数据格式异常：根节点不是对象")
        } catch (e: JsonParseException) {
            return SnapshotDecodeResult.Failure("本地数据已损坏：${e.message ?: "无法解析"}")
        }
        return try {
            decodeRoot(root)
        } catch (e: CodecException) {
            SnapshotDecodeResult.Failure("本地数据已损坏：${e.message ?: "字段缺失"}")
        }
    }

    private fun decodeRoot(root: Map<String, JsonValue>): SnapshotDecodeResult {
        val version = root.optInt("schemaVersion") ?: throw CodecException("缺少版本号")
        if (version > AppSnapshot.CURRENT_SCHEMA_VERSION) {
            return SnapshotDecodeResult.Failure(
                "本地数据版本（v$version）高于当前应用支持的版本（v${AppSnapshot.CURRENT_SCHEMA_VERSION}），请升级应用后再读取。",
            )
        }
        if (version < 1) throw CodecException("无效的版本号 $version")

        // 旧版本迁移入口：当前仅 v1，保留结构以便后续版本补齐默认字段。
        val migrated = migrate(root, version)
        return SnapshotDecodeResult.Success(parseSnapshot(migrated))
    }

    @Suppress("UNUSED_PARAMETER")
    private fun migrate(root: Map<String, JsonValue>, fromVersion: Int): Map<String, JsonValue> = root

    private fun parseSnapshot(root: Map<String, JsonValue>): AppSnapshot {
        val foods = root.optArray("foods")?.mapIndexed { index, item ->
            val obj = item.asObject() ?: throw CodecException("第 ${index + 1} 条食材格式异常")
            parseFood(obj)
        } ?: throw CodecException("缺少食材列表")

        val memories = root.optArray("productMemories")?.mapIndexed { index, item ->
            val obj = item.asObject() ?: throw CodecException("第 ${index + 1} 条商品记忆格式异常")
            parseMemory(obj)
        } ?: emptyList() // 旧版本可能没有该字段，按默认补齐

        val records = root.optArray("rescueRecords")?.mapIndexed { index, item ->
            val obj = item.asObject() ?: throw CodecException("第 ${index + 1} 条救援记录格式异常")
            parseRecord(obj)
        } ?: emptyList()

        val settingsObj = root.optObject("settings") ?: emptyMap()
        val threshold = settingsObj.optInt("expiryThresholdDays") ?: UserSettings.DEFAULT_EXPIRY_THRESHOLD_DAYS
        val settings = UserSettings(
            expiryThresholdDays = threshold.coerceIn(
                UserSettings.MIN_EXPIRY_THRESHOLD_DAYS,
                UserSettings.MAX_EXPIRY_THRESHOLD_DAYS,
            ),
        )
        return AppSnapshot(
            schemaVersion = AppSnapshot.CURRENT_SCHEMA_VERSION,
            foods = foods,
            productMemories = memories,
            rescueRecords = records,
            settings = settings,
        )
    }

    private fun parseFood(obj: Map<String, JsonValue>): FoodItem {
        val id = obj.optString("id")?.takeIf { it.isNotBlank() } ?: throw CodecException("食材缺少 id")
        val name = obj.optString("name") ?: throw CodecException("食材缺少名称")
        val quantity = obj.optDouble("quantity") ?: throw CodecException("食材缺少数量")
        val expiry = obj.optLong("expiryEpochDay") ?: throw CodecException("食材缺少到期日")
        val createdAt = obj.optLong("createdAt") ?: throw CodecException("食材缺少创建时间")
        val location = parseEnum<StorageLocation>(obj.optString("location"), "存放位置")
        val status = obj.optString("status")?.let { parseEnum<FoodStatus>(it, "食材状态") } ?: FoodStatus.IN_STOCK
        val source = obj.optString("source")?.let { parseEnum<FoodSource>(it, "食材来源") } ?: FoodSource.MANUAL
        return FoodItem(
            id = id,
            name = name,
            category = obj.optString("category") ?: "",
            quantity = quantity,
            unit = obj.optString("unit")?.takeIf { it.isNotBlank() } ?: "个",
            location = location,
            expiryEpochDay = expiry,
            barcode = obj.optString("barcode") ?: "",
            imageUrl = obj.optString("imageUrl") ?: "",
            status = status,
            source = source,
            createdAt = createdAt,
        )
    }

    private fun parseMemory(obj: Map<String, JsonValue>): ProductMemory {
        val barcode = obj.optString("barcode")?.takeIf { it.isNotBlank() } ?: throw CodecException("商品记忆缺少条码")
        val name = obj.optString("name") ?: throw CodecException("商品记忆缺少名称")
        return ProductMemory(
            barcode = barcode,
            name = name,
            brand = obj.optString("brand") ?: "",
            specification = obj.optString("specification") ?: "",
            category = obj.optString("category") ?: "",
            imageUrl = obj.optString("imageUrl") ?: "",
            shelfLifeDays = obj.optInt("shelfLifeDays") ?: 0,
            updatedAt = obj.optLong("updatedAt") ?: 0L,
        )
    }

    private fun parseRecord(obj: Map<String, JsonValue>): RescueRecord {
        val id = obj.optString("id")?.takeIf { it.isNotBlank() } ?: throw CodecException("救援记录缺少 id")
        val foodId = obj.optString("foodId") ?: throw CodecException("救援记录缺少食材标识")
        val foodName = obj.optString("foodName") ?: throw CodecException("救援记录缺少食材名称")
        val processedAt = obj.optLong("processedAt") ?: throw CodecException("救援记录缺少处理时间")
        val action = parseEnum<RecordAction>(obj.optString("action"), "处理方式")
        return RescueRecord(
            id = id,
            foodId = foodId,
            foodName = foodName,
            action = action,
            recipeId = obj.optString("recipeId") ?: "",
            recipeName = obj.optString("recipeName") ?: "",
            processedAt = processedAt,
        )
    }

    private inline fun <reified E : Enum<E>> parseEnum(raw: String?, label: String): E {
        val entries = enumValues<E>()
        return entries.firstOrNull { it.name == raw }
            ?: throw CodecException("$label 无效：${raw ?: "缺失"}")
    }

    private fun encodeFood(food: FoodItem): JsonValue = jsonObj(
        "id" to food.id.toJson(),
        "name" to food.name.toJson(),
        "category" to food.category.toJson(),
        "quantity" to food.quantity.toJson(),
        "unit" to food.unit.toJson(),
        "location" to food.location.name.toJson(),
        "expiryEpochDay" to food.expiryEpochDay.toJson(),
        "barcode" to food.barcode.toJson(),
        "imageUrl" to food.imageUrl.toJson(),
        "status" to food.status.name.toJson(),
        "source" to food.source.name.toJson(),
        "createdAt" to food.createdAt.toJson(),
    )

    private fun encodeMemory(memory: ProductMemory): JsonValue = jsonObj(
        "barcode" to memory.barcode.toJson(),
        "name" to memory.name.toJson(),
        "brand" to memory.brand.toJson(),
        "specification" to memory.specification.toJson(),
        "category" to memory.category.toJson(),
        "imageUrl" to memory.imageUrl.toJson(),
        "shelfLifeDays" to memory.shelfLifeDays.toJson(),
        "updatedAt" to memory.updatedAt.toJson(),
    )

    private fun encodeRecord(record: RescueRecord): JsonValue = jsonObj(
        "id" to record.id.toJson(),
        "foodId" to record.foodId.toJson(),
        "foodName" to record.foodName.toJson(),
        "action" to record.action.name.toJson(),
        "recipeId" to record.recipeId.toJson(),
        "recipeName" to record.recipeName.toJson(),
        "processedAt" to record.processedAt.toJson(),
    )
}

/**
 * 菜谱缓存独立编解码。缓存损坏时返回 null（视为无缓存），不影响核心数据。
 */
object RecipeCacheCodec {

    fun encode(cache: RecipeCache): String = Json.stringify(
        jsonObj(
            "ingredientKeys" to JsonValue.Arr(cache.ingredientKeys.map { it.toJson() }),
            "cachedAt" to cache.cachedAt.toJson(),
            "recipes" to JsonValue.Arr(cache.recipes.map { encodeRecipe(it) }),
        ),
    )

    fun decode(text: String): RecipeCache? {
        val root = Json.parseOrNull(text)?.asObject() ?: return null
        val cachedAt = root.optLong("cachedAt") ?: return null
        val keys = root.optArray("ingredientKeys")?.mapNotNull { it.asStringSafe() } ?: emptyList()
        val recipes = root.optArray("recipes")?.mapNotNull { item ->
            val obj = item.asObject() ?: return@mapNotNull null
            val id = obj.optString("id")?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
            val name = obj.optString("name") ?: return@mapNotNull null
            RecipeSummary(
                id = id,
                name = name,
                imageUrl = obj.optString("imageUrl") ?: "",
                category = obj.optString("category") ?: "",
                matchedFoodIds = obj.optArray("matchedFoodIds")?.mapNotNull { it.asStringSafe() } ?: emptyList(),
                matchedFoodNames = obj.optArray("matchedFoodNames")?.mapNotNull { it.asStringSafe() } ?: emptyList(),
                matchedIngredientKeys = obj.optArray("matchedIngredientKeys")?.mapNotNull { it.asStringSafe() } ?: emptyList(),
                urgencyScore = obj.optInt("urgencyScore") ?: 0,
            )
        } ?: return null
        return RecipeCache(ingredientKeys = keys, recipes = recipes, cachedAt = cachedAt)
    }

    private fun JsonValue?.asStringSafe(): String? = (this as? JsonValue.Str)?.value

    private fun encodeRecipe(recipe: RecipeSummary): JsonValue = jsonObj(
        "id" to recipe.id.toJson(),
        "name" to recipe.name.toJson(),
        "imageUrl" to recipe.imageUrl.toJson(),
        "category" to recipe.category.toJson(),
        "matchedFoodIds" to JsonValue.Arr(recipe.matchedFoodIds.map { it.toJson() }),
        "matchedFoodNames" to JsonValue.Arr(recipe.matchedFoodNames.map { it.toJson() }),
        "matchedIngredientKeys" to JsonValue.Arr(recipe.matchedIngredientKeys.map { it.toJson() }),
        "urgencyScore" to recipe.urgencyScore.toJson(),
    )
}

/**
 * 菜谱中文译文缓存的版本化编解码，key 为菜谱标识。
 * 译文与菜谱原文分离存储，清除菜谱缓存时可一并清理。
 */
object TranslationCacheCodec {
    private const val VERSION = 1

    fun encode(items: Map<String, RecipeTranslation>): String = Json.stringify(
        jsonObj(
            "version" to VERSION.toJson(),
            "items" to JsonValue.Obj(
                items.entries.associate { (id, item) -> id to encodeTranslation(item) },
            ),
        ),
    )

    fun decode(text: String): Map<String, RecipeTranslation> {
        val root = Json.parseOrNull(text)?.asObject() ?: return emptyMap()
        val items = root.optObject("items") ?: return emptyMap()
        val out = LinkedHashMap<String, RecipeTranslation>()
        for ((id, value) in items) {
            val obj = value.asObject() ?: continue
            out[id] = RecipeTranslation(
                recipeId = id,
                title = obj.optString("title") ?: "",
                steps = obj.optArray("steps")?.mapNotNull { it.asStringSafe() } ?: emptyList(),
                ingredientNames = obj.optArray("ingredientNames")?.mapNotNull { it.asStringSafe() } ?: emptyList(),
                ingredientMeasures = obj.optArray("ingredientMeasures")?.mapNotNull { it.asStringSafe() } ?: emptyList(),
                translatedAt = obj.optLong("translatedAt") ?: 0L,
            )
        }
        return out
    }

    private fun JsonValue?.asStringSafe(): String? = (this as? JsonValue.Str)?.value

    private fun encodeTranslation(item: RecipeTranslation): JsonValue = jsonObj(
        "title" to item.title.toJson(),
        "steps" to JsonValue.Arr(item.steps.map { it.toJson() }),
        "ingredientNames" to JsonValue.Arr(item.ingredientNames.map { it.toJson() }),
        "ingredientMeasures" to JsonValue.Arr(item.ingredientMeasures.map { it.toJson() }),
        "translatedAt" to item.translatedAt.toJson(),
    )
}
