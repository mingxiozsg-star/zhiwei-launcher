package com.zhiwei.launcher.ui.ios

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ============================================================
// 主题：浅色 / 深色
// ============================================================

data class IOSTheme(val dark: Boolean) {
    val bg: Color get() = if (dark) IOS.DarkBg else IOS.LightBg
    val card: Color get() = if (dark) IOS.DarkCard else IOS.LightCard
    val label: Color get() = if (dark) IOS.LabelDark else IOS.LabelLight
    val secondary: Color get() = if (dark) IOS.SecondaryDark else IOS.SecondaryLight
    val tertiary: Color get() = if (dark) IOS.TertiaryDark else IOS.TertiaryLight
    val separator: Color get() = if (dark) IOS.SeparatorDark else IOS.SeparatorLight
    val fill: Color get() = if (dark) Color(0xFF2C2C2E) else Color(0xFFE9E9EB)
    val pressedRow: Color get() = if (dark) Color(0xFF2C2C2E) else Color(0xFFD1D1D6)
}

// ============================================================
// 分组
// ============================================================

@Composable
fun IOSSectionHeader(text: String, theme: IOSTheme, modifier: Modifier = Modifier) {
    Text(
        text = text.uppercase(),
        color = theme.secondary,
        fontSize = IOS.HeaderSize,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.4.sp,
        modifier = modifier.padding(
            start = IOS.SectionHeaderInset,
            end = IOS.SectionHeaderInset,
            top = 24.dp,
            bottom = 7.dp
        )
    )
}

@Composable
fun IOSSectionFooter(text: String, theme: IOSTheme, modifier: Modifier = Modifier) {
    Text(
        text = text,
        color = theme.secondary,
        fontSize = IOS.SecondarySize,
        lineHeight = 17.sp,
        modifier = modifier.padding(
            start = IOS.SectionHeaderInset,
            end = IOS.SectionHeaderInset,
            top = 7.dp
        )
    )
}

@Composable
fun IOSCard(
    theme: IOSTheme,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = IOS.ScreenInset)
            .clip(RoundedCornerShape(IOS.CardRadius))
            .background(theme.card),
        content = content
    )
}

@Composable
fun IOSRowDivider(theme: IOSTheme, insetStart: Dp = IOSDivider.Inset) {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(start = insetStart)
            .height(1.dp)
            .background(theme.separator.copy(alpha = 0.55f))
    )
}

// ============================================================
// 行
// ============================================================

@Composable
fun IOSRow(
    title: String,
    theme: IOSTheme,
    subtitle: String? = null,
    icon: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    showChevron: Boolean = false,
    trailing: @Composable (() -> Unit)? = null
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val bg by animateColorAsState(
        targetValue = if (pressed && onClick != null) theme.pressedRow else Color.Transparent,
        animationSpec = tween(90),
        label = "rowPress"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(bg)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interaction,
                        indication = null,
                        onClick = onClick
                    )
                } else Modifier
            )
            .defaultMinSize(minHeight = IOS.RowMinHeight)
            .padding(
                start = IOS.RowHorizontal,
                end = IOS.RowHorizontal,
                top = if (subtitle != null) 8.dp else 11.dp,
                bottom = if (subtitle != null) 8.dp else 11.dp
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            icon()
            Spacer(Modifier.width(12.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(text = title, color = theme.label, fontSize = IOS.BodySize)
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    color = theme.secondary,
                    fontSize = IOS.SecondarySize,
                    lineHeight = 17.sp,
                    modifier = Modifier.padding(top = 1.dp)
                )
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            trailing()
        }
        if (showChevron) {
            Spacer(Modifier.width(6.dp))
            Chevron(theme)
        }
    }
}

@Composable
fun Chevron(theme: IOSTheme, modifier: Modifier = Modifier) {
    Text(
        text = "\u203A",
        color = theme.tertiary,
        fontSize = 20.sp,
        fontWeight = FontWeight.Medium,
        modifier = modifier
    )
}

