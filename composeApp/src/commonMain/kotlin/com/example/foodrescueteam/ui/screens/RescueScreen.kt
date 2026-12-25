package com.example.foodrescueteam.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.foodrescueteam.domain.model.QueryStatus
import com.example.foodrescueteam.domain.model.RecipeSummary
import com.example.foodrescueteam.domain.rules.IngredientCatalog
import com.example.foodrescueteam.domain.rules.Validation
import com.example.foodrescueteam.presentation.PlanStatus
import com.example.foodrescueteam.presentation.RescueCandidateModel
import com.example.foodrescueteam.presentation.RescueUiState
import com.example.foodrescueteam.ui.components.AppCard
import com.example.foodrescueteam.ui.components.EmojiAvatar
import com.example.foodrescueteam.ui.components.EmptyState
import com.example.foodrescueteam.ui.components.ErrorBlock
import com.example.foodrescueteam.ui.components.PillTag
import com.example.foodrescueteam.ui.components.PrimaryButton
import com.example.foodrescueteam.ui.components.RemoteImage
import com.example.foodrescueteam.ui.components.SecondaryButton
import com.example.foodrescueteam.ui.components.SectionTitle
import com.example.foodrescueteam.ui.components.TabHeader
import com.example.foodrescueteam.ui.components.countdownColors
import com.example.foodrescueteam.ui.theme.AppPalette
import com.example.foodrescueteam.util.ImageLoader

