package com.example.foodrescueteam.domain.rules

import com.example.foodrescueteam.domain.model.FoodItem
import com.example.foodrescueteam.domain.model.FoodStatus
import com.example.foodrescueteam.domain.model.StorageLocation

/**
 * 到期分组（派生结果，不存储）。
 */
enum class ExpiryGroup(val label: String, val subtitle: String) {
    EXPIRED("已过期", "请尽快处理，不建议食用"),
    TODAY("今天到期", "今天尽快吃掉"),
    WITHIN_3_DAYS("3 天内", "2 至 3 天内到期"),
    WITHIN_WEEK("一周内", "4 至 7 天内到期"),
    SAFE("安心区", "还有一周以上"),
}

data class RescueCandidate(
    val food: FoodItem,
    val daysLeft: Long,
    val ingredientKey: String,
    val ingredientLabel: String,
    /** 单项紧急权重 = 阈值 T - 剩余天数 D + 1，越接近到期越高。 */
    val urgencyWeight: Int,
)

object ExpiryRules {

    /** 剩余天数 = 到期日 - 当前日期。 */
    fun daysLeft(expiryEpochDay: Long, todayEpochDay: Long): Long = expiryEpochDay - todayEpochDay

    fun groupOf(daysLeft: Long): ExpiryGroup = when {
        daysLeft < 0L -> ExpiryGroup.EXPIRED
        daysLeft == 0L -> ExpiryGroup.TODAY
        daysLeft <= 3L -> ExpiryGroup.WITHIN_3_DAYS
        daysLeft <= 7L -> ExpiryGroup.WITHIN_WEEK
        else -> ExpiryGroup.SAFE
    }

    fun countdownText(daysLeft: Long): String = when {
        daysLeft < 0L -> "已过期 ${-daysLeft} 天"
        daysLeft == 0L -> "今天到期"
        else -> "还剩 $daysLeft 天"
    }

    /** 概览：今日待救援 = 在库且 daysLeft == 0；已过期 = 在库且 daysLeft < 0。 */
    fun todayExpiringCount(foods: List<FoodItem>, todayEpochDay: Long): Int =
        foods.count { it.status == FoodStatus.IN_STOCK && daysLeft(it.expiryEpochDay, todayEpochDay) == 0L }

    fun expiredCount(foods: List<FoodItem>, todayEpochDay: Long): Int =
        foods.count { it.status == FoodStatus.IN_STOCK && daysLeft(it.expiryEpochDay, todayEpochDay) < 0L }

    /**
     * 救援候选筛选：状态在库、0 <= 剩余天数 <= 阈值、名称有中英文映射。
     * 按剩余天数升序，相同剩余天数按名称稳定排序。
     */
    fun rescueCandidates(
        foods: List<FoodItem>,
        todayEpochDay: Long,
        thresholdDays: Int,
    ): List<RescueCandidate> {
        return foods.asSequence()
            .filter { it.status == FoodStatus.IN_STOCK }
            .mapNotNull { food ->
                val d = daysLeft(food.expiryEpochDay, todayEpochDay)
                if (d < 0L || d > thresholdDays) return@mapNotNull null
                val mapping = IngredientCatalog.findByName(food.name) ?: return@mapNotNull null
                RescueCandidate(
                    food = food,
                    daysLeft = d,
                    ingredientKey = mapping.lookupKey,
                    ingredientLabel = mapping.englishName,
                    urgencyWeight = (thresholdDays.toLong() - d + 1L).toInt(),
                )
            }
            .sortedWith(compareBy<RescueCandidate> { it.daysLeft }.thenBy { it.food.name }.thenBy { it.food.id })
            .toList()
    }

    /** 在库但临近到期却因未建立中英文映射而无法参与菜谱匹配的食材。 */
    fun unmappedNearExpiry(
        foods: List<FoodItem>,
        todayEpochDay: Long,
        thresholdDays: Int,
    ): List<FoodItem> = foods.filter { food ->
        if (food.status != FoodStatus.IN_STOCK) return@filter false
        val d = daysLeft(food.expiryEpochDay, todayEpochDay)
        d in 0L..thresholdDays.toLong() && !IngredientCatalog.isMapped(food.name)
    }

    /** 已过期且仍在库的食材（只提示处理，不进入菜谱匹配）。 */
    fun expiredInStock(foods: List<FoodItem>, todayEpochDay: Long): List<FoodItem> =
        foods.filter { it.status == FoodStatus.IN_STOCK && daysLeft(it.expiryEpochDay, todayEpochDay) < 0L }

    /** 按分组整理在库食材（可按存放位置过滤），组内按到期日升序、名称升序。 */
    fun groupInStock(
        foods: List<FoodItem>,
        todayEpochDay: Long,
        locationFilter: StorageLocation?,
    ): List<Pair<ExpiryGroup, List<FoodItem>>> {
        val inStock = foods.asSequence()
            .filter { it.status == FoodStatus.IN_STOCK }
            .filter { locationFilter == null || it.location == locationFilter }
            .sortedWith(compareBy<FoodItem> { it.expiryEpochDay }.thenBy { it.name }.thenBy { it.id })
            .toList()
        return ExpiryGroup.entries.mapNotNull { group ->
            val items = inStock.filter { groupOf(daysLeft(it.expiryEpochDay, todayEpochDay)) == group }
            if (items.isEmpty()) null else group to items
        }
    }
}
