package com.zhiwei.launcher.anim

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.zhiwei.launcher.data.EnterAnimType
import com.zhiwei.launcher.data.LaunchAnimType

/** Modifier.blur 仅在 Android 12（API 31）及以上可用，低版本必须跳过 */
private val supportsBlur: Boolean
    get() = android.os.Build.VERSION.SDK_INT >= 31

/**
 * 打开应用动画 —— 作用在整个桌面内容层上。
 * [originFraction] 为点击图标在桌面容器内的相对位置（0..1），
 * 用于 COLLAPSE 的收拢原点；[travelPx] 为容器高度，用于位移类动画。
 */
fun Modifier.launchAnimation(
    type: LaunchAnimType,
    progress: Float,
    originFraction: Offset = Offset(0.5f, 0.5f),
    travelPx: Float = 0f
): Modifier {
    if (type == LaunchAnimType.NONE || progress <= 0f) return this
    val p = progress.coerceIn(0f, 1f)

    val base = this.graphicsLayer {
        transformOrigin = TransformOrigin(originFraction.x, originFraction.y)
        when (type) {
            LaunchAnimType.NONE -> Unit
            LaunchAnimType.FADE_OUT -> alpha = 1f - p

            LaunchAnimType.ZOOM_OUT -> {
                val s = 1f - 0.15f * p
                scaleX = s
                scaleY = s
                alpha = 1f - p
            }

            LaunchAnimType.DROP -> {
                val s = 1f - 0.20f * p
                scaleX = s
                scaleY = s
                translationY = travelPx * 0.25f * p
                alpha = 1f - p
            }

            LaunchAnimType.SLIDE_UP -> {
                translationY = -travelPx * 0.35f * p
                alpha = 1f - p
            }

            LaunchAnimType.SPIN_OUT -> {
                rotationZ = 180f * p
                val s = 1f - 0.65f * p
                scaleX = s
                scaleY = s
                alpha = 1f - p
            }

            LaunchAnimType.COLLAPSE -> {
                val s = 1f - 0.92f * p
                scaleX = s
                scaleY = s
                alpha = 1f - p * 1.2f
            }

            LaunchAnimType.ZOOM_BLUR -> {
                val s = 1f - 0.30f * p
                scaleX = s
                scaleY = s
                alpha = 1f - p
            }
        }
    }

    return if (type == LaunchAnimType.ZOOM_BLUR && supportsBlur) {
        base.blur((26f * p).dp)
    } else {
        base
    }
}

/** 回到桌面动画 —— 内容浮现 */
fun Modifier.enterAnimation(
    type: EnterAnimType,
    progress: Float,
    travelPx: Float = 0f
): Modifier {
    if (type == EnterAnimType.NONE) return this
    val p = progress.coerceIn(0f, 1f)

    val base = this.graphicsLayer {
        val eased = p
        when (type) {
            EnterAnimType.NONE -> alpha = 1f

            EnterAnimType.FADE_IN -> alpha = eased

            EnterAnimType.ZOOM_IN -> {
                val s = 0.88f + 0.12f * eased
                scaleX = s
                scaleY = s
                alpha = eased
            }

            EnterAnimType.RISE -> {
                translationY = travelPx * 0.06f * (1f - eased)
                alpha = eased
            }

            EnterAnimType.FALL_DOWN -> {
                translationY = -travelPx * 0.06f * (1f - eased)
                alpha = eased
            }

            EnterAnimType.SPRING -> {
                val s = 0.80f + 0.20f * eased
                scaleX = s
                scaleY = s
                alpha = eased
            }

            EnterAnimType.ZOOM_BLUR -> {
                val s = 0.85f + 0.15f * eased
                scaleX = s
                scaleY = s
                alpha = eased
            }
        }
    }

    return if (type == EnterAnimType.ZOOM_BLUR && supportsBlur) {
        base.blur((18f * (1f - p)).dp)
    } else {
        base
    }
}

/** 单个图标的首屏入场 */
fun Modifier.iconIntroAnimation(
    progress: Float,
    fromBottom: Boolean,
    travelPx: Float
): Modifier {
    val p = progress.coerceIn(0f, 1f)
    return this.graphicsLayer {
        alpha = p
        val s = 0.86f + 0.14f * p
        scaleX = s
        scaleY = s
        translationY = (if (fromBottom) 1f else -1f) * travelPx * 0.35f * (1f - p)
    }
}