package com.example.foodrescueteam.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.foodrescueteam.domain.model.FoodItem
import com.example.foodrescueteam.domain.model.FoodSource
import com.example.foodrescueteam.domain.model.StorageLocation
import com.example.foodrescueteam.domain.rules.DateMath
import com.example.foodrescueteam.domain.rules.ExpiryGroup
import com.example.foodrescueteam.domain.rules.IngredientCatalog
import com.example.foodrescueteam.presentation.FoodCardModel
import com.example.foodrescueteam.presentation.FoodConfirmAction
import com.example.foodrescueteam.presentation.FridgeGroupModel
import com.example.foodrescueteam.presentation.FridgeUiState
import com.example.foodrescueteam.ui.components.AppCard
import com.example.foodrescueteam.ui.components.ConfirmDialog
import com.example.foodrescueteam.ui.components.CountdownBadge
import com.example.foodrescueteam.ui.components.EmojiAvatar
import com.example.foodrescueteam.ui.components.EmptyState
import com.example.foodrescueteam.ui.components.PillTag
import com.example.foodrescueteam.ui.components.PrimaryButton
import com.example.foodrescueteam.ui.components.SecondaryButton
import com.example.foodrescueteam.ui.components.SelectablePill
import com.example.foodrescueteam.ui.components.SmallTextButton
import com.example.foodrescueteam.ui.components.TabHeader
import com.example.foodrescueteam.ui.theme.AppPalette
import com.example.foodrescueteam.util.Formatters

@Composable
fun FridgeScreen(
    state: FridgeUiState,
    onOpenSettings: () -> Unit,
    onSelectFilter: (StorageLocation?) -> Unit,
    onAddFood: () -> Unit,
    onEditFood: (String) -> Unit,
    onRequestEat: (FoodItem) -> Unit,
    onRequestDiscard: (FoodItem) -> Unit,
    onDismissConfirm: () -> Unit,
    onConfirmAction: () -> Unit,
    onImportDemo: () -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        TabHeader(
            title = "我的冰箱",
            subtitle = "按到期紧急程度排好队，先救最急的",
            onSettings = onOpenSettings,
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item(key = "overview") {
                OverviewCard(
                    todayRescueCount = state.todayRescueCount,
                    expiredCount = state.expiredCount,
                    inStockTotal = state.inStockTotal,
                )
            }
            item(key = "filters") {
                FilterRow(
                    selected = state.filter,
                    onSelect = onSelectFilter,
                )
            }
            if (state.isEmptyInventory) {
                item(key = "empty-inventory") {
                    EmptyState(
                        emoji = "🧊",
                        title = "冰箱里还没有食材",
                        description = "记录食材和到期日，系统会按紧急程度提醒你，并帮把临期食材变成菜谱方案。",
                    ) {
                        PrimaryButton(text = "添加食材", onClick = onAddFood, emoji = "＋")
                        Spacer(Modifier.height(10.dp))
                        SecondaryButton(text = "导入演示食材", onClick = onImportDemo, emoji = "✨")
                    }
                }
            } else if (state.isFilterEmpty) {
                item(key = "empty-filter") {
                    EmptyState(
                        emoji = "🔍",
                        title = "${state.filter?.label ?: "这个位置"}还没有食材",
                        description = "换个存放位置筛选，或添加新的食材。",
                    ) {
                        SecondaryButton(text = "查看全部食材", onClick = { onSelectFilter(null) })
                    }
                }
            } else {
                state.groups.forEach { group ->
                    item(key = "group-${group.group.name}") {
                        GroupHeader(group)
                    }
                    items(group.items, key = { it.food.id }) { model ->
                        FoodCardItem(
                            model = model,
                            onEdit = { onEditFood(model.food.id) },
                            onEat = { onRequestEat(model.food) },
                            onDiscard = { onRequestDiscard(model.food) },
                        )
                    }
                }
                item(key = "add-more") {
                    Spacer(Modifier.height(4.dp))
                    SecondaryButton(text = "继续添加食材", onClick = onAddFood, emoji = "＋")
                }
            }
        }
    }

    state.confirm?.let { action ->
        val discard = action is FoodConfirmAction.Discard
        ConfirmDialog(
            title = if (discard) "确认丢弃「${action.food.name}」？" else "确认吃掉了「${action.food.name}」？",
            message = if (discard) {
                "将把该食材标记为已丢弃并移出在库列表，同时生成一条丢弃记录。此操作不可撤销。"
            } else {
                "将把该食材标记为已吃掉并移出在库列表，同时生成一条救援记录，战绩会同步 +1。"
            },
            confirmText = if (discard) "确认丢弃" else "确认吃掉",
            danger = discard,
            busy = state.processing,
            onConfirm = onConfirmAction,
            onDismiss = onDismissConfirm,
        )
    }
}

