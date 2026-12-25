package com.example.foodrescueteam.data

/**
 * 轻量 JSON 解析与序列化，双端共享且不引入额外三方依赖，避免缺少鸿蒙变体的问题。
 */
sealed interface JsonValue {
    data class Obj(val fields: Map<String, JsonValue>) : JsonValue
    data class Arr(val items: List<JsonValue>) : JsonValue
    data class Str(val value: String) : JsonValue
    data class Num(val raw: String) : JsonValue {
        fun asLongOrNull(): Long? = raw.toLongOrNull() ?: raw.toDoubleOrNull()?.let {
            if (it.isNaN() || it.isInfinite()) null else it.toLong()
        }
        fun asIntOrNull(): Int? = raw.toIntOrNull() ?: asLongOrNull()?.toInt()
        fun asDoubleOrNull(): Double? = raw.toDoubleOrNull()
    }
    data class Bool(val value: Boolean) : JsonValue
    data object Null : JsonValue
}

class JsonParseException(message: String) : Exception(message)

object Json {

    fun parse(text: String): JsonValue {
        val parser = Parser(text)
        val value = parser.parseValue()
        parser.skipWhitespace()
        if (!parser.atEnd()) throw JsonParseException("JSON 末尾存在多余内容")
        return value
    }

    /** 解析失败返回 null，用于外部接口的容错场景。 */
    fun parseOrNull(text: String): JsonValue? = try {
        parse(text)
    } catch (e: JsonParseException) {
        null
    }

    fun stringify(value: JsonValue): String = StringBuilder().also { writeValue(it, value) }.toString()

    private fun writeValue(sb: StringBuilder, value: JsonValue) {
        when (value) {
            is JsonValue.Obj -> {
                sb.append('{')
                var first = true
                for ((k, v) in value.fields) {
                    if (!first) sb.append(',')
                    first = false
                    writeString(sb, k)
                    sb.append(':')
                    writeValue(sb, v)
                }
                sb.append('}')
            }
            is JsonValue.Arr -> {
                sb.append('[')
                value.items.forEachIndexed { index, item ->
                    if (index > 0) sb.append(',')
                    writeValue(sb, item)
                }
                sb.append(']')
            }
            is JsonValue.Str -> writeString(sb, value.value)
            is JsonValue.Num -> sb.append(value.raw)
            is JsonValue.Bool -> sb.append(if (value.value) "true" else "false")
            JsonValue.Null -> sb.append("null")
        }
    }

    private fun writeString(sb: StringBuilder, text: String) {
        sb.append('"')
        for (ch in text) {
            when (ch) {
                '"' -> sb.append("\\\"")
                '\\' -> sb.append("\\\\")
                '\n' -> sb.append("\\n")
                '\r' -> sb.append("\\r")
                '\t' -> sb.append("\\t")
                '\b' -> sb.append("\\b")
                '\u000C' -> sb.append("\\f")
                else -> {
                    if (ch.code < 0x20) {
                        sb.append("\\u")
                        sb.append(ch.code.toString(16).padStart(4, '0'))
                    } else {
                        sb.append(ch)
                    }
                }
            }
        }
        sb.append('"')
    }

    private class Parser(private val text: String) {
        private var index = 0

        fun atEnd(): Boolean = index >= text.length

        fun skipWhitespace() {
            while (index < text.length && text[index].let { it == ' ' || it == '\n' || it == '\r' || it == '\t' }) {
                index++
            }
        }

        fun parseValue(): JsonValue {
            skipWhitespace()
            if (index >= text.length) throw JsonParseException("JSON 内容为空")
            return when (val ch = text[index]) {
                '{' -> parseObject()
                '[' -> parseArray()
                '"' -> JsonValue.Str(parseString())
                't' -> parseLiteral("true", JsonValue.Bool(true))
                'f' -> parseLiteral("false", JsonValue.Bool(false))
                'n' -> parseLiteral("null", JsonValue.Null)
                else -> if (ch == '-' || ch in '0'..'9') parseNumber() else throw JsonParseException("无法识别的字符：$ch")
            }
        }

        private fun parseLiteral(literal: String, value: JsonValue): JsonValue {
            if (!text.startsWith(literal, index)) throw JsonParseException("无法识别的字面量")
            index += literal.length
            return value
        }

