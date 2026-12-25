package com.example.foodrescueteam.platform

import android.content.Context
import android.content.SharedPreferences
import com.example.foodrescueteam.domain.rules.LocalDayParts
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL
import java.net.UnknownHostException
import java.util.Calendar
import java.util.UUID

/**
 * Android 侧应用上下文持有者，由 MainActivity 在 setContent 前初始化。
 */
object AndroidPlatformContext {
    private var appContext: Context? = null

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    fun require(): Context = appContext ?: error("AndroidPlatformContext 尚未初始化")
}

private class AndroidLocalStore : LocalStore {
    private val prefs: SharedPreferences by lazy {
        AndroidPlatformContext.require().getSharedPreferences("food_rescue_store", Context.MODE_PRIVATE)
    }

    override suspend fun read(key: String): String? = withContext(Dispatchers.IO) {
        prefs.getString(key, null)
    }

    override suspend fun write(key: String, value: String) {
        val ok = withContext(Dispatchers.IO) {
            prefs.edit().putString(key, value).commit()
        }
        if (!ok) throw StorageException("本地存储写入失败")
    }

    override suspend fun delete(key: String) {
        val ok = withContext(Dispatchers.IO) {
            prefs.edit().remove(key).commit()
        }
        if (!ok) throw StorageException("本地存储删除失败")
    }
}

private class AndroidHttpEngine : HttpEngine {
    override suspend fun get(url: String, headers: Map<String, String>): HttpResult = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            connection = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10_000
                readTimeout = 10_000
                instanceFollowRedirects = true
                setRequestProperty("Accept", "application/json")
                headers.forEach { (k, v) -> setRequestProperty(k, v) }
            }
            val status = connection.responseCode
            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val bytes = stream?.use { it.readBytes() } ?: ByteArray(0)
            HttpResult(status, bytes)
        } catch (e: SocketTimeoutException) {
            throw NetworkException("请求超时", e)
        } catch (e: UnknownHostException) {
            throw NetworkException("网络不可用", e)
        } catch (e: IOException) {
            throw NetworkException("网络不可用", e)
        } finally {
            connection?.disconnect()
        }
    }
}

private class AndroidDateProvider : DateProvider {
    override fun nowMillis(): Long = System.currentTimeMillis()

    override fun todayEpochDay(): Long {
        val p = localParts(nowMillis())
        return com.example.foodrescueteam.domain.rules.DateMath.daysFromCivil(p.year, p.month, p.day)
    }

    override fun localParts(epochMillis: Long): LocalDayParts {
        val calendar = Calendar.getInstance().apply { timeInMillis = epochMillis }
        return LocalDayParts(
            year = calendar.get(Calendar.YEAR),
            month = calendar.get(Calendar.MONTH) + 1,
            day = calendar.get(Calendar.DAY_OF_MONTH),
            hour = calendar.get(Calendar.HOUR_OF_DAY),
            minute = calendar.get(Calendar.MINUTE),
        )
    }
}

private class AndroidIdGenerator : IdGenerator {
    override fun nextId(): String = UUID.randomUUID().toString()
}

actual fun createPlatformDependencies(): PlatformDependencies = PlatformDependencies(
    localStore = AndroidLocalStore(),
    httpEngine = AndroidHttpEngine(),
    dateProvider = AndroidDateProvider(),
    idGenerator = AndroidIdGenerator(),
)
