package com.zhiwei.launcher.ui.ios

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zhiwei.launcher.data.AppEntry
import com.zhiwei.launcher.ui.components.rememberAppIconBitmap

/**
 * iOS 风格的应用多选列表（用于「隐藏应用」与「Dock 应用」）。
 *
 * @param selected 已选中的 AppEntry.key 集合
 * @param onToggle 点击某行时回调
 */
@Composable
fun IOSAppPicker(
    apps: List<AppEntry>,
    selected: Set<String>,
    onToggle: (AppEntry) -> Unit,
    theme: IOSTheme,
    modifier: Modifier = Modifier,
    emptyHint: String = "没有可显示的应用"
) {
    if (apps.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(emptyHint, color = theme.secondary, fontSize = IOS.SecondarySize)
        }
        return
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .height(320.dp)
            .clip(RoundedCornerShape(IOS.CardRadius))
            .background(theme.card)
    ) {
        LazyColumn(Modifier.fillMaxSize()) {
            items(apps, key = { it.key }) { app ->
                val checked = app.key in selected
                AppPickerRow(
                    app = app,
                    checked = checked,
                    theme = theme,
                    onClick = { onToggle(app) }
                )
            }
        }
    }
}

@Composable
private fun AppPickerRow(
    app: AppEntry,
    checked: Boolean,
    theme: IOSTheme,
    onClick: () -> Unit
) {
    val bmp = rememberAppIconBitmap(app)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = IOS.RowHorizontal, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val b = bmp.value
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(if (theme.dark) Color(0xFF2C2C2E) else Color(0xFFEFEFF4)),
            contentAlignment = Alignment.Center
        ) {
            if (b != null) {
                Image(
                    bitmap = b,
                    contentDescription = app.label,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text = app.label,
            color = theme.label,
            fontSize = IOS.BodySize,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        // iOS 勾选标记
        if (checked) {
            Text(
                text = "\u2713",
                color = IOS.SystemBlue,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

/**
 * iOS 风格的全屏应用选择页（带导航栏与完成按钮）。
 */
@Composable
fun IOSAppPickerPage(
    title: String,
    apps: List<AppEntry>,
    selected: Set<String>,
    onToggle: (AppEntry) -> Unit,
    onDone: () -> Unit,
    theme: IOSTheme,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(theme.bg)
    ) {
        // 导航栏
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .padding(horizontal = 12.dp)
        ) {
            Text(
                text = "完成",
                color = IOS.SystemBlue,
                fontSize = IOS.BodySize,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .clickable { onDone() }
            )
            Text(
                text = title,
                color = theme.label,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.align(Alignment.Center)
            )
        }
        IOSAppPicker(
            apps = apps,
            selected = selected,
            onToggle = onToggle,
            theme = theme,
            modifier = Modifier.padding(horizontal = IOS.ScreenInset)
        )
    }
}