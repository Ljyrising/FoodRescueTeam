package com.example.foodrescueteam.data.repository

import com.example.foodrescueteam.data.remote.OpenFoodFactsMapper
import com.example.foodrescueteam.data.remote.ProductDto
import com.example.foodrescueteam.data.remote.ProductParseResult
import com.example.foodrescueteam.domain.model.ProductSuggestion
import com.example.foodrescueteam.platform.DateProvider
import com.example.foodrescueteam.platform.HttpEngine
import com.example.foodrescueteam.platform.NetworkException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withTimeoutOrNull

sealed interface ProductLookupResult {
    data class Success(val product: ProductDto) : ProductLookupResult
    data object NotFound : ProductLookupResult
    data class NetworkError(val message: String) : ProductLookupResult
}

/**
 * 条码商品查询与个人商品记忆。商品接口仅填充商品信息，不推断到期日。
 */
class ProductRepository(
    private val httpEngine: HttpEngine,
    private val coreRepository: CoreRepository,
    private val dateProvider: DateProvider,
) {
    suspend fun lookup(barcode: String): ProductLookupResult {
        val response = try {
            withTimeoutOrNull(RecipeRepository.NETWORK_TIMEOUT_MS) {
                httpEngine.get(
                    OpenFoodFactsMapper.productUrl(barcode),
                    mapOf(
                        "Accept" to "application/json",
                        "User-Agent" to "FoodRescueTeam/1.0 (KMP course project)",
                    ),
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: NetworkException) {
            return ProductLookupResult.NetworkError("${e.message ?: "网络不可用"}，商品查询失败")
        } catch (e: Exception) {
            return ProductLookupResult.NetworkError("网络异常，商品查询失败")
        } ?: return ProductLookupResult.NetworkError("请求超时，商品查询失败")

        if (response.status == 404) return ProductLookupResult.NotFound
        if (response.status !in 200..299) {
            return ProductLookupResult.NetworkError("商品服务暂时不可用（HTTP ${response.status}）")
        }
        return when (val parsed = OpenFoodFactsMapper.parseProductResponse(response.bodyText())) {
            is ProductParseResult.Found -> ProductLookupResult.Success(parsed.product)
            ProductParseResult.NotFound -> ProductLookupResult.NotFound
            ProductParseResult.Malformed -> ProductLookupResult.NetworkError("商品信息解析失败")
        }
    }

    /** 计算个人商品记忆的建议到期日（估算）：今天 + 上次保质期天数。 */
    fun suggestionFor(barcode: String): ProductSuggestion? {
        val memory = coreRepository.findProductMemory(barcode) ?: return null
        if (memory.shelfLifeDays <= 0) return null
        return ProductSuggestion(
            barcode = barcode,
            name = memory.name,
            shelfLifeDays = memory.shelfLifeDays,
            suggestedEpochDay = dateProvider.todayEpochDay() + memory.shelfLifeDays,
        )
    }
}
