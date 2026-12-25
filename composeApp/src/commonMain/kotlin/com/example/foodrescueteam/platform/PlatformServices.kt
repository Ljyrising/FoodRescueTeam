package com.example.foodrescueteam.platform

import com.example.foodrescueteam.domain.rules.DateMath
import com.example.foodrescueteam.domain.rules.LocalDayParts

/**
 * 平台能力接口。共享层只依赖这些接口，由 Android / HarmonyOS 源码集分别实现。
 */
interface LocalStore {
    suspend fun read(key: String): String?
    suspend fun write(key: String, value: String)
    suspend fun delete(key: String)
}

data class HttpResult(val status: Int, val body: ByteArray) {
    fun bodyText(): String = body.decodeToString()
}

interface HttpEngine {
    /** 发起 GET 请求；网络不可用或超时抛出 [NetworkException]。非 2xx 也正常返回结果。 */
    suspend fun get(url: String, headers: Map<String, String> = emptyMap()): HttpResult
}

interface DateProvider {
    fun nowMillis(): Long
    fun todayEpochDay(): Long
    fun localParts(epochMillis: Long): LocalDayParts
}

interface IdGenerator {
    fun nextId(): String
}

class StorageException(message: String) : Exception(message)
class NetworkException(message: String, cause: Throwable? = null) : Exception(message, cause)

/** 默认按本地时间实现今日 epochDay 的日期提供者基类。 */
abstract class BaseDateProvider : DateProvider {
    override fun todayEpochDay(): Long {
        val p = localParts(nowMillis())
        return DateMath.daysFromCivil(p.year, p.month, p.day)
    }

    override fun localParts(epochMillis: Long): LocalDayParts = throw NotImplementedError()
}

class PlatformDependencies(
    val localStore: LocalStore,
    val httpEngine: HttpEngine,
    val dateProvider: DateProvider,
    val idGenerator: IdGenerator,
)

expect fun createPlatformDependencies(): PlatformDependencies
