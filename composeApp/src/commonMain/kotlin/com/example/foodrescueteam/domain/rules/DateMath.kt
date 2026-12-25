package com.example.foodrescueteam.domain.rules

/**
 * 纯 Kotlin 的公历日期换算，双端共用，不依赖平台日期 API。
 * epochDay 以 1970-01-01 为 0。
 */
data class CivilDate(val year: Int, val month: Int, val day: Int)

object DateMath {

    fun daysFromCivil(year: Int, month: Int, day: Int): Long {
        val y = if (month <= 2) year - 1 else year
        val era = floorDiv(y.toLong(), 400L)
        val yoe = y - era * 400
        val mp = if (month > 2) month - 3 else month + 9
        val doy = (153 * mp + 2) / 5 + day - 1
        val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
        return era * 146097L + doe - 719468L
    }

    fun civilFromDays(epochDay: Long): CivilDate {
        val z = epochDay + 719468L
        val era = floorDiv(z, 146097L)
        val doe = z - era * 146097L
        val yoe = (doe - doe / 1460L + doe / 36524L - doe / 146096L) / 365L
        val y = yoe + era * 400L
        val doy = doe - (365L * yoe + yoe / 4L - yoe / 100L)
        val mp = (5L * doy + 2L) / 153L
        val d = (doy - (153L * mp + 2L) / 5L + 1L).toInt()
        val m = (mp + if (mp < 10L) 3L else -9L).toInt()
        val year = (y + if (m <= 2) 1L else 0L).toInt()
        return CivilDate(year, m, d)
    }

    fun isLeapYear(year: Int): Boolean = (year % 4 == 0 && year % 100 != 0) || year % 400 == 0

    fun daysInMonth(year: Int, month: Int): Int = when (month) {
        1, 3, 5, 7, 8, 10, 12 -> 31
        4, 6, 9, 11 -> 30
        2 -> if (isLeapYear(year)) 29 else 28
        else -> 30
    }

    /** 0 = 周一, ..., 6 = 周日（1970-01-01 为周四）。 */
    fun dayOfWeek(epochDay: Long): Int = floorMod(epochDay + 3L, 7L).toInt()

    fun weekdayLabel(epochDay: Long): String =
        listOf("周一", "周二", "周三", "周四", "周五", "周六", "周日")[dayOfWeek(epochDay)]

    fun formatDate(epochDay: Long): String {
        val c = civilFromDays(epochDay)
        return "${c.year}-${pad2(c.month)}-${pad2(c.day)}"
    }

    fun formatShortDate(epochDay: Long): String {
        val c = civilFromDays(epochDay)
        return "${pad2(c.month)}-${pad2(c.day)}"
    }

    fun formatYearMonth(year: Int, month: Int): String = "${year}年${month}月"

    fun pad2(v: Int): String = if (v < 10) "0$v" else v.toString()

    fun floorDiv(a: Long, b: Long): Long {
        var q = a / b
        if ((a % b != 0L) && ((a < 0L) != (b < 0L))) q -= 1
        return q
    }

    fun floorMod(a: Long, b: Long): Long = a - floorDiv(a, b) * b
}

object DateLabels {
    /** 自然日长度（毫秒），用于把 epochMillis 换算成本地 epochDay 的兜底（UTC 口径）。 */
    const val MILLIS_PER_DAY: Long = 86_400_000L
}
