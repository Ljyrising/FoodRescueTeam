package com.example.foodrescueteam.domain.rules

import com.example.foodrescueteam.domain.model.RecipeDetail
import com.example.foodrescueteam.domain.model.RecipeTranslation

/**
 * 菜谱做法解析：按行拆分，并剥离 TheMealDB 原文自带的序号（如 "1. xxx"、"Step 2: xxx"），
 * 避免与界面自带的步骤编号重复显示。
 */
object RecipeSteps {

    private val LEADING_NUMBER =
        Regex("^(?:step\\s*)?\\d{1,2}\\s*[.、)）:：](?:\\s+|$)", RegexOption.IGNORE_CASE)

    fun parse(instructions: String): List<String> =
        instructions
            .replace("\r\n", "\n")
            .replace('\r', '\n')
            .split('\n')
            .map { stripLeadingNumber(it.trim()) }
            .filter { it.isNotEmpty() }

    /** 去掉行首的步骤序号；整行只有序号时返回空串，交由调用方过滤。 */
    fun stripLeadingNumber(line: String): String =
        line.replace(LEADING_NUMBER, "").trim()
}

/** 译文与当前详情结构（步骤数、食材数）一致时才可展示，否则视为过期缓存。 */
fun RecipeTranslation.isUsableFor(detail: RecipeDetail): Boolean =
    recipeId == detail.id &&
        steps.size == RecipeSteps.parse(detail.instructions).size &&
        ingredientNames.size == detail.ingredients.size &&
        ingredientMeasures.size == detail.ingredients.size
