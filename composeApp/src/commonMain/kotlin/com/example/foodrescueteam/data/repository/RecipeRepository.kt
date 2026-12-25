package com.example.foodrescueteam.data.repository

import com.example.foodrescueteam.data.local.RecipeCacheCodec
import com.example.foodrescueteam.data.local.StorageKeys
import com.example.foodrescueteam.data.remote.TheMealDbMapper
import com.example.foodrescueteam.domain.model.QueryStatus
import com.example.foodrescueteam.domain.model.RecipeCache
import com.example.foodrescueteam.domain.model.RecipeDetail
import com.example.foodrescueteam.domain.model.RecipeSummary
import com.example.foodrescueteam.domain.rules.FetchedMeal
import com.example.foodrescueteam.domain.rules.RecipeRanking
import com.example.foodrescueteam.domain.rules.RescueCandidate
import com.example.foodrescueteam.platform.DateProvider
import com.example.foodrescueteam.platform.HttpEngine
import com.example.foodrescueteam.platform.LocalStore
import com.example.foodrescueteam.platform.NetworkException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

enum class PlanOutcomeStatus {
    SUCCESS,
    PARTIAL_SUCCESS,
    OFFLINE_CACHE,
    FAILED,
}

data class PlanOutcome(
    val status: PlanOutcomeStatus,
    val recipes: List<RecipeSummary> = emptyList(),
    val failedFoodIds: List<String> = emptyList(),
    val failedFoodNames: List<String> = emptyList(),
    val cachedAt: Long? = null,
    val ingredientKeys: List<String> = emptyList(),
)

sealed interface DetailOutcome {
    data class Success(val detail: RecipeDetail) : DetailOutcome
    data class Failure(val message: String) : DetailOutcome
}

/**
 * 菜谱数据仓库：多食材并行查询、合并排序、缓存回退与详情加载。
 */
