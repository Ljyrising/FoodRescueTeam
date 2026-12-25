package com.example.foodrescueteam.data.remote

import com.example.foodrescueteam.data.Json
import com.example.foodrescueteam.data.asBool
import com.example.foodrescueteam.data.asInt
import com.example.foodrescueteam.data.asObject
import com.example.foodrescueteam.data.asString
import com.example.foodrescueteam.data.optString
import com.example.foodrescueteam.util.UrlEncode

/**
 * MyMemory 免费翻译接口适配（英译中）。
 * 接口无需密钥、匿名可用，单次查询文本上限约 500 字节，因此过长文本需按句/词分片后逐片翻译。
 */
object MyMemoryMapper {

    const val BASE_URL = "https://api.mymemory.translated.net/get"
    const val LANG_PAIR = "en|zh-CN"

    /** 接口限制 500 字节，留出余量避免边界失败。 */
    const val MAX_QUERY_BYTES = 450

    sealed interface Parsed {
        data class Success(val text: String) : Parsed
        data class Failure(val message: String) : Parsed
    }

    fun translateUrl(text: String): String =
        "$BASE_URL?q=${UrlEncode.encodeComponent(text)}&langpair=${UrlEncode.encodeComponent(LANG_PAIR)}"

    fun parseResponse(body: String): Parsed {
        val root = Json.parseOrNull(body)?.asObject()
            ?: return Parsed.Failure("翻译服务返回了无法识别的数据，请稍后重试")
        val status = root["responseStatus"].let { value ->
            value?.asString() ?: value?.asInt()?.toString()
        }?.trim()
        val raw = root["responseData"]?.asObject()?.optString("translatedText")?.trim().orEmpty()
        val quotaFinished = root["quotaFinished"]?.asBool() == true

        if (raw.contains("MYMEMORY WARNING", ignoreCase = true) ||
            raw.contains("QUERY LENGTH LIMIT", ignoreCase = true)
        ) {
            return Parsed.Failure("翻译服务今日免费额度已用完或请求过于频繁，请稍后再试")
        }
        if (status != null && status != "200") {
            return Parsed.Failure(messageForStatus(status))
        }
        if (raw.isEmpty()) {
            return Parsed.Failure("翻译服务未返回译文，请稍后重试")
        }
        if (quotaFinished) {
            return Parsed.Failure("翻译服务今日免费额度已用完，请明天再试")
        }
        return Parsed.Success(decodeHtmlEntities(raw).trim())
    }

    private fun messageForStatus(status: String): String = when (status) {
        "429" -> "翻译请求过于频繁，请稍后再试"
        "401", "403" -> "翻译服务额度已用完或暂不可用，请稍后再试"
        else -> "翻译服务暂时不可用（状态 $status），请稍后重试"
    }

    /**
     * 把文本切成每片 UTF-8 字节数不超过 [maxBytes] 的片段。
     * 优先在句末切分；单句超长时按词切分；单个词仍超长时按字符硬切。
     */
    fun chunkText(text: String, maxBytes: Int = MAX_QUERY_BYTES): List<String> {
        if (utf8Length(text) <= maxBytes) return listOf(text)
        val chunks = ArrayList<String>()
        val current = StringBuilder()

        fun flush() {
            if (current.isNotEmpty()) {
                chunks.add(current.toString().trim())
                current.clear()
            }
        }

        for (sentence in splitSentences(text)) {
            val candidate = if (current.isEmpty()) sentence else "$current $sentence"
            if (utf8Length(candidate) <= maxBytes) {
                current.clear()
                current.append(candidate)
                continue
            }
            flush()
            if (utf8Length(sentence) <= maxBytes) {
                current.append(sentence)
                continue
            }
            // 单句超长：按空格切词，逐词拼接成不超过上限的行
            var line = ""
            for (word in sentence.split(Regex("\\s+"))) {
                if (word.isEmpty()) continue
                val next = if (line.isEmpty()) word else "$line $word"
                if (line.isNotEmpty() && utf8Length(next) > maxBytes) {
                    chunks.add(line)
                    line = word
                } else {
                    line = next
                }
            }
            if (line.isNotEmpty()) current.append(line)
            flush()
        }
        flush()

        // 兜底：仍超长的片段（例如无空格长串）按字符硬切
        val result = ArrayList<String>()
        for (chunk in chunks) {
            if (utf8Length(chunk) <= maxBytes) {
                result.add(chunk)
            } else {
                result.addAll(hardSplit(chunk, maxBytes))
            }
        }
        return result.filter { it.isNotEmpty() }
    }

