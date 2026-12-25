package com.example.foodrescueteam.util

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.decodeToImageBitmap
import com.example.foodrescueteam.platform.HttpEngine
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull

/**
 * 轻量网络图片加载器：内存 LRU 缓存 + 失败记忆，不依赖三方图片库（避免缺少鸿蒙变体）。
 */
class ImageLoader(private val httpEngine: HttpEngine) {
    private val mutex = Mutex()
    private val cache = LinkedHashMap<String, ImageBitmap>()
    private val failed = HashSet<String>()

    suspend fun load(url: String): ImageBitmap? {
        val key = url.trim()
        if (key.isEmpty()) return null
        mutex.withLock {
            cache[key]?.let { return it }
            if (key in failed) return null
        }
        val bytes: ByteArray? = try {
            val result = withTimeoutOrNull(12_000L) {
                httpEngine.get(
                    key,
                    mapOf(
                        "Accept" to "image/*,image/webp,*/*",
                        "User-Agent" to "FoodRescueTeam/1.0 (KMP course project)",
                    ),
                )
            }
            if (result == null || result.status !in 200..299) null else result.body
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }
        val bitmap: ImageBitmap? = if (bytes == null || bytes.isEmpty()) null else try {
            bytes.decodeToImageBitmap()
        } catch (e: CancellationException) {
            throw e
        } catch (t: Throwable) {
            null
        }
        mutex.withLock {
            if (bitmap != null) {
                cache[key] = bitmap
                while (cache.size > MAX_CACHE_SIZE) {
                    val oldest = cache.keys.firstOrNull() ?: break
                    cache.remove(oldest)
                }
            } else {
                failed.add(key)
            }
        }
        return bitmap
    }

    companion object {
        private const val MAX_CACHE_SIZE = 48
    }
}
