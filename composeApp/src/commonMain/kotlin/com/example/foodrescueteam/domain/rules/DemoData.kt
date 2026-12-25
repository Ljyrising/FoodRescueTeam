package com.example.foodrescueteam.domain.rules

import com.example.foodrescueteam.domain.model.FoodItem
import com.example.foodrescueteam.domain.model.FoodSource
import com.example.foodrescueteam.domain.model.FoodStatus
import com.example.foodrescueteam.domain.model.StorageLocation

/**
 * 演示食材：以导入当天为基准生成相对到期日，覆盖已过期、今天到期、2 天后、10 天后等样本，
 * 包含鸡蛋、牛奶、番茄等可匹配食材，以及未映射食材与已过期样本，便于演示分组和候选筛选。
 */
object DemoData {

    fun buildDemoFoods(
        todayEpochDay: Long,
        nowMillis: Long,
        newId: () -> String,
    ): List<FoodItem> {
        fun offset(days: Long): Long = todayEpochDay + days
        return listOf(
            FoodItem(
                id = newId(), name = "菠菜", category = "蔬菜", quantity = 1.0, unit = "把",
                location = StorageLocation.REFRIGERATED, expiryEpochDay = offset(-1),
                createdAt = nowMillis, source = FoodSource.MANUAL, status = FoodStatus.IN_STOCK,
            ),
            FoodItem(
                id = newId(), name = "番茄", category = "蔬菜", quantity = 2.0, unit = "个",
                location = StorageLocation.REFRIGERATED, expiryEpochDay = offset(0),
                createdAt = nowMillis, source = FoodSource.MANUAL, status = FoodStatus.IN_STOCK,
            ),
            FoodItem(
                id = newId(), name = "牛奶", category = "乳制品", quantity = 1.0, unit = "盒",
                location = StorageLocation.REFRIGERATED, expiryEpochDay = offset(1),
                createdAt = nowMillis, source = FoodSource.MANUAL, status = FoodStatus.IN_STOCK,
            ),
            FoodItem(
                id = newId(), name = "鸡蛋", category = "蛋类", quantity = 6.0, unit = "个",
                location = StorageLocation.REFRIGERATED, expiryEpochDay = offset(2),
                createdAt = nowMillis, source = FoodSource.MANUAL, status = FoodStatus.IN_STOCK,
            ),
            FoodItem(
                id = newId(), name = "豆腐", category = "其他", quantity = 1.0, unit = "盒",
                location = StorageLocation.REFRIGERATED, expiryEpochDay = offset(2),
                createdAt = nowMillis, source = FoodSource.MANUAL, status = FoodStatus.IN_STOCK,
            ),
            FoodItem(
                id = newId(), name = "面包", category = "主食", quantity = 1.0, unit = "袋",
                location = StorageLocation.ROOM_TEMP, expiryEpochDay = offset(5),
                createdAt = nowMillis, source = FoodSource.MANUAL, status = FoodStatus.IN_STOCK,
            ),
            FoodItem(
                id = newId(), name = "冷冻鸡胸肉", category = "肉类", quantity = 2.0, unit = "块",
                location = StorageLocation.FROZEN, expiryEpochDay = offset(6),
                createdAt = nowMillis, source = FoodSource.MANUAL, status = FoodStatus.IN_STOCK,
            ),
            FoodItem(
                id = newId(), name = "苹果", category = "水果", quantity = 4.0, unit = "个",
                location = StorageLocation.REFRIGERATED, expiryEpochDay = offset(10),
                createdAt = nowMillis, source = FoodSource.MANUAL, status = FoodStatus.IN_STOCK,
            ),
        )
    }
}
