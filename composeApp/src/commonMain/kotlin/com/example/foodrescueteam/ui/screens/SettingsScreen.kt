package com.example.foodrescueteam.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.foodrescueteam.domain.model.UserSettings
import com.example.foodrescueteam.presentation.SettingsConfirm
import com.example.foodrescueteam.presentation.SettingsUiState
import com.example.foodrescueteam.ui.components.AppCard
import com.example.foodrescueteam.ui.components.ConfirmDialog
import com.example.foodrescueteam.ui.components.DividerLine
import com.example.foodrescueteam.ui.components.SectionTitle
import com.example.foodrescueteam.ui.components.ScreenTopBar
import com.example.foodrescueteam.ui.components.SelectablePill
import com.example.foodrescueteam.ui.components.SmallTextButton
import com.example.foodrescueteam.ui.theme.AppPalette

@Composable
fun SettingsScreen(
    state: SettingsUiState,
    onBack: () -> Unit,
    onSelectThreshold: (Int) -> Unit,
    onRequestClearCache: () -> Unit,
    onRequestRestoreDemo: () -> Unit,
    onDismissConfirm: () -> Unit,
    onConfirmClearCache: () -> Unit,
    onConfirmRestoreDemo: () -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        ScreenTopBar(
            title = "设置",
            subtitle = "临期提醒与本地数据管理",
            onBack = onBack,
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            SectionTitle(
                title = "临期提醒",
                modifier = Modifier.padding(top = 4.dp, start = 2.dp, end = 2.dp),
            )
            AppCard(padding = 16.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("临期阈值", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = AppPalette.Ink)
                        Text(
                            "距离到期日不超过该天数的在库食材会进入救援候选（1 至 7 天，默认 3 天）。",
                            fontSize = 12.sp,
                            color = AppPalette.InkSoft,
                            lineHeight = 18.sp,
                        )
                    }
                    if (state.busy) {
                        Spacer(Modifier.width(8.dp))
                        Text("保存中…", fontSize = 11.sp, color = AppPalette.Primary)
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    for (day in UserSettings.MIN_EXPIRY_THRESHOLD_DAYS..UserSettings.MAX_EXPIRY_THRESHOLD_DAYS) {
                        SelectablePill(
                            text = day.toString(),
                            selected = state.thresholdDays == day,
                            onClick = { onSelectThreshold(day) },
                            enabled = !state.busy,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = AppPalette.PrimaryMist,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        "当前设置：${state.thresholdDays} 天内到期（剩余天数 0 至 ${state.thresholdDays}）且支持菜谱匹配的在库食材会出现在救援页候选中。修改会立即保存并刷新候选。",
                        fontSize = 12.sp,
                        color = AppPalette.PrimaryDeep,
                        lineHeight = 18.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    )
                }
            }

            SectionTitle(
                title = "数据管理",
                modifier = Modifier.padding(top = 6.dp, start = 2.dp, end = 2.dp),
            )
            AppCard(padding = 16.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("清除菜谱缓存", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = AppPalette.Ink)
                        Spacer(Modifier.height(2.dp))
                        Text(
                            "仅删除最近保存的菜谱方案缓存，不影响食材、救援记录和设置。清除后断网时无法查看缓存方案。",
                            fontSize = 12.sp,
                            color = AppPalette.InkSoft,
                            lineHeight = 17.sp,
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    SmallTextButton(
                        text = "清除",
                        onClick = onRequestClearCache,
                        color = AppPalette.Red,
                        enabled = !state.busy,
                    )
                }
                DividerLine(Modifier.padding(vertical = 12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("恢复演示数据", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = AppPalette.Ink)
                        Spacer(Modifier.height(2.dp))
                        Text(
                            "按今天日期重新生成一套演示食材（含已过期、今天到期、2 天后、10 天后样本），替换当前全部食材并清空救援历史；商品记忆与设置保留。",
                            fontSize = 12.sp,
                            color = AppPalette.InkSoft,
                            lineHeight = 17.sp,
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    SmallTextButton(
                        text = "恢复",
                        onClick = onRequestRestoreDemo,
                        color = AppPalette.Red,
                        enabled = !state.busy,
                    )
                }
                DividerLine(Modifier.padding(vertical = 12.dp))
                Text("本地数据说明", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = AppPalette.Ink)
                Spacer(Modifier.height(2.dp))
                Text(
                    "食材、个人商品记忆、救援记录和设置保存在同一个版本化本地快照中，整体读写保证一致；菜谱缓存单独保存，可独立清除。",
                    fontSize = 12.sp,
                    color = AppPalette.InkSoft,
                    lineHeight = 17.sp,
                )
            }

            SectionTitle(
                title = "数据源与隐私",
                modifier = Modifier.padding(top = 6.dp, start = 2.dp, end = 2.dp),
            )
            AppCard(padding = 16.dp) {
                SourceRow(
                    emoji = "🍳",
                    title = "TheMealDB",
                    text = "按食材英文名查询菜谱摘要与详情，菜谱原文为英文；系统维护约 30 种常见食材的中英文映射。",
                )
                DividerLine(Modifier.padding(vertical = 10.dp))
                SourceRow(
                    emoji = "🌐",
                    title = "MyMemory 翻译",
                    text = "在菜谱详情页点击「译成中文」时，菜谱名称、做法步骤与食材用量等英文原文会发送给 MyMemory 免费翻译接口生成中文；译文缓存在本地，仅供参考。",
                )
                DividerLine(Modifier.padding(vertical = 10.dp))
                SourceRow(
                    emoji = "🛒",
                    title = "Open Food Facts",
                    text = "按 8 至 14 位条码查询商品名称、品牌、规格、分类和图片；国内商品覆盖可能不完整，查无结果时转手动录入。",
                )
                DividerLine(Modifier.padding(vertical = 10.dp))
                SourceRow(
                    emoji = "🔒",
                    title = "隐私说明",
                    text = "第一版不设账号、不上传库存；联网时只发送食材英文名、条码，以及点击翻译时的菜谱英文原文等必要信息。条码只代表商品种类，不能推断生产批次和真实到期日。",
                )
            }
            Spacer(Modifier.height(16.dp))
        }
    }

    when (state.confirm) {
        SettingsConfirm.ClearCache -> ConfirmDialog(
            title = "清除菜谱缓存？",
            message = "将删除最近保存的菜谱方案缓存与中文译文缓存，食材、救援记录和设置不受影响。清除后断网时将无法查看缓存方案，译文需联网重新翻译。",
            confirmText = "确认清除",
            danger = true,
            busy = state.busy,
            onConfirm = onConfirmClearCache,
            onDismiss = onDismissConfirm,
        )
        SettingsConfirm.RestoreDemo -> ConfirmDialog(
            title = "恢复演示数据？",
            message = "将用一套按今天日期生成的新演示食材替换当前全部食材，并清空全部救援历史记录；个人商品记忆和临期阈值设置会保留。此操作不可撤销。",
            confirmText = "确认恢复",
            danger = true,
            busy = state.busy,
            onConfirm = onConfirmRestoreDemo,
            onDismiss = onDismissConfirm,
        )
        null -> Unit
    }
}

@Composable
private fun SourceRow(emoji: String, title: String, text: String) {
    Row(verticalAlignment = Alignment.Top) {
        Text(emoji, fontSize = 16.sp, modifier = Modifier.padding(top = 1.dp))
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = AppPalette.Ink)
            Spacer(Modifier.height(2.dp))
            Text(text, fontSize = 12.sp, color = AppPalette.InkSoft, lineHeight = 17.sp)
        }
    }
}
