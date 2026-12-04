package com.zhiwei.launcher.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zhiwei.launcher.data.AppEntry
import com.zhiwei.launcher.data.IconShape
import com.zhiwei.launcher.data.LabelWeight
import com.zhiwei.launcher.data.LauncherConfig
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sign
import kotlin.math.sin

/** 超椭圆（squircle）形状，n 越大越接近方形 */
class SquircleShape(private val n: Float = 4f) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: androidx.compose.ui.unit.Density
    ): Outline {
        val path = Path()
        val steps = 96
        val a = size.width / 2f
        val b = size.height / 2f
        val cx = a
        val cy = b
        val exp = 2f / n
        for (i in 0..steps) {
            val t = (i.toFloat() / steps) * 2f * PI.toFloat()
            val ct = cos(t)
            val st = sin(t)
            val x = cx + a * sign(ct) * abs(ct).pow(exp)
            val y = cy + b * sign(st) * abs(st).pow(exp)
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        return Outline.Generic(path)
    }
}

/** 根据配置解析出裁剪形状 */
fun resolveIconShape(cfg: LauncherConfig): Shape = when (cfg.iconShape) {
    IconShape.ORIGINAL -> RoundedCornerShape(0.dp)
    IconShape.ROUNDED -> RoundedCornerShape(cfg.iconCornerPercent)
    IconShape.CIRCLE -> CircleShape
    IconShape.SQUARE -> RoundedCornerShape(0.dp)
    IconShape.IRREGULAR -> SquircleShape(4f)
}

private fun LabelWeight.toFontWeight(): FontWeight = when (this) {
    LabelWeight.LIGHT -> FontWeight.Light
    LabelWeight.NORMAL -> FontWeight.Normal
    LabelWeight.MEDIUM -> FontWeight.Medium
    LabelWeight.BOLD -> FontWeight.Bold
}

/**
 * 桌面应用图标。
 * [onClickWithBounds] 回传图标在根节点中的中心点与尺寸，供 COLLAPSE 动画做缩放原点。
 */
@Composable
fun AppIcon(
    entry: AppEntry,
    cfg: LauncherConfig,
    showLabel: Boolean = cfg.showLabel,
    modifier: Modifier = Modifier,
    onCenterChanged: ((entry: AppEntry, centerX: Float, centerY: Float, sizePx: Float) -> Unit)? = null,
    onClick: (AppEntry) -> Unit
) {
    val iconState = rememberAppIconBitmap(entry)
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()

    val scale by animatePressScale(pressed, cfg.iconPressScale)
    val shape = resolveIconShape(cfg)

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(cfg.iconSize.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .onGloballyPositioned { coords ->
                    onCenterChanged?.let { cb ->
                        val pos = coords.positionInWindow()
                        cb(
                            entry,
                            pos.x + coords.size.width / 2f,
                            pos.y + coords.size.height / 2f,
                            coords.size.width.toFloat()
                        )
                    }
                }
                .clip(shape)
                .clickable(
                    interactionSource = interaction,
                    indication = null
                ) {
                    if (cfg.iconHaptic) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                    onClick(entry)
                }
                .padding(cfg.iconPadding.dp),
            contentAlignment = Alignment.Center
        ) {
            val bmp = iconState.value
            if (bmp != null) {
                Image(
                    bitmap = bmp,
                    contentDescription = entry.label,
                    contentScale = ContentScale.Fit,
                    colorFilter = if (cfg.iconTintEnabled) {
                        ColorFilter.tint(Color(cfg.iconTintColor))
                    } else null,
                    modifier = Modifier.size((cfg.iconSize - cfg.iconPadding * 2).dp)
                )
            } else {
                // 占位，避免闪烁
                Box(
                    modifier = Modifier
                        .size((cfg.iconSize - cfg.iconPadding * 2).dp)
                        .background(Color.White.copy(alpha = 0.08f), shape)
                )
            }
        }

        if (showLabel) {
            Text(
                text = entry.label,
                color = Color.White,
                fontSize = cfg.labelSize.sp,
                fontWeight = cfg.labelWeight.toFontWeight(),
                maxLines = cfg.labelMaxLines,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                lineHeight = (cfg.labelSize + 3).sp,
                modifier = Modifier
                    .padding(top = with(density) { 4.dp })
                    .fillMaxWidth()
            )
        }
    }
}

/** 按压缩放动画 */
@Composable
private fun animatePressScale(pressed: Boolean, target: Float) = androidx.compose.animation.core.animateFloatAsState(
    targetValue = if (pressed) target else 1f,
    animationSpec = androidx.compose.animation.core.spring(
        dampingRatio = androidx.compose.animation.core.Spring.DampingRatioMediumBouncy,
        stiffness = androidx.compose.animation.core.Spring.StiffnessMediumLow
    ),
    label = "pressScale"
)