@Composable
fun RescueScreen(
    state: RescueUiState,
    imageLoader: ImageLoader,
    formatTime: (Long) -> String,
    onOpenSettings: () -> Unit,
    onToggleSelect: (String) -> Unit,
    onGenerate: () -> Unit,
    onRetry: () -> Unit,
    onOpenRecipe: (RecipeSummary) -> Unit,
    onGoFridge: () -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        TabHeader(
            title = "救援行动",
            subtitle = "把临期食材变成今晚的菜谱方案",
            onSettings = onOpenSettings,
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item(key = "selection-card") {
                SelectionCard(
                    state = state,
                    onToggleSelect = onToggleSelect,
                    onGenerate = onGenerate,
                    onGoFridge = onGoFridge,
                )
            }

            when (state.planStatus) {
                PlanStatus.IDLE -> {
                    val cache = state.cachedPlan
                    if (cache != null && cache.recipes.isNotEmpty()) {
                        item(key = "cache-banner") {
                            NoticeBanner(
                                title = "上次生成的菜谱方案",
                                message = "缓存于 ${formatTime(cache.cachedAt)}，离线时仍可查看；重新生成方案会更新缓存。",
                                background = AppPalette.BlueSoft,
                                foreground = AppPalette.Blue,
                            )
                        }
                        items(cache.recipes, key = { "cache-${it.id}" }) { recipe ->
                            RecipeCard(recipe = recipe, imageLoader = imageLoader, onClick = { onOpenRecipe(recipe) })
                        }
                    } else {
                        item(key = "guide") { GuideCard() }
                    }
                }

                PlanStatus.LOADING -> {
                    item(key = "loading") { LoadingPlanCard(state) }
                }

                PlanStatus.SUCCESS -> {
                    item(key = "result-banner") {
                        NoticeBanner(
                            title = "已生成 ${state.recipes.size} 道菜谱方案",
                            message = "命中临期食材越多越靠前；命中数量相同时，越紧急的食材权重越高。",
                            background = AppPalette.PrimarySoft,
                            foreground = AppPalette.PrimaryDeep,
                        )
                    }
                    if (state.recipes.isEmpty()) {
                        item(key = "empty-result") {
                            EmptyState(
                                emoji = "🍽",
                                title = "没有找到匹配的菜谱",
                                description = "这些食材暂时没有可匹配的菜谱方案，可以换几种食材再试试。",
                            )
                        }
                    } else {
                        items(state.recipes, key = { "recipe-${it.id}" }) { recipe ->
                            RecipeCard(recipe = recipe, imageLoader = imageLoader, onClick = { onOpenRecipe(recipe) })
                        }
                    }
                }

                PlanStatus.PARTIAL_SUCCESS -> {
                    item(key = "partial-banner") {
                        NoticeBanner(
                            title = "已生成 ${state.recipes.size} 道菜谱方案（部分成功）",
                            message = "以下食材查询失败：${state.failedFoodNames.joinToString("、")}。已合并展示其余食材的结果。",
                            background = AppPalette.AmberSoft,
                            foreground = AppPalette.AmberDark,
                        )
                    }
                    if (state.recipes.isEmpty()) {
                        item(key = "empty-result") {
                            EmptyState(
                                emoji = "🍽",
                                title = "成功查询的食材暂无匹配菜谱",
                                description = "可以点击下方重新生成，或换几种食材再试。",
                            )
                        }
                    } else {
                        items(state.recipes, key = { "recipe-${it.id}" }) { recipe ->
                            RecipeCard(recipe = recipe, imageLoader = imageLoader, onClick = { onOpenRecipe(recipe) })
                        }
                    }
                    item(key = "retry") {
                        SecondaryButton(text = "重新生成方案", onClick = onRetry)
                    }
                }

                PlanStatus.OFFLINE_CACHE -> {
                    item(key = "offline-banner") {
                        NoticeBanner(
                            title = "网络不可用，已展示最近缓存方案",
                            message = "缓存于 ${state.cachedAt?.let(formatTime) ?: "未知时间"}。当前无法联网查询，可稍后重试生成。",
                            background = AppPalette.BlueSoft,
                            foreground = AppPalette.Blue,
                        )
                    }
                    items(state.recipes, key = { "offline-${it.id}" }) { recipe ->
                        RecipeCard(recipe = recipe, imageLoader = imageLoader, onClick = { onOpenRecipe(recipe) })
                    }
                    item(key = "retry") {
                        SecondaryButton(text = "重试生成方案", onClick = onRetry)
                    }
                }

                PlanStatus.FAILED -> {
                    item(key = "failed") {
                        ErrorBlock(
                            title = "方案生成失败",
                            message = state.errorMessage
                                ?: "无法连接菜谱服务，且本地没有可用的缓存方案。请检查网络后重试。",
                            actionLabel = "重试生成",
                            onAction = onRetry,
                            emoji = "📡",
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectionCard(
    state: RescueUiState,
    onToggleSelect: (String) -> Unit,
    onGenerate: () -> Unit,
    onGoFridge: () -> Unit,
) {
    AppCard(padding = 16.dp) {
        SectionTitle("选择临期食材") {
            PillTag(
                text = "已选 ${state.selectedCount}/${Validation.MAX_RESCUE_SELECTION}",
                background = AppPalette.PrimarySoft,
                foreground = AppPalette.PrimaryDeep,
                fontSize = 12,
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            "仅列出 ${state.thresholdDays} 天内到期且在库的食材；最多选择 ${Validation.MAX_RESCUE_SELECTION} 种。",
            fontSize = 12.sp,
            color = AppPalette.InkSoft,
            lineHeight = 18.sp,
        )
        Spacer(Modifier.height(10.dp))

        if (state.candidates.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                EmojiAvatar(emoji = "🍃", size = 60.dp)
                Spacer(Modifier.height(10.dp))
                Text(
                    if (state.allInStockCount == 0) "冰箱里还没有食材" else "暂无可匹配的临期食材",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AppPalette.Ink,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    if (state.allInStockCount == 0) {
                        "先去冰箱添加食材和到期日，临期后就能在这里生成救援方案。"
                    } else {
                        "当前没有在 ${state.thresholdDays} 天内到期、且支持菜谱匹配的在库食材。未映射食材仍可在冰箱页正常管理到期。"
                    },
                    fontSize = 12.sp,
                    color = AppPalette.InkSoft,
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp,
                )
                Spacer(Modifier.height(12.dp))
                SecondaryButton(
                    text = if (state.allInStockCount == 0) "去冰箱添加食材" else "去冰箱看看",
                    onClick = onGoFridge,
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                state.candidates.forEach { model ->
                    CandidateRow(
                        model = model,
                        showStatus = model.selected && state.planStatus != PlanStatus.IDLE,
                        onClick = { onToggleSelect(model.candidate.food.id) },
                    )
                }
            }
        }

        if (state.unmappedNames.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            HintBox(
                text = "${state.unmappedNames.size} 种临期食材（${state.unmappedNames.joinToString("、")}）暂无中英文映射，不能参与菜谱匹配；仍可在冰箱页管理到期。",
                background = AppPalette.SoftSurface,
                foreground = AppPalette.InkSoft,
            )
        }
        if (state.expiredCount > 0) {
            Spacer(Modifier.height(8.dp))
            HintBox(
                text = "${state.expiredCount} 种已过期食材不参与救援，请先在冰箱页处理。",
                background = AppPalette.RedSoft,
                foreground = AppPalette.RedDark,
            )
        }

        Spacer(Modifier.height(14.dp))
        PrimaryButton(
            text = if (state.planStatus == PlanStatus.LOADING) "正在并行查询菜谱…" else "生成救援方案",
            onClick = onGenerate,
            loading = state.planStatus == PlanStatus.LOADING,
            enabled = state.planStatus != PlanStatus.LOADING,
            emoji = "🍳",
        )
        if (state.selectedCount > 0 && state.planStatus != PlanStatus.LOADING) {
            Spacer(Modifier.height(6.dp))
            Text(
                "将并行查询 ${state.selectedCount} 种食材的菜谱，并按命中数与紧急程度排序。",
                fontSize = 11.sp,
                color = AppPalette.InkFaint,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun CandidateRow(
    model: RescueCandidateModel,
    showStatus: Boolean,
    onClick: () -> Unit,
) {
    val food = model.candidate.food
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (model.selected) AppPalette.PrimaryMist else AppPalette.SoftSurface,
        border = BorderStroke(1.dp, if (model.selected) AppPalette.Primary.copy(alpha = 0.5f) else Color.Transparent),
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
                    .background(if (model.selected) AppPalette.Primary else Color.White)
                    .then(
                        if (model.selected) {
                            Modifier
                        } else {
                            Modifier.border(1.5.dp, AppPalette.InkFaint.copy(alpha = 0.6f), CircleShape)
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (model.selected) {
                    Text("✓", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(food.name, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = AppPalette.Ink)
                    Spacer(Modifier.width(6.dp))
                    val (bg, fg) = countdownColors(model.candidate.daysLeft)
                    PillTag(
                        text = if (model.candidate.daysLeft == 0L) "今天到期" else "还剩 ${model.candidate.daysLeft} 天",
                        background = bg,
                        foreground = fg,
                    )
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    "匹配菜谱食材：${model.candidate.ingredientLabel}",
                    fontSize = 11.sp,
                    color = AppPalette.InkSoft,
                )
            }
            if (showStatus) {
                Spacer(Modifier.width(8.dp))
                QueryStatusChip(model.status)
            }
        }
    }
}

@Composable
private fun QueryStatusChip(status: QueryStatus) {
    when (status) {
        QueryStatus.WAITING -> PillTag("等待中", AppPalette.SoftSurface, AppPalette.InkFaint)
        QueryStatus.LOADING -> {
            Surface(shape = RoundedCornerShape(50), color = AppPalette.BlueSoft) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(10.dp),
                        color = AppPalette.Blue,
                        strokeWidth = 1.5.dp,
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("查询中", fontSize = 11.sp, color = AppPalette.Blue, fontWeight = FontWeight.Medium)
                }
            }
        }
        QueryStatus.SUCCESS -> PillTag("✓ 完成", AppPalette.PrimarySoft, AppPalette.PrimaryDeep)
        QueryStatus.FAILED -> PillTag("✗ 失败", AppPalette.RedSoft, AppPalette.RedDark)
    }
}

@Composable
private fun LoadingPlanCard(state: RescueUiState) {
    val selectedModels = state.candidates.filter { it.selected }
    val completed = selectedModels.count { it.status == QueryStatus.SUCCESS || it.status == QueryStatus.FAILED }
    val total = selectedModels.size.coerceAtLeast(1)
    val progress = (completed.toFloat() / total.toFloat()).coerceIn(0f, 1f)
    AppCard(padding = 16.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = AppPalette.Primary, strokeWidth = 2.dp)
            Spacer(Modifier.width(10.dp))
            Text("正在并行查询菜谱…", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = AppPalette.Ink)
        }
        Spacer(Modifier.height(10.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50)),
            color = AppPalette.Primary,
            trackColor = AppPalette.PrimarySoft,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "已完成 $completed / ${selectedModels.size} 种食材 · 单请求超时 10 秒，失败不影响其他食材",
            fontSize = 11.sp,
            color = AppPalette.InkSoft,
        )
        Spacer(Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            selectedModels.forEach { model ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        model.candidate.food.name,
                        fontSize = 13.sp,
                        color = AppPalette.Ink,
                        modifier = Modifier.weight(1f),
                    )
                    QueryStatusChip(model.status)
                }
            }
        }
    }
}

@Composable
private fun GuideCard() {
    AppCard(padding = 16.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            EmojiAvatar(emoji = "🍳", size = 40.dp)
            Spacer(Modifier.width(10.dp))
            Column {
                Text("怎么生成救援方案？", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = AppPalette.Ink)
                Text("三步把临期食材变成今晚的菜", fontSize = 12.sp, color = AppPalette.InkSoft)
            }
        }
        Spacer(Modifier.height(12.dp))
        GuideStep(index = "1", text = "勾选 1 至 5 种临期食材（仅支持已建立中英文映射的食材）")
        GuideStep(index = "2", text = "点击生成，系统为每种食材并行查询 TheMealDB 菜谱")
        GuideStep(index = "3", text = "合并去重后按命中数、紧急程度排序，点卡片查看做法并完成救援")
    }
}

@Composable
private fun GuideStep(index: String, text: String) {
    Row(
        modifier = Modifier.padding(vertical = 5.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(AppPalette.PrimarySoft),
            contentAlignment = Alignment.Center,
        ) {
            Text(index, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AppPalette.PrimaryDeep)
        }
        Spacer(Modifier.width(8.dp))
        Text(text, fontSize = 12.sp, color = AppPalette.InkSoft, lineHeight = 18.sp, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun NoticeBanner(
    title: String,
    message: String,
    background: Color,
    foreground: Color,
) {
    Surface(shape = RoundedCornerShape(16.dp), color = background, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = foreground)
            Spacer(Modifier.height(3.dp))
            Text(message, fontSize = 12.sp, color = foreground.copy(alpha = 0.9f), lineHeight = 17.sp)
        }
    }
}

@Composable
private fun HintBox(text: String, background: Color, foreground: Color) {
    Surface(shape = RoundedCornerShape(12.dp), color = background, modifier = Modifier.fillMaxWidth()) {
        Text(
            text,
            fontSize = 11.sp,
            color = foreground,
            lineHeight = 16.sp,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RecipeCard(
    recipe: RecipeSummary,
    imageLoader: ImageLoader,
    onClick: () -> Unit,
) {
    AppCard(onClick = onClick, padding = 12.dp) {
        Row {
            RemoteImage(
                url = recipe.imageUrl,
                imageLoader = imageLoader,
                modifier = Modifier.size(width = 104.dp, height = 88.dp),
                placeholderEmoji = "🍲",
                shape = RoundedCornerShape(14.dp),
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    recipe.name,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AppPalette.Ink,
                    lineHeight = 20.sp,
                    maxLines = 2,
                )
                Spacer(Modifier.height(5.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (recipe.category.isNotBlank()) {
                        PillTag(recipe.category, AppPalette.BlueSoft, AppPalette.Blue)
                        Spacer(Modifier.width(6.dp))
                    }
                    PillTag(
                        "命中 ${recipe.matchedFoodIds.size} 种",
                        AppPalette.PrimarySoft,
                        AppPalette.PrimaryDeep,
                    )
                }
                Spacer(Modifier.height(5.dp))
                Text("紧急度 ${recipe.urgencyScore}", fontSize = 11.sp, color = AppPalette.InkFaint)
            }
        }
        if (recipe.matchedFoodNames.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                recipe.matchedFoodNames.forEach { name ->
                    PillTag("✓ 命中：$name", Color(0xFFFCEBD3), AppPalette.AmberDark)
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            Text("查看做法 ›", fontSize = 12.sp, color = AppPalette.Primary, fontWeight = FontWeight.Medium)
        }
    }
}
