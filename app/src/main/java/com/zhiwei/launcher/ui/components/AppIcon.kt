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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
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

/**
 * 超椭圆（squircle）形状。
 * iOS 图标用的正是 n≈5 的超椭圆，比单纯的圆角矩形更"饱满"：
 * 直边更长、四角过渡更连续，视觉上不会出现圆角矩形的"骨头感"。
 */
class SquircleShape(private val n: Float = 5f) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: androidx.compose.ui.unit.Density
    ): Outline {
        val path = Path()
        val steps = 128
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
    // 不裁剪，保留应用原始图标（含自适应图标自带的形状）
    IconShape.ORIGINAL -> RectangleShape
    // iOS 默认：基于尺寸比例的圆角矩形
    IconShape.ROUNDED -> RoundedCornerShape(cfg.iconCornerPercent)
    IconShape.CIRCLE -> CircleShape
    // 严格正方形，四角不圆润
    IconShape.SQUARE -> RoundedCornerShape(0.dp)
    // iOS squircle
    IconShape.IRREGULAR -> SquircleShape(5f)
}

/** 不裁剪的矩形形状 */
private val RectangleShape: Shape = object : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: androidx.compose.ui.unit.Density
    ): Outline = Outline.Rectangle(androidx.compose.ui.geometry.Rect(0f, 0f, size.width, size.height))
}

private fun LabelWeight.toFontWeight(): FontWeight = when (this) {
    LabelWeight.LIGHT -> FontWeight.Light
    LabelWeight.NORMAL -> FontWeight.Normal
    LabelWeight.MEDIUM -> FontWeight.Medium
    LabelWeight.BOLD -> FontWeight.Bold
}

/**
 * 桌面应用图标。
 *
 * [onBoundsChanged] 回传图标在**窗口**坐标系中的矩形（px），
 * 供系统级 scale-up 过渡使用。用 boundsInWindow 一次性拿到左上角与尺寸，
 * 避免 center 坐标再反算带来的舍入误差。
 */
@Composable
fun AppIcon(
    entry: AppEntry,
    cfg: LauncherConfig,
    showLabel: Boolean = cfg.showLabel,
    modifier: Modifier = Modifier,
    onBoundsChanged: ((entry: AppEntry, left: Float, top: Float, width: Float, height: Float) -> Unit)? = null,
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
                    onBoundsChanged?.let { cb ->
                        val r = coords.boundsInWindow()
                        if (r.width > 0f && r.height > 0f) {
                            cb(entry, r.left, r.top, r.width, r.height)
                        }
                    }
                }
                .then(
                    // iOS 风格投影：非常轻微，只在图标下方一点点
                    if (cfg.iconShadow) Modifier.shadow(
                        elevation = 3.dp,
                        shape = shape,
                        clip = false,
                        ambientColor = Color.Black.copy(alpha = 0.28f),
                        spotColor = Color.Black.copy(alpha = 0.32f)
                    ) else Modifier
                )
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
                    .padding(top = with(density) { 5.dp })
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