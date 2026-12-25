package com.example.foodrescueteam.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.foodrescueteam.domain.rules.DateMath
import com.example.foodrescueteam.domain.rules.ExpiryGroup
import com.example.foodrescueteam.ui.theme.AppPalette
import com.example.foodrescueteam.util.ImageLoader

@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    padding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(20.dp)
    val base = modifier.fillMaxWidth()
    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = base,
            shape = shape,
            color = AppPalette.Card,
            border = BorderStroke(1.dp, AppPalette.Line),
        ) {
            Column(Modifier.padding(padding), content = content)
        }
    } else {
        Surface(
            modifier = base,
            shape = shape,
            color = AppPalette.Card,
            border = BorderStroke(1.dp, AppPalette.Line),
        ) {
            Column(Modifier.padding(padding), content = content)
        }
    }
}

@Composable
fun PillTag(
    text: String,
    background: Color,
    foreground: Color,
    modifier: Modifier = Modifier,
    fontSize: Int = 11,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = background,
    ) {
        Text(
            text = text,
            color = foreground,
            fontSize = fontSize.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
        )
    }
}

@Composable
fun SelectablePill(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = if (selected) AppPalette.Primary else AppPalette.Card,
        border = BorderStroke(1.dp, if (selected) AppPalette.Primary else AppPalette.Line),
    ) {
        Text(
            text = text,
            color = if (selected) Color.White else AppPalette.InkSoft,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
        )
    }
}

fun countdownColors(daysLeft: Long): Pair<Color, Color> = when {
    daysLeft < 0 -> AppPalette.RedSoft to AppPalette.RedDark
    daysLeft == 0L -> Color(0xFFFCEBD3) to AppPalette.AmberDark
    daysLeft <= 3 -> AppPalette.AmberSoft to AppPalette.AmberDark
    daysLeft <= 7 -> AppPalette.PrimarySoft to AppPalette.PrimaryDeep
    else -> Color(0xFFEDF2EE) to AppPalette.InkSoft
}

@Composable
fun CountdownBadge(daysLeft: Long, text: String, modifier: Modifier = Modifier) {
    val (bg, fg) = countdownColors(daysLeft)
    PillTag(text = text, background = bg, foreground = fg, modifier = modifier, fontSize = 12)
}

@Composable
fun EmojiAvatar(emoji: String, modifier: Modifier = Modifier, size: Dp = 44.dp, background: Color = AppPalette.PrimaryMist) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(background),
        contentAlignment = Alignment.Center,
    ) {
        Text(emoji, fontSize = (size.value * 0.46f).sp)
    }
}

@Composable
fun SectionTitle(
    title: String,
    modifier: Modifier = Modifier,
    trailing: @Composable RowScope.() -> Unit = {},
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = AppPalette.Ink)
        trailing()
    }
}

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    emoji: String? = null,
) {
    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = AppPalette.Primary,
            contentColor = Color.White,
            disabledContainerColor = Color(0xFFB9CBBE),
            disabledContentColor = Color.White,
        ),
        contentPadding = PaddingValues(horizontal = 16.dp),
    ) {
        if (loading) {
            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
            Spacer(Modifier.width(8.dp))
        } else if (emoji != null) {
            Text(emoji, fontSize = 16.sp)
            Spacer(Modifier.width(6.dp))
        }
        Text(text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    emoji: String? = null,
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, AppPalette.Primary.copy(alpha = 0.5f)),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = AppPalette.PrimaryDeep),
        contentPadding = PaddingValues(horizontal = 16.dp),
    ) {
        if (emoji != null) {
            Text(emoji, fontSize = 15.sp)
            Spacer(Modifier.width(6.dp))
        }
        Text(text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun SmallTextButton(
    text: String,
    onClick: () -> Unit,
    color: Color = AppPalette.Primary,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
) {
    TextButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
    ) {
        Text(text, color = if (enabled) color else AppPalette.InkFaint, fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun CircleTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    background: Color = AppPalette.Card,
    contentColor: Color = AppPalette.Ink,
    size: Dp = 40.dp,
    enabled: Boolean = true,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.size(size),
        shape = CircleShape,
        color = background,
        border = BorderStroke(1.dp, AppPalette.Line),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(text, color = contentColor, fontSize = (size.value * 0.42f).sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun ScreenTopBar(
    title: String,
    onBack: () -> Unit,
    subtitle: String? = null,
    trailing: @Composable RowScope.() -> Unit = {},
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CircleTextButton(text = "‹", onClick = onBack)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = AppPalette.Ink)
            if (!subtitle.isNullOrBlank()) {
                Text(subtitle, fontSize = 12.sp, color = AppPalette.InkSoft)
            }
        }
        trailing()
    }
}

@Composable
fun TabHeader(
    title: String,
    subtitle: String,
    onSettings: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 16.dp, top = 12.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = AppPalette.Ink)
            Spacer(Modifier.height(2.dp))
            Text(subtitle, fontSize = 13.sp, color = AppPalette.InkSoft)
        }
        CircleTextButton(text = "⚙", onClick = onSettings)
    }
}

