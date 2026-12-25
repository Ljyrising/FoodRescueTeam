package com.example.foodrescueteam.domain.rules

/**
 * 系统固定维护的 30 种常见食材中英文映射。
 * 只有映射内的食材名称才能参与 TheMealDB 菜谱匹配；未映射食材仍可正常管理到期日。
 */
data class IngredientMapping(
    val chineseName: String,
    val englishName: String,
    val category: String,
) {
    /** TheMealDB filter.php?i= 使用的英文小写键。 */
    val lookupKey: String get() = englishName.lowercase()
}

object IngredientCatalog {

    val mappings: List<IngredientMapping> = listOf(
        IngredientMapping("鸡蛋", "Egg", "蛋类"),
        IngredientMapping("牛奶", "Milk", "乳制品"),
        IngredientMapping("酸奶", "Yogurt", "乳制品"),
        IngredientMapping("奶酪", "Cheese", "乳制品"),
        IngredientMapping("黄油", "Butter", "乳制品"),
        IngredientMapping("鸡肉", "Chicken", "肉类"),
        IngredientMapping("牛肉", "Beef", "肉类"),
        IngredientMapping("猪肉", "Pork", "肉类"),
        IngredientMapping("培根", "Bacon", "肉类"),
        IngredientMapping("番茄", "Tomato", "蔬菜"),
        IngredientMapping("土豆", "Potato", "蔬菜"),
        IngredientMapping("洋葱", "Onion", "蔬菜"),
        IngredientMapping("胡萝卜", "Carrot", "蔬菜"),
        IngredientMapping("青椒", "Green Pepper", "蔬菜"),
        IngredientMapping("黄瓜", "Cucumber", "蔬菜"),
        IngredientMapping("西兰花", "Broccoli", "蔬菜"),
        IngredientMapping("菠菜", "Spinach", "蔬菜"),
        IngredientMapping("蘑菇", "Mushroom", "蔬菜"),
        IngredientMapping("大蒜", "Garlic", "蔬菜"),
        IngredientMapping("卷心菜", "Cabbage", "蔬菜"),
        IngredientMapping("米饭", "Rice", "主食"),
        IngredientMapping("面粉", "Flour", "主食"),
        IngredientMapping("面包", "Bread", "主食"),
        IngredientMapping("意面", "Pasta", "主食"),
        IngredientMapping("苹果", "Apple", "水果"),
        IngredientMapping("香蕉", "Banana", "水果"),
        IngredientMapping("柠檬", "Lemon", "水果"),
        IngredientMapping("奶油", "Cream", "乳制品"),
        IngredientMapping("糖", "Sugar", "调味"),
        IngredientMapping("蜂蜜", "Honey", "调味"),
    )

    private val byChineseName: Map<String, IngredientMapping> =
        mappings.associateBy { normalizeName(it.chineseName) }

    fun normalizeName(raw: String): String =
        raw.trim().replace(" ", "").replace("\u3000", "").lowercase()

    fun findByName(rawName: String): IngredientMapping? = byChineseName[normalizeName(rawName)]

    fun isMapped(rawName: String): Boolean = findByName(rawName) != null

    /** 常用食材快捷标签（添加食材页）。 */
    val quickFoodNames: List<String> = listOf(
        "鸡蛋", "牛奶", "番茄", "酸奶", "土豆", "鸡肉", "面包", "苹果", "菠菜", "奶酪",
    )

    fun emojiForName(rawName: String): String {
        val category = findByName(rawName)?.category ?: CategoryClassifier.of(rawName)
        return emojiForCategory(category)
    }

    fun emojiForCategory(category: String): String = when {
        category.contains("蛋") -> "🥚"
        category.contains("乳") -> "🥛"
        category.contains("肉") -> "🍗"
        category.contains("蔬") -> "🥬"
        category.contains("水果") -> "🍎"
        category.contains("主食") -> "🍞"
        category.contains("调味") -> "🍯"
        else -> "🥡"
    }
}

/**
 * 食材分类推断：映射内的食材使用固定分类，其余按关键词粗略归类。
 */
object CategoryClassifier {
    fun of(rawName: String): String {
        IngredientCatalog.findByName(rawName)?.let { return it.category }
        val name = rawName.trim()
        return when {
            name.contains("奶") || name.contains("酪") -> "乳制品"
            name.contains("蛋") -> "蛋类"
            name.contains("肉") || name.contains("鱼") || name.contains("虾") || name.contains("鸡") ||
                name.contains("鸭") || name.contains("牛") || name.contains("猪") -> "肉类"
            name.contains("菜") || name.contains("瓜") || name.contains("豆") || name.contains("菇") ||
                name.contains("椒") || name.contains("葱") || name.contains("蒜") || name.contains("芹") ||
                name.contains("藕") || name.contains("笋") -> "蔬菜"
            name.contains("果") || name.contains("桃") || name.contains("橙") || name.contains("梨") ||
                name.contains("莓") || name.contains("蕉") -> "水果"
            name.contains("米") || name.contains("面") || name.contains("粥") || name.contains("馒头") ||
                name.contains("饼") || name.contains("饺") -> "主食"
            else -> "其他"
        }
    }
}
