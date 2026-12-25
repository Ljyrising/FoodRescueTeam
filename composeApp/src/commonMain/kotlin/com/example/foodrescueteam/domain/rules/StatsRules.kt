package com.example.foodrescueteam.domain.rules

import com.example.foodrescueteam.domain.model.RecordAction
import com.example.foodrescueteam.domain.model.RescueRecord

data class DailyRescueCount(
    val epochDay: Long,
    val count: Int,
)

data class MonthlyStats(
    val year: Int,
    val month: Int,
    val rescuedCount: Int,
    val discardedCount: Int,
    /** 百分比整数（0..100）；本月救援与丢弃均为 0 时为 null，界面显示“暂无记录”。 */
    val rescueRatePercent: Int?,
)

data class StatsSummary(
    val monthly: MonthlyStats,
    val last7Days: List<DailyRescueCount>,
    val history: List<RescueRecord>,
    val hasAnyRecord: Boolean,
)

/**
 * 战绩统计全部由救援记录派生，不保存独立计数。
 */
object StatsRules {

    /** 把处理时间（epochMillis）换算为本地日期对应的 epochDay。 */
    fun localEpochDayOf(epochMillis: Long, localParts: (Long) -> LocalDayParts): Long {
        val p = localParts(epochMillis)
        return DateMath.daysFromCivil(p.year, p.month, p.day)
    }

    fun summarize(
        records: List<RescueRecord>,
        todayEpochDay: Long,
        toLocalEpochDay: (Long) -> Long,
    ): StatsSummary {
        val today = DateMath.civilFromDays(todayEpochDay)
        val withDays = records.map { it to toLocalEpochDay(it.processedAt) }

        val monthRecords = withDays.filter { (_, day) ->
            val c = DateMath.civilFromDays(day)
            c.year == today.year && c.month == today.month
        }
        val rescued = monthRecords.count { (r, _) -> r.action == RecordAction.RESCUED }
        val discarded = monthRecords.count { (r, _) -> r.action == RecordAction.DISCARDED }
        val denominator = rescued + discarded
        val rate = if (denominator == 0) null else ((rescued * 100.0) / denominator + 0.5).toInt().coerceIn(0, 100)

        val rescuedDays = withDays.asSequence()
            .filter { (r, _) -> r.action == RecordAction.RESCUED }
            .map { (_, day) -> day }
            .toList()
        val last7 = (6 downTo 0).map { offset ->
            val day = todayEpochDay - offset
            DailyRescueCount(day, rescuedDays.count { it == day })
        }

        return StatsSummary(
            monthly = MonthlyStats(today.year, today.month, rescued, discarded, rate),
            last7Days = last7,
            history = records.sortedWith(
                compareByDescending<RescueRecord> { it.processedAt }.thenByDescending { it.id },
            ),
            hasAnyRecord = records.isNotEmpty(),
        )
    }
}

data class LocalDayParts(val year: Int, val month: Int, val day: Int, val hour: Int, val minute: Int)