@Composable
fun EmptyState(
    emoji: String,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    actions: @Composable ColumnScope.() -> Unit = {},
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        EmojiAvatar(emoji = emoji, size = 84.dp)
        Spacer(Modifier.height(18.dp))
        Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = AppPalette.Ink, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(description, fontSize = 13.sp, color = AppPalette.InkSoft, textAlign = TextAlign.Center, lineHeight = 20.sp)
        Spacer(Modifier.height(20.dp))
        actions()
    }
}

@Composable
fun LoadingBlock(message: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CircularProgressIndicator(color = AppPalette.Primary, strokeWidth = 3.dp, modifier = Modifier.size(34.dp))
        Spacer(Modifier.height(12.dp))
        Text(message, fontSize = 13.sp, color = AppPalette.InkSoft)
    }
}

@Composable
fun ErrorBlock(
    title: String,
    message: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    emoji: String = "😵",
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        EmojiAvatar(emoji = emoji, size = 72.dp, background = AppPalette.RedSoft)
        Spacer(Modifier.height(16.dp))
        Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = AppPalette.Ink, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(message, fontSize = 13.sp, color = AppPalette.InkSoft, textAlign = TextAlign.Center, lineHeight = 20.sp)
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(18.dp))
            PrimaryButton(text = actionLabel, onClick = onAction, modifier = Modifier.width(200.dp))
        }
    }
}

@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    dismissText: String = "取消",
    danger: Boolean = false,
    busy: Boolean = false,
    errorText: String? = null,
    content: @Composable ColumnScope.() -> Unit = {},
) {
    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        containerColor = AppPalette.Card,
        shape = RoundedCornerShape(24.dp),
        title = { Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = AppPalette.Ink) },
        text = {
            Column {
                Text(message, fontSize = 14.sp, color = AppPalette.InkSoft, lineHeight = 21.sp)
                content()
                if (!errorText.isNullOrBlank()) {
                    Spacer(Modifier.height(10.dp))
                    Text(errorText, fontSize = 13.sp, color = AppPalette.Red, fontWeight = FontWeight.Medium)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                enabled = !busy,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (danger) AppPalette.Red else AppPalette.Primary,
                    contentColor = Color.White,
                ),
            ) {
                if (busy) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                    Spacer(Modifier.width(6.dp))
                }
                Text(confirmText, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !busy) {
                Text(dismissText, color = AppPalette.InkSoft)
            }
        },
    )
}

@Composable
fun QuantityStepper(
    valueText: String,
    canDecrease: Boolean,
    canIncrease: Boolean,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        CircleTextButton(
            text = "−",
            onClick = onDecrease,
            enabled = canDecrease,
            background = if (canDecrease) AppPalette.PrimaryMist else AppPalette.SoftSurface,
            contentColor = if (canDecrease) AppPalette.PrimaryDeep else AppPalette.InkFaint,
            size = 40.dp,
        )
        Box(
            modifier = Modifier.width(64.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(valueText.ifBlank { "0" }, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = AppPalette.Ink)
        }
        CircleTextButton(
            text = "+",
            onClick = onIncrease,
            enabled = canIncrease,
            background = if (canIncrease) AppPalette.PrimaryMist else AppPalette.SoftSurface,
            contentColor = if (canIncrease) AppPalette.PrimaryDeep else AppPalette.InkFaint,
            size = 40.dp,
        )
    }
}

