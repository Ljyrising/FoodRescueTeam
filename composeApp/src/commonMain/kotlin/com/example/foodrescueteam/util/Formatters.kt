package com.example.foodrescueteam.util

import com.example.foodrescueteam.domain.rules.DateMath
import com.example.foodrescueteam.domain.rules.LocalDayParts

object Formatters {

    fun quantity(value: Double): String {
        val rounded = kotlin.math.round(value * 100.0) / 100.0
        val asLong = rounded.toLong()
        return if (rounded == asLong.toDouble()) asLong.toString()
        else {
            val text = rounded.toString()
            if (text.endsWith(".0")) text.dropLast(2) else text
        }
    }

    fun dateTime(epochMillis: Long, parts: (Long) -> LocalDayParts): String {
        val p = parts(epochMillis)
        return "${p.year}-${DateMath.pad2(p.month)}-${DateMath.pad2(p.day)} ${DateMath.pad2(p.hour)}:${DateMath.pad2(p.minute)}"
    }

    fun shortDateTime(epochMillis: Long, parts: (Long) -> LocalDayParts): String {
        val p = parts(epochMillis)
        return "${DateMath.pad2(p.month)}-${DateMath.pad2(p.day)} ${DateMath.pad2(p.hour)}:${DateMath.pad2(p.minute)}"
    }
}

/** 轻量 Base64 解码器，用于鸿蒙桥接返回的二进制响应解码。 */
object Base64 {
    private const val ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/"

    private val decodeTable = IntArray(128) { -1 }.apply {
        val alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/"
        for (i in alphabet.indices) this[alphabet[i].code] = i
        this['-'.code] = 62
        this['_'.code] = 63
    }

    fun encode(bytes: ByteArray): String {
        val out = StringBuilder((bytes.size + 2) / 3 * 4)
        var i = 0
        while (i < bytes.size) {
            val b0 = bytes[i].toInt() and 0xFF
            val b1 = if (i + 1 < bytes.size) bytes[i + 1].toInt() and 0xFF else null
            val b2 = if (i + 2 < bytes.size) bytes[i + 2].toInt() and 0xFF else null
            val n = (b0 shl 16) or ((b1 ?: 0) shl 8) or (b2 ?: 0)
            out.append(ALPHABET[(n shr 18) and 63])
            out.append(ALPHABET[(n shr 12) and 63])
            out.append(if (b1 != null) ALPHABET[(n shr 6) and 63] else '=')
            out.append(if (b2 != null) ALPHABET[n and 63] else '=')
            i += 3
        }
        return out.toString()
    }

    fun decode(text: String): ByteArray {
        val cleaned = text.filter { !it.isWhitespace() }
        val out = ArrayList<Byte>(cleaned.length * 3 / 4 + 3)
        var buffer = 0
        var bits = 0
        for (ch in cleaned) {
            if (ch == '=') break
            val code = ch.code
            if (code >= decodeTable.size) continue
            val value = decodeTable[code]
            if (value < 0) continue
            buffer = (buffer shl 6) or value
            bits += 6
            if (bits >= 8) {
                bits -= 8
                out.add(((buffer shr bits) and 0xFF).toByte())
            }
        }
        return out.toByteArray()
    }
}
