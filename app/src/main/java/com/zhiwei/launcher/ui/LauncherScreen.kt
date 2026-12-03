package com.zhiwei.launcher.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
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
 * 桌面主界面。
 * 层级：背景 -> 内容(时钟 + 分页网格) + Dock + 指示器
 * 动画：launchAnimation 作用于内容与 Dock，enterAnimation 反向浮现
 */
@Composable
fun LauncherScreen(
    apps: List<AppEntry>,
    cfg: LauncherConfig,
    animState: LauncherAnimState,
    onLaunch: (AppEntry, Offset, Float) -> Unit,
    onOpenSettings: () -> Unit
) {
    val density = LocalDensity.current
    val configuration = LocalConfiguration.current
    val screenHeightPx = with(density) { configuration.screenHeightDp.dp.toPx() }

    // 图标位置索引：key -> (中心X, 中心Y, 尺寸)
    val positions = remember { mutableMapOf<String, Triple<Float, Float, Float>>() }

    val dockApps = remember(apps, cfg.dockCount) { apps.take(cfg.dockCount.coerceAtLeast(1)) }
    val gridApps = remember(apps, cfg.dockEnabled, cfg.dockCount) {
        if (cfg.dockEnabled) apps.drop(dockApps.size) else apps
    }

    val perPage = cfg.perPage
    val pageCount = max(1, (gridApps.size + perPage - 1) / perPage)
    val pagerState = rememberPagerState(pageCount = { pageCount })

    // 首屏图标逐个入场
    val enterP = animState.enterProgress.value
    val launchP = animState.launchProgress.value

    // 内容层变换原点（COLLAPSE 用点击图标位置）
    val originFraction = remember(animState.origin) {
        if (!cfg.launchFocusFromIcon) Offset(0.5f, 0.5f)
        else {
            val w = configuration.screenWidthDp.toFloat()
            val h = configuration.screenHeightDp.toFloat()
            val dx = with(density) { animState.origin.x.toDp().value }
            val dy = with(density) { animState.origin.y.toDp().value }
            Offset(
                (dx / w).coerceIn(0f, 1f),
                (dy / h).coerceIn(0f, 1f)
            )
        }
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
                .enterAnimation(cfg.enterAnim, enterP, screenHeightPx)
                .launchAnimation(cfg.launchAnim, launchP, originFraction, screenHeightPx)
        ) {
            // 时钟
            if (cfg.showClock) {
                ClockWidget(
                    cfg = cfg,
                    modifier = Modifier.padding(top = 24.dp, bottom = 8.dp)
                )
            } else {
                Spacer(Modifier.height(24.dp))
            }

            // 应用分页
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = cfg.pageHorizontalPadding.dp)
            ) { page ->
                val start = page * perPage
                val pageApps = gridApps.drop(start).take(perPage)

                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Top
                ) {
                    var index = 0
                    repeat(cfg.rows) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = (cfg.verticalGap / 2).dp),
                            horizontalArrangement = Arrangement.spacedBy(cfg.horizontalGap.dp)
                        ) {
                            repeat(cfg.columns) { col ->
                                val i = index++
                                val entry = pageApps.getOrNull(i)
                                if (entry == null) {
                                    Spacer(Modifier.weight(1f))
                                } else {
                                    val globalIndex = start + i
                                    IconSlot(
                                        entry = entry,
                                        cfg = cfg,
                                        globalIndex = globalIndex,
                                        onCenter = { e, x, y, s -> positions[e.key] = Triple(x, y, s) },
                                        onClick = { e ->
                                            val pos = positions[e.key]
                                            val center = if (pos != null) Offset(pos.first, pos.second) else Offset.Zero
                                            val size = pos?.third ?: 0f
                                            onLaunch(e, center, size)
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 页面指示器
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                PageIndicator(
                    pageCount = pageCount,
                    currentPage = pagerState.currentPage,
                    cfg = cfg
                )
            }

            // 停靠栏
            DockBar(
                apps = dockApps,
                cfg = cfg,
                modifier = Modifier.padding(bottom = 12.dp),
                onIconCenter = { e, x, y, s -> positions[e.key] = Triple(x, y, s) },
                onLaunch = { e ->
                    val pos = positions[e.key]
                    val center = if (pos != null) Offset(pos.first, pos.second) else Offset.Zero
                    val size = pos?.third ?: 0f
                    onLaunch(e, center, size)
                }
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
    onCenter: (AppEntry, Float, Float, Float) -> Unit,
    onClick: (AppEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val travelPx = with(density) { 420.dp.toPx() }
    val intro = remember(entry.key, cfg.introAnimEnabled) { Animatable(if (cfg.introAnimEnabled) 0f else 1f) }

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

    // 图标入场只由 intro 控制，整体浮现由外层 enterAnimation 负责，避免双重淡入
    AppIcon(
        entry = entry,
        cfg = cfg,
        modifier = modifier.iconIntroAnimation(
            progress = intro.value,
            fromBottom = cfg.introFromBottom,
            travelPx = travelPx
        ),
        onCenterChanged = onCenter,
        onClick = onClick
    )
}