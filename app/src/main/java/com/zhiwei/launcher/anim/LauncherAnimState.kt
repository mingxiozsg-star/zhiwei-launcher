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
 *
 * 关键设计：打开应用时，`startActivity` 与收起动画**并行**触发，
 * 而不是"动画播完再启动"——后者正是用户感知到的"跳转"来源。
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
     * 播放打开动画。
     *
     * [start] 会**立即**被调用（触发 startActivity 与系统级图标展开过渡），
     * 桌面自身的收起动画随后并行播放，因此不会产生等待空档。
     *
     * @return start 是否成功；失败则复位并返回 false
     */
    fun playLaunch(
        entry: AppEntry,
        originCenter: Offset,
        iconSizePx: Float,
        cfg: LauncherConfig,
        start: () -> Boolean
    ): Boolean {
        origin = originCenter
        originSize = iconSizePx
        launching = entry

        // 先启动目标应用 —— 系统过渡立即开始
        val started = start()
        if (!started) {
            launching = null
            scope.launch { launchProgress.snapTo(0f) }
            return false
        }

        if (cfg.launchAnim == LaunchAnimType.NONE || cfg.launchDuration <= 0) {
            return true
        }

        // 桌面收缩与系统过渡并行，不阻塞启动
        scope.launch {
            launchProgress.snapTo(0f)
            launchProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = cfg.launchDuration,
                    easing = cfg.launchEasing.toEasing()
                )
            )
        }
        return true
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