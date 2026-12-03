package com.zhiwei.launcher.anim

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import com.zhiwei.launcher.data.AppEntry
import com.zhiwei.launcher.data.EnterAnimType
import com.zhiwei.launcher.data.LaunchAnimType
import com.zhiwei.launcher.data.LauncherConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * 桌面三套动画的统一状态机：
 *  - launchProgress  0->1  打开应用时桌面收起
 *  - enterProgress   0->1  从应用返回时桌面浮现
 *  - introIndex      首屏图标逐个入场
 */
class LauncherAnimState(private val scope: CoroutineScope) {

    /** 打开应用动画进度 */
    val launchProgress = Animatable(0f)

    /** 回到桌面动画进度 */
    val enterProgress = Animatable(0f)

    /** 正在启动的应用（用于收拢动画的原点） */
    var launching by mutableStateOf<AppEntry?>(null)
        private set

    /** 点击图标在窗口中的中心点（像素） */
    var origin by mutableStateOf(Offset.Zero)
        private set

    /** 点击图标尺寸（像素） */
    var originSize by mutableStateOf(0f)
        private set

    /**
     * 播放打开动画，动画结束后才真正 startActivity，
     * 这样用户看到的是"桌面收起 -> 应用出现"的连贯感。
     */
    fun playLaunch(
        entry: AppEntry,
        originCenter: Offset,
        iconSizePx: Float,
        cfg: LauncherConfig,
        onFinished: () -> Unit
    ) {
        origin = originCenter
        originSize = iconSizePx
        launching = entry

        if (cfg.launchAnim == LaunchAnimType.NONE || cfg.launchDuration <= 0) {
            onFinished()
            return
        }
        scope.launch {
            launchProgress.snapTo(0f)
            launchProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = cfg.launchDuration,
                    easing = cfg.launchEasing.toEasing()
                )
            )
            onFinished()
        }
    }

    /** Activity 重新可见时调用：重置并播放"回到桌面"动画 */
    fun playEnter(cfg: LauncherConfig) {
        scope.launch {
            launching = null
            launchProgress.snapTo(0f)

            if (cfg.enterAnim == EnterAnimType.NONE || cfg.enterDuration <= 0) {
                enterProgress.snapTo(1f)
                return@launch
            }
            enterProgress.snapTo(0f)
            enterProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = cfg.enterDuration,
                    easing = cfg.enterEasing.toEasing()
                )
            )
        }
    }

    /** 强制复位（配置变更后） */
    fun reset() {
        scope.launch {
            launching = null
            launchProgress.snapTo(0f)
            enterProgress.snapTo(1f)
        }
    }
}

@Composable
fun rememberLauncherAnimState(): LauncherAnimState {
    val scope = rememberCoroutineScope()
    return remember { LauncherAnimState(scope) }
}