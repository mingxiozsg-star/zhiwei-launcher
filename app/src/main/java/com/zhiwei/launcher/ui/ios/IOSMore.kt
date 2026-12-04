package com.zhiwei.launcher.ui.ios

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * iOS 分段控件（UISegmentedControl）。
 * 底部为灰色胶囊容器，选中项为白色浮起胶囊。
 * 选项超过 [maxPerRow] 时自动换行成多排。
 */
@Composable
fun <T> IOSSegmented(
    options: List<T>,
    selected: T,
    labelOf: (T) -> String,
    onSelect: (T) -> Unit,
    theme: IOSTheme,
    modifier: Modifier = Modifier,
    maxPerRow: Int = 4
) {
    val chunks = remember(options, maxPerRow) { options.chunked(maxPerRow) }
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        chunks.forEach { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(9.dp))
                    .background(theme.fill)
                    .padding(2.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                row.forEach { item ->
                    val active = item == selected
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(7.dp))
                            .background(
                                if (active) theme.card else Color.Transparent
                            )
                            .then(
                                if (active) {
                                    Modifier.border(
                                        0.5.dp,
                                        theme.separator.copy(alpha = 0.35f),
                                        RoundedCornerShape(7.dp)
                                    )
                                } else Modifier
                            )
                            .clickable { onSelect(item) }
                            .padding(vertical = 7.dp, horizontal = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = labelOf(item),
                            color = if (active) theme.label else theme.secondary,
                            fontSize = 13.sp,
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                            textAlign = TextAlign.Center,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

/**
 * iOS 颜色选择器：一排圆形色块，选中项外套白色圆环。
 */
@Composable
fun IOSColorPicker(
    colors: List<Long>,
    selected: Long,
    onPick: (Long) -> Unit,
    theme: IOSTheme,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = IOS.RowHorizontal, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        colors.forEach { c ->
            val active = c == selected
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(Color(c))
                    .then(
                        if (active) {
                            Modifier.border(2.dp, theme.label.copy(alpha = 0.65f), CircleShape)
                        } else {
                            Modifier.border(0.5.dp, theme.separator, CircleShape)
                        }
                    )
                    .clickable { onPick(c) }
            )
        }
    }
}

/**
 * iOS 滑块行：标题 + 右侧数值，下方滑块。
 */
@Composable
fun IOSSliderRow(
    title: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    valueText: String,
    theme: IOSTheme,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    accent: Color = IOS.SystemBlue
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = IOS.RowHorizontal, end = IOS.RowHorizontal, top = 10.dp, bottom = 4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, color = theme.label, fontSize = IOS.BodySize)
            Text(valueText, color = theme.secondary, fontSize = IOS.ValueSize)
        }
        Spacer(Modifier.height(2.dp))
        IOSSlider(
            value = value,
            onValueChange = onValueChange,
            theme = theme,
            valueRange = valueRange,
            accent = accent
        )
    }
}

/** 整数滑块行 */
@Composable
fun IOSIntSliderRow(
    title: String,
    value: Int,
    range: IntRange,
    onValueChange: (Int) -> Unit,
    theme: IOSTheme,
    unit: String = "",
    accent: Color = Color(0xFF007AFF)
) {
    IOSSliderRow(
        title = title,
        value = value.toFloat(),
        onValueChange = { v -> onValueChange(v.toInt()) },
        valueText = "$value$unit",
        theme = theme,
        valueRange = range.first.toFloat()..range.last.toFloat(),
        accent = accent
    )
}

/** iOS 文本输入行 */
@Composable
fun IOSTextField(
    title: String,
    value: String,
    onValueChange: (String) -> Unit,
    theme: IOSTheme,
    modifier: Modifier = Modifier,
    placeholder: String = ""
) {
    var text by remember(value) { mutableStateOf(value) }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = IOS.RowHorizontal, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            title,
            color = theme.label,
            fontSize = IOS.BodySize,
            modifier = Modifier.width(96.dp)
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(8.dp))
                .background(theme.fill)
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            androidx.compose.foundation.text.BasicTextField(
                value = text,
                onValueChange = {
                    text = it
                    onValueChange(it)
                },
                singleLine = true,
                textStyle = androidx.compose.ui.text.TextStyle(
                    color = theme.label,
                    fontSize = 16.sp
                ),
                cursorBrush = androidx.compose.ui.graphics.SolidColor(IOS.SystemBlue),
                modifier = Modifier.fillMaxWidth(),
                decorationBox = { inner ->
                    if (text.isEmpty()) {
                        Text(placeholder, color = theme.tertiary, fontSize = 16.sp)
                    }
                    inner()
                }
            )
        }
    }
}

/** 等宽小圆点页面指示器（iOS 风格：当前页为实心长条） */
@Composable
fun IOSPageDots(
    pageCount: Int,
    currentPage: Int,
    modifier: Modifier = Modifier,
    color: Color = Color.White
) {
    if (pageCount <= 1) return
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(pageCount) { i ->
            val active = i == currentPage
            Box(
                Modifier
                    .size(width = if (active) 18.dp else 7.dp, height = 7.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = if (active) 1f else 0.42f))
            )
        }
    }
}