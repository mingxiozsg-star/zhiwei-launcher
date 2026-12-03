package com.zhiwei.launcher.ui.settings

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
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** 设置页统一配色 */
object SettingsColors {
    val Bg = Color(0xFF0B0A10)
    val Card = Color(0xFF17151F)
    val CardBorder = Color(0xFF262232)
    val Primary = Color(0xFFFF5FA2)
    val Text = Color(0xFFF2EFF7)
    val TextDim = Color(0xFF9A94A8)
}

/** 分组标题 */
@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        color = SettingsColors.Primary,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = modifier.padding(start = 4.dp, top = 20.dp, bottom = 8.dp)
    )
}

/** 卡片容器 */
@Composable
fun SettingsCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SettingsColors.Card)
            .border(1.dp, SettingsColors.CardBorder, RoundedCornerShape(16.dp))
            .padding(vertical = 4.dp)
    ) {
        content()
    }
}

/** 普通行 */
@Composable
fun SettingRow(
    title: String,
    subtitle: String? = null,
    onClick: (() -> Unit)? = null,
    trailing: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = SettingsColors.Text, fontSize = 15.sp)
            if (subtitle != null) {
                Text(
                    subtitle,
                    color = SettingsColors.TextDim,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
        trailing?.invoke()
    }
}

/** 开关行 */
@Composable
fun SwitchRow(
    title: String,
    checked: Boolean,
    subtitle: String? = null,
    onCheckedChange: (Boolean) -> Unit
) {
    SettingRow(title, subtitle) {
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = SettingsColors.Primary,
                uncheckedThumbColor = Color(0xFF6E6880),
                uncheckedTrackColor = Color(0xFF2A2636)
            )
        )
    }
}

/** 滑块行 */
@Composable
fun SliderRow(
    title: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    valueText: String,
    steps: Int = 0,
    onValueChange: (Float) -> Unit
) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(title, color = SettingsColors.Text, fontSize = 15.sp)
            Text(valueText, color = SettingsColors.Primary, fontSize = 13.sp)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            steps = steps,
            colors = SliderDefaults.colors(
                thumbColor = SettingsColors.Primary,
                activeTrackColor = SettingsColors.Primary,
                inactiveTrackColor = Color(0xFF2A2636)
            )
        )
    }
}

/** 整数滑块（省去调用处来回转换） */
@Composable
fun IntSliderRow(
    title: String,
    value: Int,
    range: IntRange,
    onValueChange: (Int) -> Unit,
    unit: String = ""
) {
    SliderRow(
        title = title,
        value = value.toFloat(),
        range = range.first.toFloat()..range.last.toFloat(),
        valueText = "$value$unit",
        steps = (range.last - range.first - 1).coerceAtLeast(0),
        onValueChange = { onValueChange(it.toInt()) }
    )
}

/** 单选组（用于枚举） */
@Composable
fun <T> OptionGroup(
    title: String,
    options: List<T>,
    selected: T,
    labelOf: (T) -> String,
    onSelect: (T) -> Unit
) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
        Text(title, color = SettingsColors.Text, fontSize = 15.sp)
        Spacer(Modifier.height(8.dp))
        FlowRowSimple(
            options = options,
            selected = selected,
            labelOf = labelOf,
            onSelect = onSelect
        )
    }
}

/** 简易标签流式布局 */
@Composable
private fun <T> FlowRowSimple(
    options: List<T>,
    selected: T,
    labelOf: (T) -> String,
    onSelect: (T) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        options.chunked(2).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowItems.forEach { item ->
                    val active = item == selected
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (active) SettingsColors.Primary.copy(alpha = 0.18f)
                                else Color(0xFF211E2B)
                            )
                            .border(
                                1.dp,
                                if (active) SettingsColors.Primary else SettingsColors.CardBorder,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { onSelect(item) }
                            .padding(vertical = 9.dp, horizontal = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = labelOf(item),
                            color = if (active) SettingsColors.Primary else SettingsColors.TextDim,
                            fontSize = 13.sp
                        )
                    }
                }
                if (rowItems.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

/** 颜色选择行 */
@Composable
fun ColorRow(
    title: String,
    color: Long,
    palette: List<Long>,
    onPick: (Long) -> Unit
) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, color = SettingsColors.Text, fontSize = 15.sp, modifier = Modifier.weight(1f))
            Box(
                Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(Color(color))
                    .border(1.dp, Color.White.copy(alpha = 0.3f), CircleShape)
            )
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            palette.forEach { c ->
                val active = c == color
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color(c))
                        .border(
                            width = if (active) 2.dp else 1.dp,
                            color = if (active) Color.White else Color.White.copy(alpha = 0.18f),
                            shape = CircleShape
                        )
                        .clickable { onPick(c) }
                )
            }
        }
    }
}
/** 文本输入行 */
@Composable
fun TextInputRow(
    title: String,
    value: String,
    placeholder: String = "",
    onValueChange: (String) -> Unit
) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
        Text(title, color = SettingsColors.Text, fontSize = 15.sp)
        Spacer(Modifier.height(8.dp))
        androidx.compose.foundation.text.BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = androidx.compose.ui.text.TextStyle(
                color = SettingsColors.Text,
                fontSize = 14.sp
            ),
            cursorBrush = androidx.compose.ui.graphics.SolidColor(SettingsColors.Primary),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF211E2B))
                .border(1.dp, SettingsColors.CardBorder, RoundedCornerShape(10.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            decorationBox = { inner ->
                if (value.isEmpty()) {
                    Text(placeholder, color = SettingsColors.TextDim, fontSize = 14.sp)
                }
                inner()
            }
        )
    }
}

/** 通用配色板 */
val CommonPalette = listOf(
    0xFFFF5FA2, // 知微粉
    0xFF7C4DFF, // 紫
    0xFF2E7DFF, // 蓝
    0xFF00C2A8, // 青
    0xFF32D74B, // 绿
    0xFFFFB300, // 琥珀
    0xFFFF6B3D, // 橙
    0xFFFFFFFF  // 白
)

/** 深色配色板（背景用） */
val DarkPalette = listOf(
    0xFF0E0B14,
    0xFF1B1026,
    0xFF0A0A12,
    0xFF121820,
    0xFF1A1414,
    0xFF0F1A16,
    0xFF1C1B22,
    0xFF000000
)