        private fun parseObject(): JsonValue.Obj {
            index++ // {
            val map = LinkedHashMap<String, JsonValue>()
            skipWhitespace()
            if (index < text.length && text[index] == '}') {
                index++
                return JsonValue.Obj(map)
            }
            while (true) {
                skipWhitespace()
                if (index >= text.length || text[index] != '"') throw JsonParseException("对象的键必须是字符串")
                val key = parseString()
                skipWhitespace()
                if (index >= text.length || text[index] != ':') throw JsonParseException("缺少冒号")
                index++
                val value = parseValue()
                map[key] = value
                skipWhitespace()
                if (index >= text.length) throw JsonParseException("对象未闭合")
                when (text[index]) {
                    ',' -> index++
                    '}' -> {
                        index++
                        return JsonValue.Obj(map)
                    }
                    else -> throw JsonParseException("对象成员之间缺少逗号")
                }
            }
        }

        private fun parseArray(): JsonValue.Arr {
            index++ // [
            val items = ArrayList<JsonValue>()
            skipWhitespace()
            if (index < text.length && text[index] == ']') {
                index++
                return JsonValue.Arr(items)
            }
            while (true) {
                items.add(parseValue())
                skipWhitespace()
                if (index >= text.length) throw JsonParseException("数组未闭合")
                when (text[index]) {
                    ',' -> index++
                    ']' -> {
                        index++
                        return JsonValue.Arr(items)
                    }
                    else -> throw JsonParseException("数组元素之间缺少逗号")
                }
            }
        }

        private fun parseString(): String {
            index++ // opening quote
            val sb = StringBuilder()
            while (index < text.length) {
                val ch = text[index++]
                when (ch) {
                    '"' -> return sb.toString()
                    '\\' -> {
                        if (index >= text.length) throw JsonParseException("转义序列不完整")
                        when (val esc = text[index++]) {
                            '"' -> sb.append('"')
                            '\\' -> sb.append('\\')
                            '/' -> sb.append('/')
                            'b' -> sb.append('\b')
                            'f' -> sb.append('\u000C')
                            'n' -> sb.append('\n')
                            'r' -> sb.append('\r')
                            't' -> sb.append('\t')
                            'u' -> {
                                if (index + 4 > text.length) throw JsonParseException("Unicode 转义不完整")
                                val hex = text.substring(index, index + 4)
                                val code = hex.toIntOrNull(16) ?: throw JsonParseException("无效的 Unicode 转义")
                                sb.append(code.toChar())
                                index += 4
                            }
                            else -> throw JsonParseException("无效的转义字符：$esc")
                        }
                    }
                    else -> sb.append(ch)
                }
            }
            throw JsonParseException("字符串未闭合")
        }

        private fun parseNumber(): JsonValue.Num {
            val start = index
            if (text[index] == '-') index++
            while (index < text.length && (text[index].isDigit() || text[index] in ".eE+-")) index++
            val raw = text.substring(start, index)
            if (raw.toDoubleOrNull() == null) throw JsonParseException("无效的数字：$raw")
            return JsonValue.Num(raw)
        }
    }
}

fun jsonObj(vararg fields: Pair<String, JsonValue>): JsonValue.Obj = JsonValue.Obj(linkedMapOf(*fields))
fun String.toJson(): JsonValue = JsonValue.Str(this)
fun Long.toJson(): JsonValue = JsonValue.Num(this.toString())
fun Int.toJson(): JsonValue = JsonValue.Num(this.toString())
fun Double.toJson(): JsonValue = JsonValue.Num(this.toString())
fun Boolean.toJson(): JsonValue = JsonValue.Bool(this)

fun JsonValue?.asObject(): Map<String, JsonValue>? = (this as? JsonValue.Obj)?.fields
fun JsonValue?.asArray(): List<JsonValue>? = (this as? JsonValue.Arr)?.items
fun JsonValue?.asString(): String? = (this as? JsonValue.Str)?.value
fun JsonValue?.asLong(): Long? = (this as? JsonValue.Num)?.asLongOrNull()
fun JsonValue?.asInt(): Int? = (this as? JsonValue.Num)?.asIntOrNull()
fun JsonValue?.asDouble(): Double? = (this as? JsonValue.Num)?.asDoubleOrNull()
fun JsonValue?.asBool(): Boolean? = (this as? JsonValue.Bool)?.value

fun Map<String, JsonValue>.optString(key: String): String? = this[key]?.asString()
fun Map<String, JsonValue>.optLong(key: String): Long? = this[key]?.asLong()
fun Map<String, JsonValue>.optInt(key: String): Int? = this[key]?.asInt()
fun Map<String, JsonValue>.optDouble(key: String): Double? = this[key]?.asDouble()
fun Map<String, JsonValue>.optArray(key: String): List<JsonValue>? = this[key]?.asArray()
fun Map<String, JsonValue>.optObject(key: String): Map<String, JsonValue>? = this[key]?.asObject()