@Composable
private fun OverviewCard(todayRescueCount: Int, expiredCount: Int, inStockTotal: Int) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF2C7A50), Color(0xFF4FA06B)),
                ),
            )
            .padding(20.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("今日待救援", color = Color.White.copy(alpha = 0.82f), fontSize = 13.sp)
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        todayRescueCount.toString(),
                        color = Color.White,
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "种今天到期",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 12.sp,
                        modifier = Modifier.padding(bottom = 8.dp),
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    if (todayRescueCount > 0) "别等它们过期，去救援页选一道菜吧" else "今天没有到期的食材，继续保持",
                    color = Color.White.copy(alpha = 0.78f),
                    fontSize = 11.sp,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White.copy(alpha = 0.16f),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.End,
                    ) {
                        Text("已过期", color = Color.White.copy(alpha = 0.85f), fontSize = 11.sp)
                        Text(
                            "$expiredCount",
                            color = if (expiredCount > 0) Color(0xFFFFE0D6) else Color.White,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text("在库共 $inStockTotal 种", color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun FilterRow(selected: StorageLocation?, onSelect: (StorageLocation?) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        SelectablePill(text = "全部", selected = selected == null, onClick = { onSelect(null) })
        StorageLocation.entries.forEach { location ->
            SelectablePill(
                text = "${location.emoji} ${location.label}",
                selected = selected == location,
                onClick = { onSelect(location) },
            )
        }
    }
}

@Composable
private fun GroupHeader(group: FridgeGroupModel) {
    val accent = groupAccent(group.group)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 2.dp, start = 2.dp, end = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .width(8.dp)
                .height(8.dp)
                .clip(RoundedCornerShape(50))
                .background(accent),
        )
        Spacer(Modifier.width(8.dp))
        Text(group.group.label, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = accent)
        Spacer(Modifier.width(6.dp))
        Text("${group.items.size}", fontSize = 12.sp, color = AppPalette.InkSoft)
        Spacer(Modifier.weight(1f))
        Text(group.group.subtitle, fontSize = 11.sp, color = AppPalette.InkFaint)
    }
}

private fun groupAccent(group: ExpiryGroup): Color = when (group) {
    ExpiryGroup.EXPIRED -> AppPalette.Red
    ExpiryGroup.TODAY -> AppPalette.Amber
    ExpiryGroup.WITHIN_3_DAYS -> AppPalette.AmberDark
    ExpiryGroup.WITHIN_WEEK -> AppPalette.Primary
    ExpiryGroup.SAFE -> AppPalette.InkSoft
}

@Composable
private fun FoodCardItem(
    model: FoodCardModel,
    onEdit: () -> Unit,
    onEat: () -> Unit,
    onDiscard: () -> Unit,
) {
    val food = model.food
    AppCard(padding = 14.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            EmojiAvatar(emoji = IngredientCatalog.emojiForName(food.name))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = food.name,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = AppPalette.Ink,
                        maxLines = 1,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(8.dp))
                    CountdownBadge(daysLeft = model.daysLeft, text = model.countdown)
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${Formatters.quantity(food.quantity)} ${food.unit} · ${food.location.emoji} ${food.location.label} · 到期 ${DateMath.formatDate(food.expiryEpochDay)}",
                    fontSize = 12.sp,
                    color = AppPalette.InkSoft,
                )
                if (model.daysLeft < 0L) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "已过期，请尽快处理，不建议食用",
                        fontSize = 12.sp,
                        color = AppPalette.Red,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (food.source == FoodSource.BARCODE) {
                PillTag(text = "条码录入", background = AppPalette.BlueSoft, foreground = AppPalette.Blue)
            } else if (!IngredientCatalog.isMapped(food.name)) {
                PillTag(text = "暂不支持菜谱匹配", background = AppPalette.SoftSurface, foreground = AppPalette.InkSoft)
            }
            Spacer(Modifier.weight(1f))
            SmallTextButton(text = "编辑", onClick = onEdit, color = AppPalette.InkSoft)
            if (model.canEat) {
                SmallTextButton(text = "吃掉了", onClick = onEat, color = AppPalette.Primary)
            }
            SmallTextButton(text = "丢弃", onClick = onDiscard, color = AppPalette.Red)
        }
    }
}
