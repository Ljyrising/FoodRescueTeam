package com.example.foodrescueteam.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.foodrescueteam.domain.model.ProductSuggestion
import com.example.foodrescueteam.domain.model.StorageLocation
import com.example.foodrescueteam.domain.rules.DateMath
import com.example.foodrescueteam.domain.rules.ExpiryRules
import com.example.foodrescueteam.domain.rules.IngredientCatalog
import com.example.foodrescueteam.domain.rules.Validation
import com.example.foodrescueteam.presentation.BarcodeQueryState
import com.example.foodrescueteam.presentation.EditorField
import com.example.foodrescueteam.presentation.EditorInputMode
import com.example.foodrescueteam.presentation.EditorMode
import com.example.foodrescueteam.presentation.EditorUiState
import com.example.foodrescueteam.ui.components.AppCard
import com.example.foodrescueteam.ui.components.EmojiAvatar
import com.example.foodrescueteam.ui.components.ExpiryDatePickerDialog
import com.example.foodrescueteam.ui.components.PillTag
import com.example.foodrescueteam.ui.components.PrimaryButton
import com.example.foodrescueteam.ui.components.QuantityStepper
import com.example.foodrescueteam.ui.components.RemoteImage
import com.example.foodrescueteam.ui.components.ScreenTopBar
import com.example.foodrescueteam.ui.components.SecondaryButton
import com.example.foodrescueteam.ui.components.SectionTitle
import com.example.foodrescueteam.ui.components.SelectablePill
import com.example.foodrescueteam.ui.components.SmallTextButton
import com.example.foodrescueteam.ui.theme.AppPalette
import com.example.foodrescueteam.util.Formatters
import com.example.foodrescueteam.util.ImageLoader

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FoodEditorScreen(
    state: EditorUiState,
    todayEpochDay: Long,
    imageLoader: ImageLoader,
    onBack: () -> Unit,
    onInputModeChange: (EditorInputMode) -> Unit,
    onNameChange: (String) -> Unit,
    onQuickFood: (String) -> Unit,
    onQuantityChange: (String) -> Unit,
    onUnitChange: (String) -> Unit,
    onLocationChange: (StorageLocation) -> Unit,
    onBarcodeChange: (String) -> Unit,
    onClearBarcode: () -> Unit,
    onQueryBarcode: () -> Unit,
    onQuickDays: (Int) -> Unit,
    onPickDate: (Long) -> Unit,
    onAdoptSuggestion: () -> Unit,
    onShelfLifeChange: (String) -> Unit,
    onSave: () -> Unit,
) {
    var showDatePicker by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize()) {
        ScreenTopBar(
            title = if (state.mode == EditorMode.EDIT) "编辑食材" else "添加食材",
            subtitle = "填好到期日，系统会自动按紧急程度分组",
            onBack = onBack,
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // 录入方式切换
            AppCard(padding = 14.dp) {
                SectionTitle("录入方式")
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SelectablePill(
                        text = "✍️ 手动录入",
                        selected = state.inputMode == EditorInputMode.MANUAL,
                        onClick = { onInputModeChange(EditorInputMode.MANUAL) },
                        modifier = Modifier.weight(1f),
                    )
                    SelectablePill(
                        text = "🔎 条码查询",
                        selected = state.inputMode == EditorInputMode.BARCODE,
                        onClick = { onInputModeChange(EditorInputMode.BARCODE) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            if (state.inputMode == EditorInputMode.BARCODE) {
                AppCard(padding = 16.dp) {
                    SectionTitle("条码查询")
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "输入 8 至 14 位商品条码，联网查询名称、品牌和规格（Open Food Facts）。",
                        fontSize = 12.sp,
                        color = AppPalette.InkSoft,
                        lineHeight = 18.sp,
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = state.barcode,
                        onValueChange = onBarcodeChange,
                        label = { Text("商品条码") },
                        placeholder = { Text("例如 6901234567890") },
                        singleLine = true,
                        isError = state.errors[EditorField.BARCODE] != null,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    state.errors[EditorField.BARCODE]?.let { ErrorHint(it) }
                    Spacer(Modifier.height(10.dp))
                    val loading = state.barcodeState is BarcodeQueryState.Loading
                    PrimaryButton(
                        text = if (loading) "正在查询商品信息…" else "查询商品",
                        onClick = onQueryBarcode,
                        loading = loading,
                        enabled = !loading,
                        emoji = "🔎",
                    )
                    when (val query = state.barcodeState) {
                        is BarcodeQueryState.Success -> {
                            Spacer(Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = AppPalette.PrimarySoft,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    RemoteImage(
                                        url = state.imageUrl,
                                        imageLoader = imageLoader,
                                        modifier = Modifier.size(48.dp),
                                        placeholderEmoji = "🛒",
                                        shape = RoundedCornerShape(12.dp),
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            "已填充商品信息：${query.name}",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = AppPalette.PrimaryDeep,
                                        )
                                        val detailLine = listOf(state.brand, state.specification)
                                            .filter { it.isNotBlank() }
                                            .joinToString(" · ")
                                        if (detailLine.isNotBlank()) {
                                            Text(detailLine, fontSize = 12.sp, color = AppPalette.PrimaryDeep.copy(alpha = 0.85f))
                                        }
                                        Text(
                                            "到期日不会自动推断，请根据包装确认。",
                                            fontSize = 11.sp,
                                            color = AppPalette.PrimaryDeep.copy(alpha = 0.8f),
                                        )
                                    }
                                }
                            }
                        }
                        else -> Unit
                    }
                }
            }

            // 条码查询失败 / 查无结果提示（保留条码并转手动录入）
            when (val query = state.barcodeState) {
                BarcodeQueryState.NotFound -> {
                    RetainedBarcodeBanner(
                        title = "未找到该条码对应的商品（${state.barcode}）",
                        message = "已转为手动录入，条码已保留。请补全名称和到期日。",
                        background = AppPalette.AmberSoft,
                        foreground = AppPalette.AmberDark,
                        onRetry = onQueryBarcode,
                        onClear = onClearBarcode,
                    )
                }
                is BarcodeQueryState.Failed -> {
                    RetainedBarcodeBanner(
                        title = "商品查询失败：${query.reason}",
                        message = "已转为手动录入，条码已保留。可直接保存，或稍后重试查询。",
                        background = AppPalette.RedSoft,
                        foreground = AppPalette.RedDark,
                        onRetry = onQueryBarcode,
                        onClear = onClearBarcode,
                    )
                }
                else -> {
                    if (state.inputMode == EditorInputMode.MANUAL && state.barcode.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = AppPalette.SoftSurface,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    "已保留条码：${state.barcode}",
                                    fontSize = 12.sp,
                                    color = AppPalette.InkSoft,
                                    modifier = Modifier.weight(1f),
                                )
                                SmallTextButton(text = "重新查询", onClick = onQueryBarcode)
                                SmallTextButton(text = "清除", onClick = onClearBarcode, color = AppPalette.InkSoft)
                            }
                        }
                    }
                }
            }

            // 个人商品记忆建议日期（估算）
            state.suggestion?.let { suggestion ->
                SuggestionCard(suggestion = suggestion, onAdopt = onAdoptSuggestion)
            }

            // 表单
            AppCard(padding = 16.dp) {
                SectionTitle("食材信息")
                Spacer(Modifier.height(10.dp))
                Text("常用食材 · 点击快速填入", fontSize = 12.sp, color = AppPalette.InkSoft)
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    IngredientCatalog.quickFoodNames.forEach { quickName ->
                        SelectablePill(
                            text = quickName,
                            selected = state.name.trim() == quickName,
                            onClick = { onQuickFood(quickName) },
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                OutlinedTextField(
                    value = state.name,
                    onValueChange = onNameChange,
                    label = { Text("食材名称 *") },
                    placeholder = { Text("例如：鸡蛋") },
                    singleLine = true,
                    isError = state.errors[EditorField.NAME] != null,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                state.errors[EditorField.NAME]?.let { ErrorHint(it) }
                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text("数量 *", fontSize = 13.sp, color = AppPalette.InkSoft)
                        Text("大于 0，最大 999", fontSize = 11.sp, color = AppPalette.InkFaint)
                    }
                    val quantityValue = state.quantityText.trim().toDoubleOrNull()
                    val canDecrease = quantityValue != null && quantityValue > 1.0
                    val canIncrease = quantityValue != null && quantityValue < Validation.QUANTITY_MAX - 0.5
                    QuantityStepper(
                        valueText = state.quantityText,
                        canDecrease = canDecrease,
                        canIncrease = canIncrease,
                        onDecrease = {
                            val v = state.quantityText.trim().toDoubleOrNull() ?: 1.0
                            val next = (v - 1.0).coerceAtLeast(1.0)
                            onQuantityChange(Formatters.quantity(next))
                        },
                        onIncrease = {
                            val v = state.quantityText.trim().toDoubleOrNull() ?: 0.0
                            val next = (v + 1.0).coerceAtMost(Validation.QUANTITY_MAX)
                            onQuantityChange(Formatters.quantity(next))
                        },
                    )
                }
                state.errors[EditorField.QUANTITY]?.let { ErrorHint(it) }
                Spacer(Modifier.height(10.dp))

                Text("单位", fontSize = 12.sp, color = AppPalette.InkSoft)
                Spacer(Modifier.height(6.dp))
                val unitOptions = (listOf("个", "盒", "袋", "瓶", "克", "毫升") + state.unit)
                    .filter { it.isNotBlank() }
                    .distinct()
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    unitOptions.forEach { unit ->
                        SelectablePill(
                            text = unit,
                            selected = state.unit == unit,
                            onClick = { onUnitChange(unit) },
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))

                Text("存放位置", fontSize = 12.sp, color = AppPalette.InkSoft)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StorageLocation.entries.forEach { location ->
                        SelectablePill(
                            text = "${location.emoji} ${location.label}",
                            selected = state.location == location,
                            onClick = { onLocationChange(location) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))

                Text("到期日 *", fontSize = 12.sp, color = AppPalette.InkSoft)
                Spacer(Modifier.height(8.dp))
                Surface(
                    onClick = { showDatePicker = true },
                    shape = RoundedCornerShape(14.dp),
                    color = if (state.errors[EditorField.EXPIRY] != null) AppPalette.RedSoft else AppPalette.PrimaryMist,
                    border = BorderStroke(
                        1.dp,
                        if (state.errors[EditorField.EXPIRY] != null) AppPalette.Red else AppPalette.Primary.copy(alpha = 0.25f),
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            val expiry = state.expiryEpochDay
                            if (expiry == null) {
                                Text("点击选择到期日", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = AppPalette.InkSoft)
                            } else {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        DateMath.formatDate(expiry),
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = AppPalette.Ink,
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(DateMath.weekdayLabel(expiry), fontSize = 12.sp, color = AppPalette.InkSoft)
                                }
                                Spacer(Modifier.height(3.dp))
                                val days = ExpiryRules.daysLeft(expiry, todayEpochDay)
                                Text(
                                    ExpiryRules.countdownText(days),
                                    fontSize = 12.sp,
                                    color = if (days < 0) AppPalette.Red else AppPalette.InkSoft,
                                )
                            }
                        }
                        if (state.expiryEstimated && state.expiryEpochDay != null) {
                            PillTag(text = "估算日期", background = AppPalette.AmberSoft, foreground = AppPalette.AmberDark)
                            Spacer(Modifier.width(6.dp))
                        }
                        Text("更改 ›", fontSize = 13.sp, color = AppPalette.Primary, fontWeight = FontWeight.Medium)
                    }
                }
                state.errors[EditorField.EXPIRY]?.let { ErrorHint(it) }
                Spacer(Modifier.height(10.dp))
                Text("快捷天数（今天起算，结果自动标为估算日期）", fontSize = 11.sp, color = AppPalette.InkFaint)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(3, 7, 15, 30).forEach { days ->
                        SelectablePill(
                            text = "$days 天",
                            selected = state.expiryEstimated && state.expiryEpochDay == todayEpochDay + days,
                            onClick = { onQuickDays(days) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                if (state.expiryEstimated && state.expiryEpochDay != null) {
                    Spacer(Modifier.height(8.dp))
                    Surface(shape = RoundedCornerShape(12.dp), color = AppPalette.AmberSoft, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            "估算日期仅供参考，请以包装标注的生产日期与保质期为准；点击上方日期可手动确认。",
                            fontSize = 11.sp,
                            color = AppPalette.AmberDark,
                            lineHeight = 16.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))

                OutlinedTextField(
                    value = state.shelfLifeText,
                    onValueChange = onShelfLifeChange,
                    label = { Text("保质期天数（选填）") },
                    placeholder = { Text("例如：7") },
                    singleLine = true,
                    isError = state.errors[EditorField.SHELF_LIFE] != null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                state.errors[EditorField.SHELF_LIFE]?.let { ErrorHint(it) }
                Spacer(Modifier.height(4.dp))
                Text(
                    if (state.barcode.isNotBlank()) {
                        "填写后将记入个人商品记忆，下次查询同款条码时给出建议日期（估算）。"
                    } else {
                        "填写后随商品信息记入个人商品记忆；保质期天数必须为正整数。"
                    },
                    fontSize = 11.sp,
                    color = AppPalette.InkFaint,
                    lineHeight = 16.sp,
                )
            }

            state.saveError?.let {
                Surface(shape = RoundedCornerShape(14.dp), color = AppPalette.RedSoft, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        it,
                        fontSize = 13.sp,
                        color = AppPalette.RedDark,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }

            PrimaryButton(
                text = if (state.mode == EditorMode.EDIT) "保存修改" else "保存食材",
                onClick = onSave,
                loading = state.saving,
                enabled = !state.saving,
                emoji = "💾",
            )
            SecondaryButton(
                text = "取消",
                onClick = onBack,
                enabled = !state.saving,
            )
            Spacer(Modifier.height(12.dp))
        }
    }

    if (showDatePicker) {
        ExpiryDatePickerDialog(
            initialEpochDay = state.expiryEpochDay,
            todayEpochDay = todayEpochDay,
            onConfirm = {
                showDatePicker = false
                onPickDate(it)
            },
            onDismiss = { showDatePicker = false },
        )
    }
}

@Composable
private fun ErrorHint(text: String) {
    Text(
        text,
        fontSize = 12.sp,
        color = AppPalette.Red,
        fontWeight = FontWeight.Medium,
        modifier = Modifier.padding(start = 4.dp, top = 4.dp),
    )
}

@Composable
private fun RetainedBarcodeBanner(
    title: String,
    message: String,
    background: Color,
    foreground: Color,
    onRetry: () -> Unit,
    onClear: () -> Unit,
) {
    Surface(shape = RoundedCornerShape(16.dp), color = background, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
            Text(title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = foreground)
            Spacer(Modifier.height(3.dp))
            Text(message, fontSize = 12.sp, color = foreground.copy(alpha = 0.9f), lineHeight = 17.sp)
            Row(verticalAlignment = Alignment.CenterVertically) {
                SmallTextButton(text = "重试查询", onClick = onRetry, color = foreground)
                SmallTextButton(text = "清除条码", onClick = onClear, color = foreground.copy(alpha = 0.75f))
            }
        }
    }
}

@Composable
private fun SuggestionCard(suggestion: ProductSuggestion, onAdopt: () -> Unit) {
    Surface(shape = RoundedCornerShape(16.dp), color = AppPalette.AmberSoft, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                EmojiAvatar(emoji = "🧠", size = 34.dp, background = Color.White.copy(alpha = 0.65f))
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("来自个人商品记忆的估算", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = AppPalette.AmberDark)
                    Text(
                        "上次添加「${suggestion.name}」时记录保质期 ${suggestion.shelfLifeDays} 天",
                        fontSize = 12.sp,
                        color = AppPalette.AmberDark.copy(alpha = 0.9f),
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "建议到期日：${DateMath.formatDate(suggestion.suggestedEpochDay)}（今天 + ${suggestion.shelfLifeDays} 天，估算）",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = AppPalette.AmberDark,
            )
            Text(
                "这只是估算，不能直接当作真实到期日。请核对包装后点击采用，再保存。",
                fontSize = 11.sp,
                color = AppPalette.AmberDark.copy(alpha = 0.8f),
                lineHeight = 16.sp,
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                SmallTextButton(text = "采用建议日期（估算）", onClick = onAdopt, color = AppPalette.AmberDark)
            }
        }
    }
}
