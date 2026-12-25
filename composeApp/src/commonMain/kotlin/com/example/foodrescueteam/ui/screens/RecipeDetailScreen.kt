package com.example.foodrescueteam.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.foodrescueteam.presentation.ConsumableFood
import com.example.foodrescueteam.domain.rules.RecipeSteps
import com.example.foodrescueteam.domain.rules.isUsableFor
import com.example.foodrescueteam.presentation.DetailUiState
import com.example.foodrescueteam.ui.components.AppCard
import com.example.foodrescueteam.ui.components.ConfirmDialog
import com.example.foodrescueteam.ui.components.DividerLine
import com.example.foodrescueteam.ui.components.ErrorBlock
import com.example.foodrescueteam.ui.components.LoadingBlock
import com.example.foodrescueteam.ui.components.PillTag
import com.example.foodrescueteam.ui.components.PrimaryButton
import com.example.foodrescueteam.ui.components.RemoteImage
import com.example.foodrescueteam.ui.components.ScreenTopBar
import com.example.foodrescueteam.ui.components.SectionTitle
import com.example.foodrescueteam.ui.theme.AppPalette
import com.example.foodrescueteam.util.ImageLoader

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RecipeDetailScreen(
    state: DetailUiState,
    imageLoader: ImageLoader,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onOpenCompleteDialog: () -> Unit,
    onDismissCompleteDialog: () -> Unit,
    onToggleConsumable: (String) -> Unit,
    onConfirmComplete: () -> Unit,
    onToggleTranslation: () -> Unit,
) {
    val currentDetail = state.detail
    val translation = state.translation?.takeIf {
        state.showTranslation && currentDetail != null && it.isUsableFor(currentDetail)
    }
    Column(Modifier.fillMaxSize()) {
        ScreenTopBar(
            title = "菜谱详情",
            subtitle = state.category.takeIf { it.isNotBlank() } ?: "来自 TheMealDB",
            onBack = onBack,
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
        ) {
            RemoteImage(
                url = state.imageUrl,
                imageLoader = imageLoader,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp),
                placeholderEmoji = "🍲",
                shape = RoundedCornerShape(24.dp),
            )
            Spacer(Modifier.height(14.dp))
            val translatedTitle = translation?.title?.takeIf { it.isNotBlank() }
            Text(
                translatedTitle ?: state.name,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = AppPalette.Ink,
                lineHeight = 28.sp,
            )
            if (translatedTitle != null && translatedTitle != state.name) {
                Spacer(Modifier.height(2.dp))
                Text(
                    "原文：${state.name}",
                    fontSize = 12.sp,
                    color = AppPalette.InkSoft,
                )
            }
            Spacer(Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (state.category.isNotBlank()) {
                    PillTag(state.category, AppPalette.BlueSoft, AppPalette.Blue, fontSize = 12)
                }
                val area = state.detail?.area.orEmpty()
                if (area.isNotBlank()) {
                    PillTag("🌍 $area", AppPalette.SoftSurface, AppPalette.InkSoft, fontSize = 12)
                }
                PillTag("📖 TheMealDB", AppPalette.AmberSoft, AppPalette.AmberDark, fontSize = 12)
            }

            if (state.matchedFoodNames.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = AppPalette.PrimarySoft,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                        Text(
                            "本次关联的临期食材",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = AppPalette.PrimaryDeep,
                        )
                        Spacer(Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            state.matchedFoodNames.forEach { name ->
                                PillTag("✓ $name", Color.White, AppPalette.PrimaryDeep, fontSize = 12)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            when {
                state.loading -> LoadingBlock("正在加载食材清单与做法…")
                state.error != null -> {
                    ErrorBlock(
                        title = "菜谱详情加载失败",
                        message = state.error,
                        actionLabel = "重试加载",
                        onAction = onRetry,
                        emoji = "📄",
                    )
                }
                state.detail != null -> {
                    val detail = state.detail
                    AppCard(padding = 16.dp) {
                        SectionTitle("所需食材") {
                            PillTag(
                                text = "${detail.ingredients.size} 项",
                                background = AppPalette.SoftSurface,
                                foreground = AppPalette.InkSoft,
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        if (detail.ingredients.isEmpty()) {
                            Text("暂无食材清单", fontSize = 13.sp, color = AppPalette.InkSoft)
                        } else {
                            detail.ingredients.forEachIndexed { index, ingredient ->
                                val translatedName = translation?.ingredientNames
                                    ?.getOrNull(index)?.takeIf { it.isNotBlank() }
                                val translatedMeasure = translation?.ingredientMeasures
                                    ?.getOrNull(index)?.takeIf { it.isNotBlank() }
                                if (index > 0) DividerLine(Modifier.padding(vertical = 6.dp))
                                Row(
                                    modifier = if (ingredient.matched) {
                                        Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(AppPalette.PrimaryMist)
                                            .padding(horizontal = 8.dp, vertical = 8.dp)
                                    } else {
                                        Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp)
                                    },
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            translatedName ?: ingredient.name,
                                            fontSize = 14.sp,
                                            fontWeight = if (ingredient.matched) FontWeight.SemiBold else FontWeight.Normal,
                                            color = if (ingredient.matched) AppPalette.PrimaryDeep else AppPalette.Ink,
                                        )
                                        val secondary = if (translatedName != null) {
                                            listOf(ingredient.name, translatedMeasure ?: ingredient.measure)
                                                .filter { it.isNotBlank() }
                                                .joinToString(" · ")
                                        } else {
                                            ingredient.measure
                                        }
                                        if (secondary.isNotBlank()) {
                                            Text(secondary, fontSize = 12.sp, color = AppPalette.InkSoft)
                                        }
                                    }
                                    if (ingredient.matched) {
                                        Spacer(Modifier.width(8.dp))
                                        PillTag("✓ 命中临期", Color(0xFFFCEBD3), AppPalette.AmberDark)
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    AppCard(padding = 16.dp) {
                        SectionTitle("做法步骤") {
                            val label = when {
                                state.translating -> "翻译中…"
                                translation != null -> "查看原文"
                                state.translationError != null -> "重试翻译"
                                else -> "🌐 译成中文"
                            }
                            Surface(
                                onClick = onToggleTranslation,
                                enabled = !state.translating,
                                shape = RoundedCornerShape(999.dp),
                                color = if (state.translating) AppPalette.SoftSurface else AppPalette.BlueSoft,
                                modifier = Modifier.padding(start = 8.dp),
                            ) {
                                Text(
                                    label,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (state.translating) AppPalette.InkFaint else AppPalette.Blue,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                )
                            }
                        }
                        if (state.translationError != null && !state.translating) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                state.translationError,
                                fontSize = 12.sp,
                                color = AppPalette.Red,
                                lineHeight = 17.sp,
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        val originalSteps = RecipeSteps.parse(detail.instructions)
                        val steps = when {
                            translation == null -> originalSteps
                            translation.steps.size != originalSteps.size -> originalSteps
                            else -> originalSteps.mapIndexed { index, original ->
                                translation.steps[index].ifBlank { original }
                            }
                        }
                        if (steps.isEmpty()) {
                            Text("暂无做法说明", fontSize = 13.sp, color = AppPalette.InkSoft)
                        } else {
                            steps.forEachIndexed { index, step ->
                                Row(
                                    modifier = Modifier.padding(vertical = 6.dp),
                                    verticalAlignment = Alignment.Top,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(AppPalette.PrimarySoft),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            "${index + 1}",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = AppPalette.PrimaryDeep,
                                        )
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        step,
                                        fontSize = 14.sp,
                                        color = AppPalette.Ink,
                                        lineHeight = 21.sp,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            if (translation != null) {
                                "中文译文由 MyMemory 机器翻译生成，仅供参考；食材用量可依个人口味调整。"
                            } else {
                                "菜谱数据来自 TheMealDB，原文为英文；可点击右上角「译成中文」查看中文译文，食材用量可依个人口味调整。"
                            },
                            fontSize = 11.sp,
                            color = AppPalette.InkFaint,
                        )
                    }

                    Spacer(Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = AppPalette.SoftSurface,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            "烹饪完成后点击下方「完成救援」，勾选本次实际用掉的临期食材并确认，系统会同步更新库存与战绩。",
                            fontSize = 12.sp,
                            color = AppPalette.InkSoft,
                            lineHeight = 18.sp,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }
        }

        Surface(color = AppPalette.Card, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                PrimaryButton(
                    text = "完成救援",
                    onClick = onOpenCompleteDialog,
                    enabled = state.detail != null && !state.loading && state.error == null && !state.completing,
                    emoji = "✅",
                )
                val hint = when {
                    state.loading -> "菜谱详情加载完成后即可完成救援"
                    state.error != null -> "详情加载失败时无法完成救援，请先重试加载"
                    state.detail != null -> "将标记用掉的食材为已救援，并生成关联菜谱的救援记录"
                    else -> null
                }
                if (hint != null) {
                    Spacer(Modifier.height(4.dp))
                    Text(hint, fontSize = 11.sp, color = AppPalette.InkFaint)
                }
            }
        }
    }

    if (state.showCompleteDialog) {
        CompleteRescueDialog(
            state = state,
            onToggle = onToggleConsumable,
            onConfirm = onConfirmComplete,
            onDismiss = onDismissCompleteDialog,
        )
    }
}

@Composable
private fun CompleteRescueDialog(
    state: DetailUiState,
    onToggle: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    ConfirmDialog(
        title = "确认完成救援？",
        message = "请勾选本次实际用掉的临期食材，选中项将标记为已救援并生成关联菜谱的救援记录。",
        confirmText = "确认完成",
        dismissText = "再想想",
        busy = state.completing,
        errorText = state.dialogError,
        onConfirm = onConfirm,
        onDismiss = onDismiss,
    ) {
        Spacer(Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            state.consumables.forEach { item ->
                ConsumableRow(item = item, onClick = { onToggle(item.foodId) })
            }
        }
    }
}

@Composable
private fun ConsumableRow(item: ConsumableFood, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (item.checked) AppPalette.PrimaryMist else AppPalette.SoftSurface,
        border = BorderStroke(1.dp, if (item.checked) AppPalette.Primary.copy(alpha = 0.45f) else Color.Transparent),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(if (item.checked) AppPalette.Primary else Color.White)
                    .then(
                        if (item.checked) {
                            Modifier
                        } else {
                            Modifier.border(1.5.dp, AppPalette.InkFaint.copy(alpha = 0.6f), CircleShape)
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (item.checked) {
                    Text("✓", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(item.name, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = AppPalette.Ink)
                Text(item.countdown, fontSize = 11.sp, color = AppPalette.InkSoft)
            }
        }
    }
}
