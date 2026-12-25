package com.example.foodrescueteam.data.repository

/**
 * 设置仓库：临期阈值、清除缓存、恢复演示数据。
 */
class SettingsRepository(
    private val coreRepository: CoreRepository,
    private val recipeRepository: RecipeRepository,
    private val translationRepository: TranslationRepository,
) {
    suspend fun updateThreshold(days: Int): OpResult = coreRepository.updateThreshold(days)

    /** 同时清除菜谱方案缓存与对应的中文译文缓存。 */
    suspend fun clearRecipeCache(): OpResult {
        val recipeCleared = recipeRepository.clearCache()
        val translationCleared = translationRepository.clearCache()
        return if (recipeCleared && translationCleared) OpResult.Success
        else OpResult.Failure("清除缓存失败，请稍后重试")
    }

    suspend fun restoreDemoData(): OpResult = coreRepository.restoreDemoData()
}
