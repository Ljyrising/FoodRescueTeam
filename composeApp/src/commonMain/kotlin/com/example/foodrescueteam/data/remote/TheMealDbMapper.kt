package com.example.foodrescueteam.data.remote

import com.example.foodrescueteam.data.Json
import com.example.foodrescueteam.data.JsonValue
import com.example.foodrescueteam.data.asArray
import com.example.foodrescueteam.data.asObject
import com.example.foodrescueteam.data.optArray
import com.example.foodrescueteam.data.optString
import com.example.foodrescueteam.domain.model.RecipeDetail
import com.example.foodrescueteam.domain.model.RecipeIngredient
import com.example.foodrescueteam.domain.rules.FetchedMeal
import com.example.foodrescueteam.util.UrlEncode

/**
 * TheMealDB 免费接口适配。DTO 仅存在于数据层，解析后立即映射为领域模型。
 */
object TheMealDbMapper {

    private const val BASE = "https://www.themealdb.com/api/json/v1/1"

    fun filterUrl(ingredientKey: String): String =
        "$BASE/filter.php?i=${UrlEncode.encodeComponent(ingredientKey)}"

    fun lookupUrl(recipeId: String): String =
        "$BASE/lookup.php?i=${UrlEncode.encodeComponent(recipeId)}"

    /**
     * 解析按食材查询的响应。
     * 返回 null 表示响应格式异常；返回空列表表示接口正常但无结果。
     */
    fun parseFilterResponse(body: String): List<FetchedMeal>? {
        val root = Json.parseOrNull(body)?.asObject() ?: return null
        val mealsValue = root["meals"] ?: return emptyList()
        if (mealsValue is JsonValue.Null) return emptyList()
        val items = mealsValue.asArray() ?: return null
        return items.mapNotNull { item ->
            val obj = item.asObject() ?: return@mapNotNull null
            val id = obj.optString("idMeal")?.trim().orEmpty()
            val name = obj.optString("strMeal")?.trim().orEmpty()
            if (id.isEmpty() || name.isEmpty()) return@mapNotNull null
            FetchedMeal(
                id = id,
                name = name,
                imageUrl = obj.optString("strMealThumb")?.trim().orEmpty(),
                category = obj.optString("strCategory")?.trim().orEmpty(),
            )
        }
    }

    /**
     * 解析菜谱详情响应，返回 null 表示未找到或格式异常。
     */
    fun parseLookupResponse(body: String): RecipeDetail? {
        val root = Json.parseOrNull(body)?.asObject() ?: return null
        val meals = root.optArray("meals") ?: return null
        val first = meals.firstOrNull()?.asObject() ?: return null
        val id = first.optString("idMeal")?.trim().orEmpty()
        val name = first.optString("strMeal")?.trim().orEmpty()
        if (id.isEmpty() || name.isEmpty()) return null

        val ingredients = ArrayList<RecipeIngredient>()
        for (i in 1..20) {
            val ingredient = first.optString("strIngredient$i")?.trim().orEmpty()
            if (ingredient.isEmpty()) continue
            val measure = first.optString("strMeasure$i")?.trim().orEmpty()
            ingredients.add(RecipeIngredient(name = ingredient, measure = measure, matched = false))
        }
        return RecipeDetail(
            id = id,
            name = name,
            imageUrl = first.optString("strMealThumb")?.trim().orEmpty(),
            category = first.optString("strCategory")?.trim().orEmpty(),
            area = first.optString("strArea")?.trim().orEmpty(),
            instructions = first.optString("strInstructions")?.trim().orEmpty(),
            ingredients = ingredients,
        )
    }

    /** 根据命中食材的英文键标记详情食材清单中的命中项（大小写与首尾空白不敏感）。 */
    fun markMatched(detail: RecipeDetail, matchedKeys: Set<String>): RecipeDetail {
        if (matchedKeys.isEmpty()) return detail
        val normalized = matchedKeys.map { normalizeIngredient(it) }.toSet()
        return detail.copy(
            ingredients = detail.ingredients.map { ing ->
                ing.copy(matched = normalized.contains(normalizeIngredient(ing.name)))
            },
        )
    }

    private fun normalizeIngredient(raw: String): String =
        raw.trim().lowercase().replace(Regex("\\s+"), " ")
}
