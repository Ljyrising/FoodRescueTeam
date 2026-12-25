package com.example.foodrescueteam.platform

import com.example.foodrescueteam.util.Base64
import kotlinx.cinterop.*
import kotlinx.coroutines.CancellableContinuation
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import platform.ArkTS.ArkTS_Napi_NativeModule.napi_callback
import platform.ArkTS.ArkTS_Napi_NativeModule.napi_call_function
import platform.ArkTS.ArkTS_Napi_NativeModule.napi_close_handle_scope
import platform.ArkTS.ArkTS_Napi_NativeModule.napi_create_function
import platform.ArkTS.ArkTS_Napi_NativeModule.napi_create_string_utf8
import platform.ArkTS.ArkTS_Napi_NativeModule.napi_env
import platform.ArkTS.ArkTS_Napi_NativeModule.napi_get_cb_info
import platform.ArkTS.ArkTS_Napi_NativeModule.napi_get_global
import platform.ArkTS.ArkTS_Napi_NativeModule.napi_get_named_property
import platform.ArkTS.ArkTS_Napi_NativeModule.napi_get_undefined
import platform.ArkTS.ArkTS_Napi_NativeModule.napi_get_value_bool
import platform.ArkTS.ArkTS_Napi_NativeModule.napi_get_value_int32
import platform.ArkTS.ArkTS_Napi_NativeModule.napi_get_value_string_utf8
import platform.ArkTS.ArkTS_Napi_NativeModule.napi_handle_scopeVar
import platform.ArkTS.ArkTS_Napi_NativeModule.napi_open_handle_scope
import platform.ArkTS.ArkTS_Napi_NativeModule.napi_value
import platform.ArkTS.ArkTS_Napi_NativeModule.napi_valueVar
import kotlin.experimental.ExperimentalNativeApi

private class HttpCallbackContext(
    val continuation: CancellableContinuation<HttpResult>,
)

/**
 * 鸿蒙端 NAPI 回调：ArkTS 宿主把网络请求结果以 (ok, status, base64Body) 回调进来。
 * 必须定义为顶层不可捕获的静态 C 函数。
 */
@OptIn(ExperimentalForeignApi::class, ExperimentalNativeApi::class)
private val httpResponseCallback: napi_callback = staticCFunction { envNullable, callBackInfo ->
    val env = envNullable!!
    try {
        memScoped {
            val argc = alloc<ULongVar>()
            argc.value = 3uL
            val argv = allocArray<napi_valueVar>(3)
            val thisArg = alloc<napi_valueVar>()
            val data = alloc<COpaquePointerVar>()
            napi_get_cb_info(env, callBackInfo, argc.ptr, argv, thisArg.ptr, data.ptr)
            val arg0 = argv.pointed.value
            val arg1 = (argv + 1)!!.pointed.value
            val arg2 = (argv + 2)!!.pointed.value
            val dataPtr = data.value
            if (dataPtr != null) {
                val ref = dataPtr.asStableRef<HttpCallbackContext>()
                val context = ref.get()
                val ok = alloc<BooleanVar>()
                ok.value = false
                napi_get_value_bool(env, arg0, ok.ptr)
                val status = alloc<IntVar>()
                status.value = 0
                napi_get_value_int32(env, arg1, status.ptr)
                val encoded = readJsString(env, arg2)
                val payload: HttpResult? = if (ok.value) {
                    HttpResult(status.value, Base64.decode(encoded))
                } else {
                    null
                }
                if (context.continuation.isActive) {
                    if (payload != null) {
                        context.continuation.resume(payload)
                    } else {
                        context.continuation.resumeWithException(NetworkException("网络不可用"))
                    }
                }
                ref.dispose()
            }
        }
    } catch (_: Throwable) {
        // 回调异常不能向 JS 引擎抛出
    }
    memScoped {
        val undefined = alloc<napi_valueVar>()
        napi_get_undefined(env, undefined.ptr)
        undefined.value
    }
}

@OptIn(ExperimentalForeignApi::class, ExperimentalNativeApi::class)
private fun readJsString(env: napi_env, value: napi_value?): String {
    if (value == null) return ""
    return memScoped {
        val length = alloc<ULongVar>()
        length.value = 0uL
        napi_get_value_string_utf8(env, value, null, 0uL, length.ptr)
        val size = length.value.toInt()
        if (size <= 0) return@memScoped ""
        val buffer = allocArray<ByteVar>(size + 1)
        napi_get_value_string_utf8(env, value, buffer, (size + 1).toULong(), length.ptr)
        buffer.toKString()
    }
}

