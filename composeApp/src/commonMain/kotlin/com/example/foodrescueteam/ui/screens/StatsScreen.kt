package com.example.foodrescueteam.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.foodrescueteam.domain.model.RecordAction
import com.example.foodrescueteam.presentation.DailyBarModel
import com.example.foodrescueteam.presentation.HistoryRecordModel
import com.example.foodrescueteam.presentation.StatsUiState
import com.example.foodrescueteam.ui.components.AppCard
import com.example.foodrescueteam.ui.components.EmojiAvatar
import com.example.foodrescueteam.ui.components.EmptyState
import com.example.foodrescueteam.ui.components.PillTag
import com.example.foodrescueteam.ui.components.PrimaryButton
import com.example.foodrescueteam.ui.components.SectionTitle
import com.example.foodrescueteam.ui.components.TabHeader
import com.example.foodrescueteam.ui.theme.AppPalette

@Composable
fun StatsScreen(
    state: StatsUiState,
    onOpenSettings: () -> Unit,
    onGoFridge: () -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        TabHeader(
            title = "战绩",
            subtitle = "每一次救援都算数，少浪费一点是一点",
            onSettings = onOpenSettings,
        )
        if (!state.hasAnyRecord) {
            EmptyState(
                emoji = "🏆",
                title = "还没有战绩记录",
                description = "完成一次救援，或把不能吃的食材标记丢弃，这里会显示本月统计、近 7 天趋势和历史记录。",
            ) {
                PrimaryButton(text = "去冰箱看看", onClick = onGoFridge, emoji = "🧊")
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item(key = "month-card") {
                    MonthStatsCard(state)
                }
                item(key = "chart-card") {
                    TrendChartCard(state.last7Days)
                }
                item(key = "history-title") {
                    SectionTitle(
                        title = "历史记录",
                        modifier = Modifier.padding(top = 6.dp, start = 2.dp, end = 2.dp),
                    ) {
                        PillTag(
                            text = "${state.history.size} 条",
                            background = AppPalette.PrimarySoft,
                            foreground = AppPalette.PrimaryDeep,
                        )
                    }
                }
                items(state.history, key = { it.id }) { record ->
                    HistoryCard(record)
                }
            }
        }
    }
}

@Composable
private fun MonthStatsCard(state: StatsUiState) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF2C7A50), Color(0xFF63A877))))
            .padding(20.dp),
    ) {
        Column {
            Text(
                "${state.monthLabel} · 本月战绩",
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
            )
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("已救援", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            state.monthRescued.toString(),
                            color = Color.White,
                            fontSize = 42.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "件食材",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 12.sp,
                            modifier = Modifier.padding(bottom = 9.dp),
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White.copy(alpha = 0.16f),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text("本月救援率", color = Color.White.copy(alpha = 0.82f), fontSize = 11.sp)
                        Spacer(Modifier.height(2.dp))
                        val rate = state.rescueRatePercent
                        Text(
                            if (rate != null) "$rate%" else "暂无记录",
                            color = Color.White,
                            fontSize = if (rate != null) 26.sp else 16.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = RoundedCornerShape(50), color = Color.White.copy(alpha = 0.16f)) {
                    Text(
                        "已丢弃 ${state.monthDiscarded} 件",
                        color = Color.White,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    if (state.rescueRatePercent == null) "本月暂无处理记录，暂不计算救援率" else "救援率 = 已救援 ÷（已救援 + 已丢弃）",
                    color = Color.White.copy(alpha = 0.78f),
                    fontSize = 11.sp,
                )
            }
        }
    }
}

@Composable
private fun TrendChartCard(days: List<DailyBarModel>) {
    val total = days.sumOf { it.count }
    AppCard(padding = 16.dp) {
        SectionTitle("近 7 天救援趋势") {
            PillTag(
                text = "共 $total 件",
                background = AppPalette.PrimarySoft,
                foreground = AppPalette.PrimaryDeep,
            )
        }
        Spacer(Modifier.height(4.dp))
        Text("每日已救援件数（含今天）", fontSize = 12.sp, color = AppPalette.InkSoft)
        Spacer(Modifier.height(14.dp))
        BarChart(days)
    }
}

@Composable
private fun BarChart(days: List<DailyBarModel>) {
    val maxValue = (days.maxOfOrNull { it.count } ?: 0).coerceAtLeast(1)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        days.forEachIndexed { index, day ->
            val isToday = index == days.lastIndex
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom,
            ) {
                Text(
                    text = if (day.count > 0) day.count.toString() else "",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isToday) AppPalette.PrimaryDeep else AppPalette.InkSoft,
                )
                Spacer(Modifier.height(4.dp))
                val barHeight = if (day.count == 0) 4.dp else (82 * day.count / maxValue).coerceAtLeast(10).dp
                Box(
                    modifier = Modifier
                        .width(20.dp)
                        .height(barHeight)
                        .clip(RoundedCornerShape(topStart = 7.dp, topEnd = 7.dp, bottomStart = 3.dp, bottomEnd = 3.dp))
                        .background(
                            when {
                                day.count == 0 -> AppPalette.Line
                                isToday -> AppPalette.PrimaryDeep
                                else -> AppPalette.Primary.copy(alpha = 0.72f)
                            },
                        ),
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (isToday) "今天" else day.label,
                    fontSize = 10.sp,
                    color = if (isToday) AppPalette.PrimaryDeep else AppPalette.InkFaint,
                    fontWeight = if (isToday) FontWeight.SemiBold else FontWeight.Normal,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun HistoryCard(record: HistoryRecordModel) {
    val rescued = record.action == RecordAction.RESCUED
    AppCard(padding = 12.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            EmojiAvatar(
                emoji = if (rescued) "🥳" else "🗑️",
                size = 42.dp,
                background = if (rescued) AppPalette.PrimarySoft else AppPalette.RedSoft,
            )
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(record.foodName, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = AppPalette.Ink)
                Spacer(Modifier.height(2.dp))
                Text(record.subtitle, fontSize = 12.sp, color = AppPalette.InkSoft, lineHeight = 17.sp)
            }
            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                PillTag(
                    text = record.action.label,
                    background = if (rescued) AppPalette.PrimarySoft else AppPalette.RedSoft,
                    foreground = if (rescued) AppPalette.PrimaryDeep else AppPalette.RedDark,
                )
                Spacer(Modifier.height(4.dp))
                Text(record.timeText, fontSize = 11.sp, color = AppPalette.InkFaint)
            }
        }
    }
}
