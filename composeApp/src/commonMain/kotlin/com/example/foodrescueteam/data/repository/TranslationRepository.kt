package com.example.foodrescueteam.data.repository

import com.example.foodrescueteam.data.local.StorageKeys
import com.example.foodrescueteam.data.local.TranslationCacheCodec
import com.example.foodrescueteam.data.remote.MyMemoryMapper
import com.example.foodrescueteam.domain.model.RecipeDetail
import com.example.foodrescueteam.domain.model.RecipeTranslation
import com.example.foodrescueteam.domain.rules.RecipeSteps
import com.example.foodrescueteam.domain.rules.isUsableFor
import com.example.foodrescueteam.platform.DateProvider
import com.example.foodrescueteam.platform.HttpEngine
import com.example.foodrescueteam.platform.LocalStore
import com.example.foodrescueteam.platform.NetworkException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withTimeoutOrNull

sealed interface TranslationOutcome {
    data class Success(val translation: RecipeTranslation) : TranslationOutcome
    data class Failure(val message: String) : TranslationOutcome
}

/**
 * 菜谱中文翻译仓库：调用 MyMemory 免费接口翻译名称、做法步骤、食材名称与用量，
 * 结果按菜谱标识持久化缓存，原文未变时不再重复请求、节省每日免费额度。
 */