@Composable
fun RemoteImage(
    url: String,
    imageLoader: ImageLoader,
    modifier: Modifier = Modifier,
    placeholderEmoji: String = "🍽",
    shape: RoundedCornerShape = RoundedCornerShape(18.dp),
) {
    var bitmap by remember(url) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(url) {
        bitmap = null
        if (url.isNotBlank()) {
            bitmap = imageLoader.load(url)
        }
    }
    Box(
        modifier = modifier
            .clip(shape)
            .background(Brush.linearGradient(listOf(Color(0xFFE7F1E8), Color(0xFFF8F0E2)))),
        contentAlignment = Alignment.Center,
    ) {
        val loaded = bitmap
        if (loaded != null) {
            Image(
                bitmap = loaded,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        } else {
            Text(placeholderEmoji, fontSize = 30.sp)
        }
    }
}

@Composable
fun DividerLine(modifier: Modifier = Modifier) {
    HorizontalDivider(modifier = modifier, color = AppPalette.Line, thickness = 1.dp)
}

/**
 * 共享 Compose 日期选择器（自绘月历，双端一致，不依赖平台日期控件）。
 */
@Composable
fun ExpiryDatePickerDialog(
    initialEpochDay: Long?,
    todayEpochDay: Long,
    onConfirm: (Long) -> Unit,
    onDismiss: () -> Unit,
) {
    val initialDate = DateMath.civilFromDays(initialEpochDay ?: todayEpochDay)
    var year by remember { mutableStateOf(initialDate.year) }
    var month by remember { mutableStateOf(initialDate.month) }
    var selected by remember { mutableStateOf(initialEpochDay ?: todayEpochDay) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AppPalette.Card,
        shape = RoundedCornerShape(24.dp),
        title = { Text("选择到期日", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = AppPalette.Ink) },
        text = {
            Column(Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    CircleTextButton(
                        text = "‹",
                        onClick = {
                            if (month == 1) {
                                year -= 1
                                month = 12
                            } else {
                                month -= 1
                            }
                        },
                        size = 36.dp,
                    )
                    Text(
                        "${year}年${month}月",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = AppPalette.Ink,
                    )
                    CircleTextButton(
                        text = "›",
                        onClick = {
                            if (month == 12) {
                                year += 1
                                month = 1
                            } else {
                                month += 1
                            }
                        },
                        size = 36.dp,
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth()) {
                    listOf("一", "二", "三", "四", "五", "六", "日").forEach { label ->
                        Text(
                            label,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            fontSize = 11.sp,
                            color = AppPalette.InkFaint,
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                val firstDay = DateMath.daysFromCivil(year, month, 1)
                val leading = DateMath.dayOfWeek(firstDay)
                val daysInMonth = DateMath.daysInMonth(year, month)
                val rows = (leading + daysInMonth + 6) / 7
                for (row in 0 until rows) {
                    Row(Modifier.fillMaxWidth()) {
                        for (col in 0..6) {
                            val dayNumber = row * 7 + col - leading + 1
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (dayNumber in 1..daysInMonth) {
                                    val dayEpoch = DateMath.daysFromCivil(year, month, dayNumber)
                                    val isSelected = dayEpoch == selected
                                    val isToday = dayEpoch == todayEpochDay
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(if (isSelected) AppPalette.Primary else Color.Transparent)
                                            .then(
                                                if (isToday && !isSelected) {
                                                    Modifier.border(1.dp, AppPalette.Primary, CircleShape)
                                                } else {
                                                    Modifier
                                                },
                                            )
                                            .clickable { selected = dayEpoch },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            dayNumber.toString(),
                                            fontSize = 13.sp,
                                            color = if (isSelected) Color.White else AppPalette.Ink,
                                            fontWeight = if (isSelected || isToday) FontWeight.SemiBold else FontWeight.Normal,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "已选：${DateMath.formatDate(selected)}（${DateMath.weekdayLabel(selected)}）",
                    fontSize = 13.sp,
                    color = AppPalette.PrimaryDeep,
                    fontWeight = FontWeight.Medium,
                )
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SmallTextButton(
                        text = "回到今天",
                        onClick = {
                            val today = DateMath.civilFromDays(todayEpochDay)
                            year = today.year
                            month = today.month
                            selected = todayEpochDay
                        },
                    )
                    SmallTextButton(
                        text = "明天",
                        onClick = {
                            val target = todayEpochDay + 1
                            val date = DateMath.civilFromDays(target)
                            year = date.year
                            month = date.month
                            selected = target
                        },
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(selected) },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AppPalette.Primary, contentColor = Color.White),
            ) {
                Text("确定", fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消", color = AppPalette.InkSoft)
            }
        },
    )
}
