package com.example.foodrescueteam.util

object UrlEncode {
    private const val HEX = "0123456789ABCDEF"

    /** RFC 3986 百分号编码，空格编码为 %20。 */
    fun encodeComponent(text: String): String {
        val out = StringBuilder()
        for (byte in text.encodeToByteArray()) {
            val value = byte.toInt() and 0xFF
            val ch = value.toChar()
            if (ch.isLetterOrDigit() && ch.code < 128 || ch == '-' || ch == '_' || ch == '.' || ch == '~') {
                out.append(ch)
            } else {
                out.append('%')
                out.append(HEX[value shr 4])
                out.append(HEX[value and 0x0F])
            }
        }
        return out.toString()
    }
}
