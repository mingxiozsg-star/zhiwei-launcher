package com.zhiwei.launcher.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.zhiwei.launcher.anim.LauncherAnimState
import com.zhiwei.launcher.anim.enterAnimation
import com.zhiwei.launcher.anim.iconIntroAnimation
import com.zhiwei.launcher.anim.launchAnimation
import com.zhiwei.launcher.anim.toEasing
import com.zhiwei.launcher.data.AppEntry
import com.zhiwei.launcher.data.LauncherConfig
import com.zhiwei.launcher.ui.components.AppIcon
import com.zhiwei.launcher.ui.components.BackgroundLayer
import com.zhiwei.launcher.ui.components.ClockWidget
import com.zhiwei.launcher.ui.components.DockBar
import com.zhiwei.launcher.ui.components.PageIndicator
import kotlin.math.max

/**
 * 桌面主界面（iPhone 式全平铺，无应用抽屉）。
 *
 * 层级：背景 → 内容(时钟 + 全平铺分页网格 + 指示点) + Dock
 * 网格行**均分可用高度**，图标垂直居中，不再挤在上半屏。
 */
@Composable
fun LauncherScreen(
    apps: List<AppEntry>,
    cfg: LauncherConfig,
    animState: LauncherAnimState,
    onLaunch: (AppEntry, Rect) -> Unit,
    onOpenSettings: () -> Unit
) {
    // 图标在窗口坐标系中的矩形（px）
    val bounds = remember { mutableMapOf<String, Rect>() }
    // 内容容器的窗口矩形，用于把图标坐标换算成容器内相对比例
    var contentRect by remember { mutableStateOf(Rect.Zero) }
    var contentHeightPx by remember { mutableStateOf(0f) }

    val dockApps = remember(apps, cfg.dockPackages, cfg.dockCount) {
        if (cfg.dockPackages.isNotEmpty()) {
            cfg.dockPackages.mapNotNull { key -> apps.firstOrNull { it.key == key } }
        } else {
            apps.take(cfg.dockCount.coerceAtLeast(1))
        }
    }
    val gridApps = remember(apps, cfg.dockEnabled, dockApps) {
        if (cfg.dockEnabled) apps.filter { a -> dockApps.none { it.key == a.key } } else apps
    }

    val perPage = cfg.perPage
    val pageCount = max(1, (gridApps.size + perPage - 1) / perPage)
    val pagerState = rememberPagerState(pageCount = { pageCount })

    val enterP = animState.enterProgress.value
    val launchP = animState.launchProgress.value

    // 收拢原点：把图标中心从窗口坐标换算到内容容器内的 0..1 比例
    val originFraction = remember(animState.origin, contentRect, cfg.launchFocusFromIcon) {
        if (!cfg.launchFocusFromIcon || contentRect.width <= 0f || contentRect.height <= 0f) {
            Offset(0.5f, 0.5f)
        } else {
            Offset(
                ((animState.origin.x - contentRect.left) / contentRect.width).coerceIn(0f, 1f),
                ((animState.origin.y - contentRect.top) / contentRect.height).coerceIn(0f, 1f)
            )
        }
    }

    fun fire(entry: AppEntry) {
        val r = bounds[entry.key]
        onLaunch(entry, r ?: Rect.Zero)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        BackgroundLayer(cfg = cfg)

        // 空白处长按进入设置（位于内容层下方，图标/滑动优先消费事件）
        Box(
            modifier = Modifier
                .matchParentSize()
                .pointerInput(cfg) {
                    detectTapGestures(onLongPress = { onOpenSettings() })
                }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .onGloballyPositioned { coords ->
                    contentRect = coords.boundsInWindow()
                    contentHeightPx = coords.size.height.toFloat()
                }
                .enterAnimation(cfg.enterAnim, enterP, contentHeightPx)
                .launchAnimation(cfg.launchAnim, launchP, originFraction, contentHeightPx)
        ) {
            // 时钟
            if (cfg.showClock) {
                ClockWidget(
                    cfg = cfg,
                    modifier = Modifier.padding(top = 18.dp, bottom = 6.dp)
                )
            } else {
                Spacer(Modifier.height(12.dp))
            }

            // 应用分页：行均分高度
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = cfg.pageHorizontalPadding.dp)
            ) { page ->
                val start = page * perPage
                val pageApps = gridApps.drop(start).take(perPage)

                Column(modifier = Modifier.fillMaxSize()) {
                    repeat(cfg.rows) { row ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(cfg.horizontalGap.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            repeat(cfg.columns) { col ->
                                val i = row * cfg.columns + col
                                val entry = pageApps.getOrNull(i)
                                if (entry == null) {
                                    Spacer(Modifier.weight(1f))
                                } else {
                                    IconSlot(
                                        entry = entry,
                                        cfg = cfg,
                                        globalIndex = start + i,
                                        onBounds = { e, left, top, w, h ->
                                            bounds[e.key] = Rect(left, top, left + w, top + h)
                                        },
                                        onClick = { e -> fire(e) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 页面指示点
            if (cfg.showPageIndicator) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    PageIndicator(
                        pageCount = pageCount,
                        currentPage = pagerState.currentPage,
                        cfg = cfg
                    )
                }
            } else {
                Spacer(Modifier.height(8.dp))
            }

            // 停靠栏
            DockBar(
                apps = dockApps,
                cfg = cfg,
                modifier = Modifier.padding(bottom = 10.dp),
                onBoundsChanged = { e, left, top, w, h ->
                    bounds[e.key] = Rect(left, top, left + w, top + h)
                },
                onLaunch = { e -> fire(e) }
            )
        }
    }
}

/** 网格中的单个图标，负责自己的入场动画 */
@Composable
private fun IconSlot(
    entry: AppEntry,
    cfg: LauncherConfig,
    globalIndex: Int,
    onBounds: (AppEntry, Float, Float, Float, Float) -> Unit,
    onClick: (AppEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val travelPx = with(density) { 420.dp.toPx() }
    val intro = remember(entry.key, cfg.introAnimEnabled) {
        Animatable(if (cfg.introAnimEnabled) 0f else 1f)
    }

    LaunchedEffect(entry.key, cfg.introAnimEnabled) {
        if (cfg.introAnimEnabled) {
            kotlinx.coroutines.delay((globalIndex * cfg.introStagger).toLong())
            intro.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = cfg.introDuration,
                    easing = cfg.enterEasing.toEasing()
                )
            )
        } else {
            intro.snapTo(1f)
        }
    }

    AppIcon(
        entry = entry,
        cfg = cfg,
        modifier = modifier.iconIntroAnimation(
            progress = intro.value,
            fromBottom = cfg.introFromBottom,
            travelPx = travelPx
        ),
        onBoundsChanged = onBounds,
        onClick = onClick
    )
}