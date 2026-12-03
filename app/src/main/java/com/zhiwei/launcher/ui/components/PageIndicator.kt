package com.zhiwei.launcher.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.zhiwei.launcher.data.LauncherConfig

/** 页面指示器：当前页为长条，其余为小圆点 */
@Composable
fun PageIndicator(
    pageCount: Int,
    currentPage: Int,
    cfg: LauncherConfig,
    modifier: Modifier = Modifier
) {
    if (!cfg.showPageIndicator || pageCount <= 1) return

    val base = Color(cfg.pageIndicatorColor)

    Row(
        modifier = modifier.padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(pageCount) { index ->
            val active = index == currentPage
            val width by animateDpAsState(
                targetValue = if (active) 18.dp else 6.dp,
                label = "dotWidth"
            )
            val color by animateColorAsState(
                targetValue = if (active) Color(cfg.accentColor) else base.copy(alpha = 0.38f),
                label = "dotColor"
            )
            Box(
                modifier = Modifier
                    .height(6.dp)
                    .width(width)
                    .clip(CircleShape)
                    .background(color)
            )
        }
    }
}