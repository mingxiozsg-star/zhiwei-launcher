package com.zhiwei.launcher.anim

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import com.zhiwei.launcher.data.EasingType

/** 把配置里的缓动枚举翻译成 Compose 的 Easing */
fun EasingType.toEasing(): Easing = when (this) {
    EasingType.STANDARD -> FastOutLinearInEasing
    EasingType.EMPHASIZED -> CubicBezierEasing(0.2f, 0f, 0f, 1f)
    EasingType.OVERSHOOT -> CubicBezierEasing(0.34f, 1.56f, 0.64f, 1f)
    EasingType.ANTICIPATE -> CubicBezierEasing(0.6f, -0.28f, 0.735f, 0.045f)
    EasingType.LINEAR -> LinearEasing
}

/** 线性插值小工具 */
fun lerpFloat(start: Float, stop: Float, fraction: Float): Float =
    start + (stop - start) * fraction

/** 各缓动曲线在 Compose 动画中的默认值，供 UI 预览标签用 */
fun EasingType.sample(): Easing = toEasing()