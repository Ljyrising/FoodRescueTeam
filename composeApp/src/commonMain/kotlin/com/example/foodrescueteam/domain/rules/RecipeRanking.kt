package com.example.foodrescueteam.domain.rules

import com.example.foodrescueteam.domain.model.RecipeSummary

/**
 * 数据层从外部接口取回的菜谱摘要（DTO 映射后的中间结果），用于领域层合并排序。
 */
data class FetchedMeal(
    val id: String,
    val name: String,
    val imageUrl: String,
    val category: String,
)

/**
 * 合并、去重与排序规则：
 * 1. 按菜谱 id 去重，同一菜谱记录全部命中的临期食材；
 * 2. 先比较命中临期食材数量（多者靠前）；
 * 3. 命中数相同时比较紧急程度总分（单项权重 = T - D + 1）；
 * 4. 仍相同时按菜谱名称稳定排序，保证相同输入得到相同结果。
 */
object RecipeRanking {

    fun mergeAndRank(
        candidates: List<RescueCandidate>,
        resultsByFoodId: Map<String, List<FetchedMeal>>,
        thresholdDays: Int = 0,
    ): List<RecipeSummary> {
        data class Accumulator(
            val meal: FetchedMeal,
            val matchedFoods: MutableList<RescueCandidate> = mutableListOf(),
        )

        val byRecipeId = LinkedHashMap<String, Accumulator>()
        // 按候选食材顺序遍历，保证 matchedFoodIds 与名称顺序稳定。
        for (candidate in candidates) {
            val meals = resultsByFoodId[candidate.food.id] ?: continue
            val seenForFood = HashSet<String>()
            for (meal in meals) {
                if (!seenForFood.add(meal.id)) continue
                val acc = byRecipeId.getOrPut(meal.id) { Accumulator(meal) }
                if (acc.matchedFoods.none { it.food.id == candidate.food.id }) {
                    acc.matchedFoods.add(candidate)
                }
            }
        }

        return byRecipeId.values.map { acc ->
            val matched = acc.matchedFoods.sortedBy { it.daysLeft }
            val score = matched.sumOf { weightOf(it, thresholdDays) }
            RecipeSummary(
                id = acc.meal.id,
                name = acc.meal.name,
                imageUrl = acc.meal.imageUrl,
                category = acc.meal.category,
                matchedFoodIds = matched.map { it.food.id },
                matchedFoodNames = matched.map { it.food.name },
                matchedIngredientKeys = matched.map { it.ingredientKey }.distinct(),
                urgencyScore = score,
            )
        }.sortedWith(
            compareByDescending<RecipeSummary> { it.matchedFoodIds.size }
                .thenByDescending { it.urgencyScore }
                .thenBy { it.name.lowercase() }
                .thenBy { it.id },
        )
    }

    /**
     * 单项紧急权重：T - D + 1；D 为剩余天数，T 为临期阈值。
     * 未显式传入阈值（<= 0）时，回退为候选自身记录的权重，保证排序不失效。
     */
    fun weightOf(candidate: RescueCandidate, thresholdDays: Int): Int {
        val t = if (thresholdDays > 0) thresholdDays.toLong() else candidate.urgencyWeight + candidate.daysLeft - 1L
        return (t - candidate.daysLeft + 1L).toInt().coerceAtLeast(1)
    }
}