class TranslationRepository(
    private val httpEngine: HttpEngine,
    private val localStore: LocalStore,
    private val dateProvider: DateProvider,
) {
    private val memoryCache = HashMap<String, RecipeTranslation>()

    /** 读取与当前详情结构匹配的缓存译文；无缓存或结构不一致返回 null。 */
    suspend fun cachedTranslation(detail: RecipeDetail): RecipeTranslation? {
        memoryCache[detail.id]?.let { if (it.isUsableFor(detail)) return it }
        val stored = readAll()[detail.id] ?: return null
        if (!stored.isUsableFor(detail)) return null
        memoryCache[detail.id] = stored
        return stored
    }

    /**
     * 翻译整份菜谱详情。任何一项请求失败都返回失败，避免展示半中半英的步骤；
     * 成功结果同时写入内存与本地缓存。
     */
    suspend fun translateRecipe(detail: RecipeDetail): TranslationOutcome {
        val originalSteps = RecipeSteps.parse(detail.instructions)
        val ingredientNames = detail.ingredients.map { it.name }
        val ingredientMeasures = detail.ingredients.map { it.measure }
        if (detail.name.isBlank() && originalSteps.isEmpty() && ingredientNames.all { it.isBlank() }) {
            return TranslationOutcome.Failure("该菜谱没有可翻译的内容")
        }
        cachedTranslation(detail)?.let { return TranslationOutcome.Success(it) }

        return try {
            val title = if (detail.name.isBlank()) "" else translateOne(detail.name)
            val steps = originalSteps.map { step -> if (step.isBlank()) step else translateOne(step) }
            val names = translateLines(ingredientNames)
            val measures = translateLines(ingredientMeasures)
            val translation = RecipeTranslation(
                recipeId = detail.id,
                title = title,
                steps = steps,
                ingredientNames = names,
                ingredientMeasures = measures,
                translatedAt = dateProvider.nowMillis(),
            )
            memoryCache[detail.id] = translation
            persist(translation)
            TranslationOutcome.Success(translation)
        } catch (e: CancellationException) {
            throw e
        } catch (e: TranslationCallException) {
            TranslationOutcome.Failure(e.message ?: "翻译失败，请稍后重试")
        }
    }

    /** 清除全部译文缓存；返回是否成功。 */
    suspend fun clearCache(): Boolean {
        memoryCache.clear()
        return try {
            localStore.delete(StorageKeys.RECIPE_TRANSLATIONS)
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            false
        }
    }

    /** 翻译单个字符串；超过接口长度上限时自动分片后拼接。 */
    private suspend fun translateOne(text: String): String {
        val chunks = MyMemoryMapper.chunkText(text)
        val sb = StringBuilder()
        for (chunk in chunks) {
            sb.append(requestTranslation(chunk))
        }
        return sb.toString()
    }

    /**
     * 批量翻译多行短文本（如食材名、用量）：把若干行用换行拼接后一次请求，
     * 返回行数与请求不一致时逐行回退为单独翻译。
     */
    private suspend fun translateLines(lines: List<String>): List<String> {
        val out = MutableList(lines.size) { "" }
        var i = 0
        while (i < lines.size) {
            if (lines[i].isBlank()) {
                out[i] = lines[i]
                i++
                continue
            }
            val batchIndexes = ArrayList<Int>()
            var joined = ""
            while (i < lines.size) {
                val text = lines[i]
                if (text.isBlank()) break
                val lineBytes = MyMemoryMapper.utf8Length(text)
                if (lineBytes > MyMemoryMapper.MAX_QUERY_BYTES) break
                val candidate = if (joined.isEmpty()) text else "$joined\n$text"
                if (joined.isNotEmpty() && MyMemoryMapper.utf8Length(candidate) > MyMemoryMapper.MAX_QUERY_BYTES) break
                joined = candidate
                batchIndexes.add(i)
                i++
            }
            if (batchIndexes.size == 1) {
                out[batchIndexes[0]] = translateOne(lines[batchIndexes[0]])
                continue
            }
            // 批量为空说明当前行本身超过上限：单独走分片翻译
            if (batchIndexes.isEmpty()) {
                out[i] = translateOne(lines[i])
                i++
                continue
            }
            val translated = requestTranslation(joined)
            val parts = translated.split("\n").map { it.trim() }
            if (parts.size == batchIndexes.size) {
                for ((position, index) in batchIndexes.withIndex()) {
                    val part = parts[position]
                    out[index] = if (part.isNotEmpty()) part else translateOne(lines[index])
                }
            } else {
                for (index in batchIndexes) {
                    out[index] = translateOne(lines[index])
                }
            }
        }
        return out
    }

    private suspend fun requestTranslation(text: String): String {
        val response = try {
            withTimeoutOrNull(NETWORK_TIMEOUT_MS) {
                httpEngine.get(MyMemoryMapper.translateUrl(text), DEFAULT_HEADERS)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: NetworkException) {
            throw TranslationCallException("网络不可用，无法翻译，请检查网络后重试")
        } catch (e: Exception) {
            throw TranslationCallException("翻译请求失败，请稍后重试")
        } ?: throw TranslationCallException("翻译请求超时，请检查网络后重试")

        if (response.status !in 200..299) {
            throw TranslationCallException("翻译服务暂时不可用（HTTP ${response.status}），请稍后重试")
        }
        return when (val parsed = MyMemoryMapper.parseResponse(response.bodyText())) {
            is MyMemoryMapper.Parsed.Success -> parsed.text
            is MyMemoryMapper.Parsed.Failure -> throw TranslationCallException(parsed.message)
        }
    }

    private suspend fun readAll(): Map<String, RecipeTranslation> {
        val text = try {
            localStore.read(StorageKeys.RECIPE_TRANSLATIONS)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return emptyMap()
        } ?: return emptyMap()
        return TranslationCacheCodec.decode(text)
    }

    /** 缓存写入失败不影响本次翻译展示。 */
    private suspend fun persist(translation: RecipeTranslation) {
        try {
            val all = readAll().toMutableMap()
            all[translation.recipeId] = translation
            localStore.write(StorageKeys.RECIPE_TRANSLATIONS, TranslationCacheCodec.encode(all))
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // 忽略写入异常
        }
    }

    private class TranslationCallException(message: String) : Exception(message)

    companion object {
        const val NETWORK_TIMEOUT_MS = 10_000L
        val DEFAULT_HEADERS = mapOf(
            "Accept" to "application/json",
            "User-Agent" to "FoodRescueTeam/1.0 (KMP course project)",
        )
    }
}
