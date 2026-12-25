package com.example.foodrescueteam.platform

import com.example.foodrescueteam.data.Json
import com.example.foodrescueteam.data.JsonValue
import com.example.foodrescueteam.domain.rules.DateMath
import com.example.foodrescueteam.domain.rules.LocalDayParts
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.alloc
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.value
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import platform.posix.gettimeofday
import platform.posix.localtime_r
import platform.posix.time_tVar
import platform.posix.timeval
import platform.posix.tm
import kotlin.random.Random

/**
 * 鸿蒙端本地存储：通过 NAPI 桥接调用 ArkTS 侧 Preferences（键值存储）。
 */
private class OhosLocalStore : LocalStore {
    override suspend fun read(key: String): String? = withContext(Dispatchers.Main) {
        val value = OhosNativeBridge.storeGet(key)
        if (value.isEmpty()) null else value
    }

    override suspend fun write(key: String, value: String) {
        val ok = withContext(Dispatchers.Main) { OhosNativeBridge.storeSet(key, value) }
        if (!ok) throw StorageException("本地存储写入失败")
    }

    override suspend fun delete(key: String) {
        val ok = withContext(Dispatchers.Main) { OhosNativeBridge.storeDelete(key) }
        if (!ok) throw StorageException("本地存储删除失败")
    }
}

/**
 * 鸿蒙端 HTTP 引擎：经由 NAPI 桥接使用 ArkTS 的 @kit.NetworkKit http 模块发起请求。
 */
private class OhosHttpEngine : HttpEngine {
    override suspend fun get(url: String, headers: Map<String, String>): HttpResult {
        val headersJson = Json.stringify(
            JsonValue.Obj(headers.mapValues { (_, v) -> JsonValue.Str(v) }),
        )
        return withContext(Dispatchers.Main) {
            suspendCancellableCoroutine { continuation: CancellableContinuation<HttpResult> ->
                OhosNativeBridge.startHttpGet(url, headersJson, continuation)
            }
        }
    }
}

private class OhosDateProvider : DateProvider {
    @OptIn(ExperimentalForeignApi::class)
    override fun nowMillis(): Long = memScoped {
        val tv = alloc<timeval>()
        gettimeofday(tv.ptr, null)
        tv.tv_sec * 1000L + tv.tv_usec / 1000L
    }

    override fun todayEpochDay(): Long {
        val parts = localParts(nowMillis())
        return DateMath.daysFromCivil(parts.year, parts.month, parts.day)
    }

    @OptIn(ExperimentalForeignApi::class)
    override fun localParts(epochMillis: Long): LocalDayParts = memScoped {
        val time = alloc<time_tVar>()
        time.value = epochMillis / 1000L
        val local = alloc<tm>()
        localtime_r(time.ptr, local.ptr)
        LocalDayParts(
            year = local.tm_year + 1900,
            month = local.tm_mon + 1,
            day = local.tm_mday,
            hour = local.tm_hour,
            minute = local.tm_min,
        )
    }
}

private class OhosIdGenerator : IdGenerator {
    private var counter = 0
    override fun nextId(): String {
        counter += 1
        val time = OhosDateProvider().nowMillis().toString(16)
        val random = Random.nextInt(0, Int.MAX_VALUE).toString(16)
        return "$time-$counter-$random"
    }
}

actual fun createPlatformDependencies(): PlatformDependencies = PlatformDependencies(
    localStore = OhosLocalStore(),
    httpEngine = OhosHttpEngine(),
    dateProvider = OhosDateProvider(),
    idGenerator = OhosIdGenerator(),
)