@OptIn(ExperimentalForeignApi::class, ExperimentalNativeApi::class)
private fun MemScope.createJsString(env: napi_env, text: String): napi_value? {
    val out = alloc<napi_valueVar>()
    napi_create_string_utf8(env, text, text.encodeToByteArray().size.toULong(), out.ptr)
    return out.value
}

@OptIn(ExperimentalForeignApi::class, ExperimentalNativeApi::class)
internal object OhosNativeBridge {

    private var env: napi_env? = null

    fun install(napiEnv: napi_env) {
        env = napiEnv
    }

    private fun requireEnv(): napi_env =
        env ?: throw NetworkException("鸿蒙平台桥接尚未初始化")

    private inline fun <T> withHandleScope(env: napi_env, block: () -> T): T = memScoped {
        val scope = alloc<napi_handle_scopeVar>()
        napi_open_handle_scope(env, scope.ptr)
        try {
            block()
        } finally {
            napi_close_handle_scope(env, scope.value)
        }
    }

    /** 调用字符串入参的 JS 桥接函数，返回字符串结果（失败返回空串）。 */
    private fun callStringFunction(name: String, args: List<String>): String {
        val e = requireEnv()
        return withHandleScope(e) {
            memScoped {
                val global = alloc<napi_valueVar>()
                napi_get_global(e, global.ptr)
                val globalValue = global.value
                val function = alloc<napi_valueVar>()
                napi_get_named_property(e, globalValue, name, function.ptr)
                val functionValue = function.value
                if (globalValue == null || functionValue == null) return@memScoped ""
                val argv = allocArray<napi_valueVar>(args.size.coerceAtLeast(1))
                args.forEachIndexed { index, arg ->
                    (argv + index)!!.pointed.value = createJsString(e, arg)
                }
                val result = alloc<napi_valueVar>()
                napi_call_function(
                    e,
                    globalValue,
                    functionValue,
                    args.size.toULong(),
                    argv,
                    result.ptr,
                )
                readJsString(e, result.value)
            }
        }
    }

    fun storeGet(key: String): String = callStringFunction("__kmpStoreGet", listOf(key))

    fun storeSet(key: String, value: String): Boolean =
        callStringFunction("__kmpStoreSet", listOf(key, value)) == "1"

    fun storeDelete(key: String): Boolean =
        callStringFunction("__kmpStoreDelete", listOf(key)) == "1"

    /** 发起 GET 请求：调用 ArkTS 侧 __kmpHttpGet(url, headersJson, callback)，结果通过静态回调返回。 */
    fun startHttpGet(
        url: String,
        headersJson: String,
        continuation: CancellableContinuation<HttpResult>,
    ) {
        val e = try {
            requireEnv()
        } catch (t: Throwable) {
            if (continuation.isActive) {
                continuation.resumeWithException(NetworkException("鸿蒙平台桥接尚未初始化"))
            }
            return
        }
        try {
            withHandleScope(e) {
                memScoped {
                    val global = alloc<napi_valueVar>()
                    napi_get_global(e, global.ptr)
                    val globalValue = global.value
                    val function = alloc<napi_valueVar>()
                    napi_get_named_property(e, globalValue, "__kmpHttpGet", function.ptr)
                    val functionValue = function.value
                    if (globalValue == null || functionValue == null) {
                        if (continuation.isActive) {
                            continuation.resumeWithException(NetworkException("鸿蒙网络桥接未就绪"))
                        }
                        return@memScoped
                    }

                    val context = HttpCallbackContext(continuation)
                    val contextRef = StableRef.create(context)
                    val callback = alloc<napi_valueVar>()
                    napi_create_function(
                        e,
                        "kmpHttpCallback",
                        15uL,
                        httpResponseCallback,
                        contextRef.asCPointer(),
                        callback.ptr,
                    )

                    val argv = allocArray<napi_valueVar>(3)
                    argv.pointed.value = createJsString(e, url)
                    (argv + 1)!!.pointed.value = createJsString(e, headersJson)
                    (argv + 2)!!.pointed.value = callback.value
                    val result = alloc<napi_valueVar>()
                    napi_call_function(
                        e,
                        globalValue,
                        functionValue,
                        3uL,
                        argv,
                        result.ptr,
                    )
                    if (callback.value == null) {
                        contextRef.dispose()
                        if (continuation.isActive) {
                            continuation.resumeWithException(NetworkException("鸿蒙网络桥接初始化失败"))
                        }
                    }
                }
            }
        } catch (t: Throwable) {
            if (continuation.isActive) {
                continuation.resumeWithException(NetworkException("鸿蒙网络桥接调用失败"))
            }
        }
    }
}
