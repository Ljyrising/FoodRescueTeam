package com.example.foodrescueteam.data.remote

import com.example.foodrescueteam.data.Json
import com.example.foodrescueteam.data.asObject
import com.example.foodrescueteam.data.optInt
import com.example.foodrescueteam.data.optObject
import com.example.foodrescueteam.data.optString

/**
 * Open Food Facts 商品信息 DTO（仅存在于数据层）。
 */
data class ProductDto(
    val name: String,
    val brand: String,
    val specification: String,
    val category: String,
    val imageUrl: String,
)

sealed interface ProductParseResult {
    data class Found(val product: ProductDto) : ProductParseResult
    data object NotFound : ProductParseResult
    data object Malformed : ProductParseResult
}

object OpenFoodFactsMapper {

    private const val FIELDS = "product_name,product_name_zh,brands,quantity,categories,image_url"

    fun productUrl(barcode: String): String =
        "https://world.openfoodfacts.org/api/v2/product/$barcode.json?fields=$FIELDS"

    fun parseProductResponse(body: String): ProductParseResult {
        val root = Json.parseOrNull(body)?.asObject() ?: return ProductParseResult.Malformed
        val status = root.optInt("status")
        if (status == 0) return ProductParseResult.NotFound
        val product = root.optObject("product") ?: return ProductParseResult.NotFound
        val nameZh = product.optString("product_name_zh")?.trim().orEmpty()
        val nameEn = product.optString("product_name")?.trim().orEmpty()
        val name = nameZh.ifEmpty { nameEn }
        if (name.isEmpty()) return ProductParseResult.NotFound

        val rawCategory = product.optString("categories")?.trim().orEmpty()
        val category = rawCategory.split(',').firstOrNull()?.trim()?.take(16).orEmpty()

        return ProductParseResult.Found(
            ProductDto(
                name = name,
                brand = product.optString("brands")?.trim().orEmpty(),
                specification = product.optString("quantity")?.trim().orEmpty(),
                category = category,
                imageUrl = product.optString("image_url")?.trim().orEmpty(),
            ),
        )
    }
}