class RecipeRepository(
    private val httpEngine: HttpEngine,
    private val localStore: LocalStore,
    private val dateProvider: DateProvider,
) {
    private val detailMemoryCache = HashMap<String, RecipeDetail>()

    /**
     * 为每种已选食材并行发起独立请求，单个请求 10 秒超时、失败隔离。
     * 至少一个成功：合并排序并写入缓存；全部失败：读取最近缓存或返回失败。
     */
    suspend fun generatePlan(
        selected: List<RescueCandidate>,
        thresholdDays: Int,
        onFoodStatus: (foodId: String, status: QueryStatus) -> Unit,
    ): PlanOutcome = withContext(Dispatchers.Default) {
        if (selected.isEmpty()) {
            return@withContext PlanOutcome(PlanOutcomeStatus.FAILED)
        }
        val outcomes: List<Pair<RescueCandidate, List<FetchedMeal>?>> = coroutineScope {
            selected.map { candidate ->
                async {
                    onFoodStatus(candidate.food.id, QueryStatus.LOADING)
                    val meals = fetchMeals(candidate.ingredientKey)
                    onFoodStatus(
                        candidate.food.id,
                        if (meals != null) QueryStatus.SUCCESS else QueryStatus.FAILED,
                    )
                    candidate to meals
                }
            }.awaitAll()
        }

        val successMap = LinkedHashMap<String, List<FetchedMeal>>()
        val failed = ArrayList<RescueCandidate>()
        for ((candidate, meals) in outcomes) {
            if (meals != null) successMap[candidate.food.id] = meals else failed.add(candidate)
        }

        if (successMap.isNotEmpty()) {
            val ranked = RecipeRanking.mergeAndRank(selected, successMap, thresholdDays)
            val cache = RecipeCache(
                ingredientKeys = selected.map { it.ingredientKey }.distinct(),
                recipes = ranked,
                cachedAt = dateProvider.nowMillis(),
            )
            // 缓存写入失败不影响本次方案展示。
            try {
                localStore.write(StorageKeys.RECIPE_CACHE, RecipeCacheCodec.encode(cache))
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // 忽略缓存写入异常
            }
            PlanOutcome(
                status = if (failed.isEmpty()) PlanOutcomeStatus.SUCCESS else PlanOutcomeStatus.PARTIAL_SUCCESS,
                recipes = ranked,
                failedFoodIds = failed.map { it.food.id },
                failedFoodNames = failed.map { it.food.name },
                cachedAt = cache.cachedAt,
                ingredientKeys = cache.ingredientKeys,
            )
        } else {
            val cached = readCache()
            if (cached != null && cached.recipes.isNotEmpty()) {
                PlanOutcome(
                    status = PlanOutcomeStatus.OFFLINE_CACHE,
                    recipes = cached.recipes,
                    failedFoodIds = failed.map { it.food.id },
                    failedFoodNames = failed.map { it.food.name },
                    cachedAt = cached.cachedAt,
                    ingredientKeys = cached.ingredientKeys,
                )
            } else {
                PlanOutcome(
                    status = PlanOutcomeStatus.FAILED,
                    failedFoodIds = failed.map { it.food.id },
                    failedFoodNames = failed.map { it.food.name },
                )
            }
        }
    }

    private suspend fun fetchMeals(ingredientKey: String): List<FetchedMeal>? {
        val response = try {
            withTimeoutOrNull(NETWORK_TIMEOUT_MS) {
                httpEngine.get(TheMealDbMapper.filterUrl(ingredientKey), DEFAULT_HEADERS)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: NetworkException) {
            null
        } catch (e: Exception) {
            null
        } ?: return null
        if (response.status !in 200..299) return null
        return TheMealDbMapper.parseFilterResponse(response.bodyText())
    }

    suspend fun loadRecipeDetail(recipeId: String, matchedKeys: Set<String>): DetailOutcome {
        val cached = detailMemoryCache[recipeId]
        if (cached != null) {
            return DetailOutcome.Success(TheMealDbMapper.markMatched(cached, matchedKeys))
        }
        val response = try {
            withTimeoutOrNull(NETWORK_TIMEOUT_MS) {
                httpEngine.get(TheMealDbMapper.lookupUrl(recipeId), DEFAULT_HEADERS)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: NetworkException) {
            return DetailOutcome.Failure("${e.message ?: "网络不可用"}，无法加载菜谱详情。请检查网络后重试。")
        } catch (e: Exception) {
            return DetailOutcome.Failure("网络异常，无法加载菜谱详情。请稍后重试。")
        } ?: return DetailOutcome.Failure("请求超时，无法加载菜谱详情。请检查网络后重试。")
        if (response.status !in 200..299) {
            return DetailOutcome.Failure("菜谱服务暂时不可用（HTTP ${response.status}），请稍后重试。")
        }
        val detail = TheMealDbMapper.parseLookupResponse(response.bodyText())
            ?: return DetailOutcome.Failure("未能获取该菜谱的详情，请稍后重试。")
        detailMemoryCache[recipeId] = detail
        return DetailOutcome.Success(TheMealDbMapper.markMatched(detail, matchedKeys))
    }

    suspend fun readCache(): RecipeCache? {
        val text = try {
            localStore.read(StorageKeys.RECIPE_CACHE)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return null
        } ?: return null
        return RecipeCacheCodec.decode(text)
    }

    /** 清除菜谱缓存：只删除独立缓存键，不影响食材、记录与设置。返回是否成功。 */
    suspend fun clearCache(): Boolean {
        detailMemoryCache.clear()
        return try {
            localStore.delete(StorageKeys.RECIPE_CACHE)
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            false
        }
    }

    companion object {
        const val NETWORK_TIMEOUT_MS = 10_000L
        val DEFAULT_HEADERS = mapOf(
            "Accept" to "application/json",
            "User-Agent" to "FoodRescueTeam/1.0 (KMP course project)",
        )
    }
}