@Composable
fun IOSSymbol(color: Color, modifier: Modifier = Modifier, content: (@Composable () -> Unit)? = null) {
    Box(
        modifier = modifier
            .size(IOS.SymbolSize)
            .clip(RoundedCornerShape(7.dp))
            .background(color),
        contentAlignment = Alignment.Center
    ) {
        content?.invoke()
    }
}

// ============================================================
// 开关：51x31 胶囊，白色圆钮 27，开启绿色
// ============================================================

@Composable
fun IOSSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    theme: IOSTheme,
    enabled: Boolean = true
) {
    val trackColor by animateColorAsState(
        targetValue = when {
            !enabled -> if (theme.dark) Color(0xFF2C2C2E) else Color(0xFFD9D9DE)
            checked -> IOS.SystemGreen
            else -> if (theme.dark) Color(0xFF39393D) else Color(0xFFE9E9EB)
        },
        animationSpec = tween(180),
        label = "switchTrack"
    )
    val knobShift by animateDpAsState(
        targetValue = if (checked) 20.dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 650f),
        label = "switchKnob"
    )

    Box(
        modifier = Modifier
            .size(width = 51.dp, height = 31.dp)
            .clip(CircleShape)
            .background(trackColor)
            .pointerInput(enabled, checked) {
                if (enabled) {
                    detectTapGestures(onTap = { onCheckedChange(!checked) })
                }
            },
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            Modifier
                .offset(x = 2.dp + knobShift)
                .size(27.dp)
                .shadow(elevation = 1.5.dp, shape = CircleShape)
                .clip(CircleShape)
                .background(Color.White)
        )
    }
}

// ============================================================
// 滑块：4dp 细轨道 + 28dp 白色圆钮（iOS 外观）
// ============================================================

@Composable
fun IOSSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    theme: IOSTheme,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    accent: Color = IOS.SystemBlue
) {
    val density = LocalDensity.current
    val knobRadiusPx = with(density) { 14.dp.toPx() }
    var widthPx by remember { mutableStateOf(0f) }

    val span = (valueRange.endInclusive - valueRange.start).takeIf { it > 0f } ?: 1f
    val fraction = ((value - valueRange.start) / span).coerceIn(0f, 1f)

    // 轨道可用宽度需扣掉圆钮直径，否则两端圆钮会溢出
    val usable = (widthPx - knobRadiusPx * 2f).coerceAtLeast(1f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(36.dp)
            .onSizeChanged { widthPx = it.width.toFloat() }
            .pointerInput(valueRange, widthPx) {
                detectHorizontalDragGestures { change, _ ->
                    val x = (change.position.x - knobRadiusPx).coerceIn(0f, usable)
                    val f = x / usable
                    onValueChange(valueRange.start + f * span)
                }
            }
            .pointerInput(valueRange, widthPx) {
                detectTapGestures { pos ->
                    val x = (pos.x - knobRadiusPx).coerceIn(0f, usable)
                    val f = x / usable
                    onValueChange(valueRange.start + f * span)
                }
            },
        contentAlignment = Alignment.CenterStart
    ) {
        Canvas(Modifier.fillMaxWidth().height(36.dp)) {
            val cy = size.height / 2f
            val left = knobRadiusPx
            val right = (size.width - knobRadiusPx).coerceAtLeast(left + 1f)
            val trackH = 4.dp.toPx()

            // 未填充轨道
            drawRoundRect(
                color = theme.fill,
                topLeft = Offset(left, cy - trackH / 2f),
                size = androidx.compose.ui.geometry.Size(right - left, trackH),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(trackH / 2f)
            )
            // 已填充
            val filledW = (right - left) * fraction
            if (filledW > 0.5f) {
                drawRoundRect(
                    color = accent,
                    topLeft = Offset(left, cy - trackH / 2f),
                    size = androidx.compose.ui.geometry.Size(filledW, trackH),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(trackH / 2f)
                )
            }
            // 圆钮
            drawCircle(
                color = Color.White,
                radius = knobRadiusPx - 2.dp.toPx(),
                center = Offset(left + (right - left) * fraction, cy)
            )
        }
    }
}