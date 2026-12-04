package com.zhiwei.launcher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.zhiwei.launcher.data.AppEntry
import com.zhiwei.launcher.data.GlassStyle
import com.zhiwei.launcher.data.LauncherConfig

/**
 * 底部停靠栏，iOS 风格：圆角胶囊 + 可选玻璃材质。
 * 图标不显示名称，与 iOS Dock 一致。
 */
@Composable
fun DockBar(
    apps: List<AppEntry>,
    cfg: LauncherConfig,
    modifier: Modifier = Modifier,
    onBoundsChanged: (AppEntry, Float, Float, Float, Float) -> Unit,
    onLaunch: (AppEntry) -> Unit
) {
    if (!cfg.dockEnabled || apps.isEmpty()) return

    val shape = RoundedCornerShape(cfg.dockCornerPercent)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = cfg.pageHorizontalPadding.dp)
            .height(cfg.dockHeight.dp)
            .clip(shape)
            .background(brushFor(cfg.dockGlass, cfg.accentColor), shape)
            .then(
                if (cfg.dockGlass != GlassStyle.NONE)
                    Modifier.border(
                        width = 0.8.dp,
                        brush = Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.26f),
                                Color.White.copy(alpha = 0.04f)
                            )
                        ),
                        shape = shape
                    )
                else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            apps.forEach { entry ->
                AppIcon(
                    entry = entry,
                    cfg = cfg,
                    showLabel = false,
                    modifier = Modifier.weight(1f),
                    onBoundsChanged = onBoundsChanged,
                    onClick = onLaunch
                )
            }
        }
    }
}

/** 玻璃材质笔刷 */
fun brushFor(style: GlassStyle, accent: Long): Brush = when (style) {
    GlassStyle.NONE -> Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
    GlassStyle.LIGHT -> Brush.linearGradient(
        listOf(
            Color.White.copy(alpha = 0.14f),
            Color.White.copy(alpha = 0.05f)
        )
    )
    GlassStyle.HEAVY -> Brush.linearGradient(
        listOf(
            Color.White.copy(alpha = 0.26f),
            Color(accent).copy(alpha = 0.10f)
        )
    )
}