    private fun splitSentences(text: String): List<String> {
        val sentences = ArrayList<String>()
        val sb = StringBuilder()
        var i = 0
        while (i < text.length) {
            val ch = text[i]
            sb.append(ch)
            if (ch == '.' || ch == '!' || ch == '?' || ch == ';' ||
                ch == '。' || ch == '！' || ch == '？' || ch == '；'
            ) {
                val next = text.getOrNull(i + 1)
                if (next == null || next.isWhitespace()) {
                    val sentence = sb.toString().trim()
                    if (sentence.isNotEmpty()) sentences.add(sentence)
                    sb.clear()
                }
            }
            i++
        }
        val rest = sb.toString().trim()
        if (rest.isNotEmpty()) sentences.add(rest)
        return sentences
    }

    private fun hardSplit(text: String, maxBytes: Int): List<String> {
        val out = ArrayList<String>()
        val sb = StringBuilder()
        var bytes = 0
        var i = 0
        while (i < text.length) {
            val cp = codePointAt(text, i)
            val charCount = if (cp > 0xFFFF) 2 else 1
            val size = utf8CodePointLength(cp)
            if (bytes + size > maxBytes && sb.isNotEmpty()) {
                out.add(sb.toString())
                sb.clear()
                bytes = 0
            }
            sb.append(text, i, i + charCount)
            bytes += size
            i += charCount
        }
        if (sb.isNotEmpty()) out.add(sb.toString())
        return out
    }

    private fun codePointAt(text: String, index: Int): Int {
        val high = text[index]
        if (high.isHighSurrogate() && index + 1 < text.length) {
            val low = text[index + 1]
            if (low.isLowSurrogate()) {
                return 0x10000 + ((high.code - 0xD800) shl 10) + (low.code - 0xDC00)
            }
        }
        return high.code
    }

    private fun utf8CodePointLength(codePoint: Int): Int = when {
        codePoint <= 0x7F -> 1
        codePoint <= 0x7FF -> 2
        codePoint <= 0xFFFF -> 3
        else -> 4
    }

    fun utf8Length(text: String): Int = text.encodeToByteArray().size

    /** MyMemory 偶尔返回 HTML 实体，这里做常见反转义。 */
    fun decodeHtmlEntities(text: String): String {
        val numeric = Regex("&#(x?)([0-9a-fA-F]+);")
        var out = numeric.replace(text) { match ->
            val hex = match.groupValues[1].isNotEmpty()
            val cp = match.groupValues[2].let { if (hex) it.toIntOrNull(16) else it.toIntOrNull(10) }
            if (cp == null || cp <= 0 || cp > 0x10FFFF) match.value else codePointToString(cp)
        }
        out = out
            .replace("&quot;", "\"")
            .replace("&apos;", "'")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&nbsp;", " ")
            .replace("&amp;", "&")
        return out
    }

    private fun codePointToString(cp: Int): String =
        if (cp <= 0xFFFF) {
            cp.toChar().toString()
        } else {
            val v = cp - 0x10000
            charArrayOf(
                (0xD800 + (v shr 10)).toChar(),
                (0xDC00 + (v and 0x3FF)).toChar(),
            ).concatToString()
        }
}
