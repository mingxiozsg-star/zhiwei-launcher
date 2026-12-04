package com.zhiwei.launcher.ui.settings

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zhiwei.launcher.data.AppEntry
import com.zhiwei.launcher.data.AppLauncher
import com.zhiwei.launcher.data.AppRepository
import com.zhiwei.launcher.data.BackgroundMode
import com.zhiwei.launcher.data.ConfigStore
import com.zhiwei.launcher.data.EasingType
import com.zhiwei.launcher.data.EnterAnimType
import com.zhiwei.launcher.data.GlassStyle
import com.zhiwei.launcher.data.IconShape
import com.zhiwei.launcher.data.LabelWeight
import com.zhiwei.launcher.data.LaunchAnimType
import com.zhiwei.launcher.data.SortMode
import com.zhiwei.launcher.ui.ios.IOS
import com.zhiwei.launcher.ui.ios.IOSAppPickerPage
import com.zhiwei.launcher.ui.ios.IOSCard
import com.zhiwei.launcher.ui.ios.IOSColorPicker
import com.zhiwei.launcher.ui.ios.IOSIntSliderRow
import com.zhiwei.launcher.ui.ios.IOSRow
import com.zhiwei.launcher.ui.ios.IOSRowDivider
import com.zhiwei.launcher.ui.ios.IOSSectionFooter
import com.zhiwei.launcher.ui.ios.IOSSectionHeader
import com.zhiwei.launcher.ui.ios.IOSSegmented
import com.zhiwei.launcher.ui.ios.IOSSliderRow
import com.zhiwei.launcher.ui.ios.IOSSwitch
import com.zhiwei.launcher.ui.ios.IOSTheme
import com.zhiwei.launcher.ui.ios.IOSTextField

/** 常用色板 */
private val AccentPalette = listOf(
    0xFFFF5FA2, 0xFF007AFF, 0xFF34C759, 0xFFFF9500,
    0xFFFF3B30, 0xFFAF52DE, 0xFF5AC8FA, 0xFFFFFFFF
)

private val BgPalette = listOf(
    0xFF0E0B14, 0xFF000000, 0xFF1C1C1E, 0xFF2C2C2E,
    0xFF1B1026, 0xFF0A0A12, 0xFF101820, 0xFF141B2E
)

@Composable
fun SettingsScreen(onBack: () -> Unit) {
    val cfg by ConfigStore.config.collectAsState()
    val context = LocalContext.current
    val dark = isSystemInDarkTheme()
    val theme = remember(dark) { IOSTheme(dark) }

    var showHiddenPicker by remember { mutableStateOf(false) }
    var showDockPicker by remember { mutableStateOf(false) }
    var allApps by remember { mutableStateOf<List<AppEntry>>(emptyList()) }

    // 加载全部应用（供隐藏 / Dock 选择）
    androidx.compose.runtime.LaunchedEffect(Unit) {
        allApps = AppRepository.sort(
            AppRepository.loadApps(context, emptySet()),
            cfg.sortMode
        )
    }

    val pickImage = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            ConfigStore.edit {
                it.copy(backgroundMode = BackgroundMode.IMAGE, backgroundImageUri = uri.toString())
            }
        }
    }

    val hidden = remember(cfg.hiddenPackages) { cfg.hiddenPackages }
    val dockSel = remember(cfg.dockPackages) { cfg.dockPackages.toSet() }

    if (showHiddenPicker) {
        IOSAppPickerPage(
            title = "隐藏应用",
            apps = allApps,
            selected = hidden,
            onToggle = { app ->
                ConfigStore.edit { c ->
                    val s = c.hiddenPackages.toMutableSet()
                    if (!s.add(app.key)) s.remove(app.key)
                    c.copy(hiddenPackages = s)
                }
            },
            onDone = { showHiddenPicker = false },
            theme = theme,
            modifier = Modifier.systemBarsPadding()
        )
        return
    }

    if (showDockPicker) {
        IOSAppPickerPage(
            title = "Dock 应用",
            apps = allApps,
            selected = dockSel,
            onToggle = { app ->
                ConfigStore.edit { c ->
                    val list = c.dockPackages.toMutableList()
                    if (!list.remove(app.key)) list.add(app.key)
                    c.copy(dockPackages = list)
                }
            },
            onDone = { showDockPicker = false },
            theme = theme,
            modifier = Modifier.systemBarsPadding()
        )
        return
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(theme.bg)
    ) {
        // iOS 导航栏
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .systemBarsPadding()
                .height(48.dp)
                .padding(horizontal = 12.dp)
        ) {
            Row(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .clip(CircleShape)
                    .clickable { onBack() }
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "‹",
                    color = IOS.SystemBlue,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Light
                )
                Text(
                    text = "返回",
                    color = IOS.SystemBlue,
                    fontSize = IOS.BodySize
                )
            }
            Text(
                text = "桌面设置",
                color = theme.label,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 48.dp)
        ) {
            // ================= 默认桌面 =================
            item { IOSSectionHeader("默认桌面", theme) }
            item {
                IOSCard(theme) {
                    val ctx = LocalContext.current
                    IOSRow(
                        title = "设为默认桌面",
                        subtitle = "替换系统桌面，成为按 Home 键的归属",
                        theme = theme,
                        showChevron = true,
                        onClick = {
                            AppLauncher.requestDefaultLauncher(ctx, null)
                        }
                    )
                }
            }
            item {
                IOSSectionFooter(
                    "也可以打开 设置 → 应用 → 默认应用 → 桌面 手动选择「知微桌面」",
                    theme
                )
            }

            // ================= 布局 =================
            item { IOSSectionHeader("布局与网格", theme) }
            item {
                IOSCard(theme) {
                    IOSIntSliderRow("列数", cfg.columns, 3..7, { v ->
                        ConfigStore.edit { it.copy(columns = v) }
                    }, theme)
                    IOSRowDivider(theme)
                    IOSIntSliderRow("行数", cfg.rows, 3..7, { v ->
                        ConfigStore.edit { it.copy(rows = v) }
                    }, theme)
                    IOSRowDivider(theme)
                    IOSIntSliderRow("水平间距", cfg.horizontalGap, 0..32, { v ->
                        ConfigStore.edit { it.copy(horizontalGap = v) }
                    }, theme, "dp")
                    IOSRowDivider(theme)
                    IOSIntSliderRow("垂直间距", cfg.verticalGap, 0..48, { v ->
                        ConfigStore.edit { it.copy(verticalGap = v) }
                    }, theme, "dp")
                    IOSRowDivider(theme)
                    IOSIntSliderRow("页面边距", cfg.pageHorizontalPadding, 0..40, { v ->
                        ConfigStore.edit { it.copy(pageHorizontalPadding = v) }
                    }, theme, "dp")
                }
            }
            item { IOSSectionFooter("所有图标平铺在桌面，无应用抽屉", theme) }

            // ================= 图标 =================
            item { IOSSectionHeader("图标外观", theme) }
            item {
                IOSCard(theme) {
                    IOSSegmented(
                        options = IconShape.entries.toList(),
                        selected = cfg.iconShape,
                        labelOf = { it.label },
                        onSelect = { s -> ConfigStore.edit { it.copy(iconShape = s) } },
                        theme = theme,
                        modifier = Modifier.padding(12.dp),
                        maxPerRow = 5
                    )
                    IOSRowDivider(theme, 0.dp)
                    IOSIntSliderRow("图标大小", cfg.iconSize, 36..88, { v ->
                        ConfigStore.edit { it.copy(iconSize = v) }
                    }, theme, "dp")
                    if (cfg.iconShape == IconShape.ROUNDED) {
                        IOSRowDivider(theme)
                        IOSIntSliderRow("圆角比例", cfg.iconCornerPercent, 0..50, { v ->
                            ConfigStore.edit { it.copy(iconCornerPercent = v) }
                        }, theme, "%")
                    }
                    IOSRowDivider(theme)
                    IOSIntSliderRow("图标内边距", cfg.iconPadding, 0..16, { v ->
                        ConfigStore.edit { it.copy(iconPadding = v) }
                    }, theme, "dp")
                    IOSRowDivider(theme)
                    IOSSwitchRow(
                        title = "图标投影",
                        subtitle = "iOS 风格的轻微阴影",
                        checked = cfg.iconShadow,
                        theme = theme,
                        onCheckedChange = { v -> ConfigStore.edit { it.copy(iconShadow = v) } }
                    )
                    IOSRowDivider(theme)
                    IOSSliderRow(
                        title = "按压缩放",
                        value = cfg.iconPressScale,
                        onValueChange = { v -> ConfigStore.edit { it.copy(iconPressScale = v) } },
                        valueText = "${(cfg.iconPressScale * 100).toInt()}%",
                        theme = theme,
                        valueRange = 0.6f..1f
                    )
                    IOSRowDivider(theme)
                    IOSSwitchRow(
                        title = "点击振动",
                        checked = cfg.iconHaptic,
                        theme = theme,
                        onCheckedChange = { v -> ConfigStore.edit { it.copy(iconHaptic = v) } }
                    )
                }
            }

            // ================= 标签 =================
            item { IOSSectionHeader("名称标签", theme) }
            item {
                IOSCard(theme) {
                    IOSSwitchRow(
                        title = "显示名称",
                        checked = cfg.showLabel,
                        theme = theme,
                        onCheckedChange = { v -> ConfigStore.edit { it.copy(showLabel = v) } }
                    )
                    if (cfg.showLabel) {
                        IOSRowDivider(theme)
                        IOSIntSliderRow("字号", cfg.labelSize, 8..18, { v ->
                            ConfigStore.edit { it.copy(labelSize = v) }
                        }, theme, "sp")
                        IOSRowDivider(theme)
                        IOSIntSliderRow("最多行数", cfg.labelMaxLines, 1..3, { v ->
                            ConfigStore.edit { it.copy(labelMaxLines = v) }
                        }, theme)
                        IOSRowDivider(theme, 0.dp)
                        IOSSegmented(
                            options = LabelWeight.entries.toList(),
                            selected = cfg.labelWeight,
                            labelOf = { it.label },
                            onSelect = { w -> ConfigStore.edit { it.copy(labelWeight = w) } },
                            theme = theme,
                            modifier = Modifier.padding(12.dp),
                            maxPerRow = 4
                        )
                    }
                }
            }

            // ================= 停靠栏 =================
            item { IOSSectionHeader("底部停靠栏", theme) }
            item {
                IOSCard(theme) {
                    IOSSwitchRow(
                        title = "启用停靠栏",
                        checked = cfg.dockEnabled,
                        theme = theme,
                        onCheckedChange = { v -> ConfigStore.edit { it.copy(dockEnabled = v) } }
                    )
                    if (cfg.dockEnabled) {
                        IOSRowDivider(theme)
                        IOSRow(
                            title = "自定义 Dock 应用",
                            subtitle = "已选 ${cfg.dockPackages.size} 个",
                            theme = theme,
                            showChevron = true,
                            onClick = { showDockPicker = true }
                        )
                        IOSRowDivider(theme)
                        IOSIntSliderRow("高度", cfg.dockHeight, 60..120, { v ->
                            ConfigStore.edit { it.copy(dockHeight = v) }
                        }, theme, "dp")
                        IOSRowDivider(theme)
                        IOSIntSliderRow("圆角", cfg.dockCornerPercent, 0..50, { v ->
                            ConfigStore.edit { it.copy(dockCornerPercent = v) }
                        }, theme, "%")
                        IOSRowDivider(theme, 0.dp)
                        IOSSegmented(
                            options = GlassStyle.entries.toList(),
                            selected = cfg.dockGlass,
                            labelOf = { it.label },
                            onSelect = { g -> ConfigStore.edit { it.copy(dockGlass = g) } },
                            theme = theme,
                            modifier = Modifier.padding(12.dp),
                            maxPerRow = 3
                        )
                    }
                }
            }
            item {
                IOSSectionFooter(
                    if (cfg.dockPackages.isEmpty()) "未指定时自动取前几个应用填满 Dock"
                    else "Dock 中最多显示 ${cfg.dockPackages.size} 个已选应用",
                    theme
                )
            }

            // ================= 隐藏应用 =================
            item { IOSSectionHeader("隐藏应用", theme) }
            item {
                IOSCard(theme) {
                    IOSRow(
                        title = "选择要隐藏的应用",
                        subtitle = if (cfg.hiddenPackages.isEmpty()) "未隐藏任何应用"
                        else "已隐藏 ${cfg.hiddenPackages.size} 个",
                        theme = theme,
                        showChevron = true,
                        onClick = { showHiddenPicker = true }
                    )
                }
            }

            // ================= 背景 =================
            item { IOSSectionHeader("背景", theme) }
            item {
                IOSCard(theme) {
                    IOSSegmented(
                        options = BackgroundMode.entries.toList(),
                        selected = cfg.backgroundMode,
                        labelOf = { it.label },
                        onSelect = { m -> ConfigStore.edit { it.copy(backgroundMode = m) } },
                        theme = theme,
                        modifier = Modifier.padding(12.dp),
                        maxPerRow = 4
                    )
                    when (cfg.backgroundMode) {
                        BackgroundMode.COLOR -> {
                            IOSRowDivider(theme, 0.dp)
                            IOSColorPicker(
                                colors = BgPalette,
                                selected = cfg.solidColor,
                                onPick = { c -> ConfigStore.edit { it.copy(solidColor = c) } },
                                theme = theme
                            )
                        }

                        BackgroundMode.GRADIENT -> {
                            IOSRowDivider(theme, 0.dp)
                            IOSColorPicker(
                                colors = BgPalette,
                                selected = cfg.gradientStart,
                                onPick = { c -> ConfigStore.edit { it.copy(gradientStart = c) } },
                                theme = theme
                            )
                            IOSRowDivider(theme, 0.dp)
                            IOSColorPicker(
                                colors = BgPalette,
                                selected = cfg.gradientEnd,
                                onPick = { c -> ConfigStore.edit { it.copy(gradientEnd = c) } },
                                theme = theme
                            )
                            IOSIntSliderRow("渐变角度", cfg.gradientAngle, 0..360, { v ->
                                ConfigStore.edit { it.copy(gradientAngle = v) }
                            }, theme, "°")
                        }

                        BackgroundMode.IMAGE -> {
                            IOSRowDivider(theme)
                            IOSRow(
                                title = "选择图片",
                                subtitle = if (cfg.backgroundImageUri.isBlank()) "未选择" else "已选择",
                                theme = theme,
                                showChevron = true,
                                onClick = { pickImage.launch(arrayOf("image/*")) }
                            )
                        }

                        BackgroundMode.WALLPAPER -> Unit
                    }
                    if (cfg.backgroundMode == BackgroundMode.WALLPAPER ||
                        cfg.backgroundMode == BackgroundMode.IMAGE
                    ) {
                        IOSRowDivider(theme)
                        IOSSliderRow(
                            title = "壁纸模糊",
                            value = cfg.wallpaperBlur,
                            onValueChange = { v -> ConfigStore.edit { it.copy(wallpaperBlur = v) } },
                            valueText = "${cfg.wallpaperBlur.toInt()}dp",
                            theme = theme,
                            valueRange = 0f..40f
                        )
                    }
                    IOSRowDivider(theme)
                    IOSSliderRow(
                        title = "暗化程度",
                        value = cfg.backgroundDim,
                        onValueChange = { v -> ConfigStore.edit { it.copy(backgroundDim = v) } },
                        valueText = "${(cfg.backgroundDim * 100).toInt()}%",
                        theme = theme,
                        valueRange = 0f..0.85f
                    )
                }
            }
            item { IOSSectionFooter("壁纸模糊需要 Android 12 及以上系统", theme) }

            // ================= 时钟 =================
            item { IOSSectionHeader("时钟", theme) }
            item {
                IOSCard(theme) {
                    IOSSwitchRow(
                        title = "显示时钟",
                        checked = cfg.showClock,
                        theme = theme,
                        onCheckedChange = { v -> ConfigStore.edit { it.copy(showClock = v) } }
                    )
                    if (cfg.showClock) {
                        IOSRowDivider(theme)
                        IOSIntSliderRow("字号", cfg.clockSize, 28..96, { v ->
                            ConfigStore.edit { it.copy(clockSize = v) }
                        }, theme, "sp")
                        IOSRowDivider(theme)
                        IOSSwitchRow(
                            title = "显示秒",
                            checked = cfg.clockShowSeconds,
                            theme = theme,
                            onCheckedChange = { v -> ConfigStore.edit { it.copy(clockShowSeconds = v) } }
                        )
                        IOSRowDivider(theme)
                        IOSSwitchRow(
                            title = "显示日期",
                            checked = cfg.clockShowDate,
                            theme = theme,
                            onCheckedChange = { v -> ConfigStore.edit { it.copy(clockShowDate = v) } }
                        )
                        IOSRowDivider(theme)
                        IOSTextField(
                            title = "自定义文字",
                            value = cfg.clockCustomText,
                            onValueChange = { v -> ConfigStore.edit { it.copy(clockCustomText = v) } },
                            theme = theme,
                            placeholder = "可留空"
                        )
                    }
                }
            }

            // ================= 打开动画 =================
            item { IOSSectionHeader("打开应用动画", theme) }
            item {
                IOSCard(theme) {
                    IOSSwitchRow(
                        title = "系统图标展开",
                        subtitle = "从图标位置真实展开，iPhone 式过渡",
                        checked = cfg.launchSystemTransition,
                        theme = theme,
                        onCheckedChange = { v -> ConfigStore.edit { it.copy(launchSystemTransition = v) } }
                    )
                    IOSRowDivider(theme, 0.dp)
                    IOSSegmented(
                        options = LaunchAnimType.entries.toList(),
                        selected = cfg.launchAnim,
                        labelOf = { it.label },
                        onSelect = { a -> ConfigStore.edit { it.copy(launchAnim = a) } },
                        theme = theme,
                        modifier = Modifier.padding(12.dp),
                        maxPerRow = 4
                    )
                    if (cfg.launchAnim != LaunchAnimType.NONE) {
                        IOSRowDivider(theme)
                        IOSIntSliderRow("时长", cfg.launchDuration, 80..700, { v ->
                            ConfigStore.edit { it.copy(launchDuration = v) }
                        }, theme, "ms")
                        IOSRowDivider(theme, 0.dp)
                        IOSSegmented(
                            options = EasingType.entries.toList(),
                            selected = cfg.launchEasing,
                            labelOf = { it.label },
                            onSelect = { e -> ConfigStore.edit { it.copy(launchEasing = e) } },
                            theme = theme,
                            modifier = Modifier.padding(12.dp),
                            maxPerRow = 5
                        )
                        IOSRowDivider(theme)
                        IOSSwitchRow(
                            title = "以点击图标为原点",
                            subtitle = "收拢类动画从图标位置开始",
                            checked = cfg.launchFocusFromIcon,
                            theme = theme,
                            onCheckedChange = { v -> ConfigStore.edit { it.copy(launchFocusFromIcon = v) } }
                        )
                    }
                }
            }
            item {
                IOSSectionFooter(
                    "「系统图标展开」开启时由系统执行真实窗口过渡；下方动画是桌面自身的收缩，两者并行",
                    theme
                )
            }

            // ================= 回到桌面动画 =================
            item { IOSSectionHeader("退出应用 / 回到桌面", theme) }
            item {
                IOSCard(theme) {
                    IOSSegmented(
                        options = EnterAnimType.entries.toList(),
                        selected = cfg.enterAnim,
                        labelOf = { it.label },
                        onSelect = { a -> ConfigStore.edit { it.copy(enterAnim = a) } },
                        theme = theme,
                        modifier = Modifier.padding(12.dp),
                        maxPerRow = 4
                    )
                    if (cfg.enterAnim != EnterAnimType.NONE) {
                        IOSRowDivider(theme)
                        IOSIntSliderRow("时长", cfg.enterDuration, 80..900, { v ->
                            ConfigStore.edit { it.copy(enterDuration = v) }
                        }, theme, "ms")
                        IOSRowDivider(theme, 0.dp)
                        IOSSegmented(
                            options = EasingType.entries.toList(),
                            selected = cfg.enterEasing,
                            labelOf = { it.label },
                            onSelect = { e -> ConfigStore.edit { it.copy(enterEasing = e) } },
                            theme = theme,
                            modifier = Modifier.padding(12.dp),
                            maxPerRow = 5
                        )
                    }
                }
            }

            // ================= 逐图标入场 =================
            item { IOSSectionHeader("图标逐个入场", theme) }
            item {
                IOSCard(theme) {
                    IOSSwitchRow(
                        title = "启用逐个入场",
                        subtitle = "进入桌面时图标按顺序浮现",
                        checked = cfg.introAnimEnabled,
                        theme = theme,
                        onCheckedChange = { v -> ConfigStore.edit { it.copy(introAnimEnabled = v) } }
                    )
                    if (cfg.introAnimEnabled) {
                        IOSRowDivider(theme)
                        IOSIntSliderRow("单个时长", cfg.introDuration, 100..900, { v ->
                            ConfigStore.edit { it.copy(introDuration = v) }
                        }, theme, "ms")
                        IOSRowDivider(theme)
                        IOSIntSliderRow("间隔延迟", cfg.introStagger, 0..150, { v ->
                            ConfigStore.edit { it.copy(introStagger = v) }
                        }, theme, "ms")
                        IOSRowDivider(theme)
                        IOSSwitchRow(
                            title = "从下方升起",
                            subtitle = "关闭则从上方落下",
                            checked = cfg.introFromBottom,
                            theme = theme,
                            onCheckedChange = { v -> ConfigStore.edit { it.copy(introFromBottom = v) } }
                        )
                    }
                }
            }

            // ================= 主题 =================
            item { IOSSectionHeader("主题与状态栏", theme) }
            item {
                IOSCard(theme) {
                    IOSColorPicker(
                        colors = AccentPalette,
                        selected = cfg.accentColor,
                        onPick = { c -> ConfigStore.edit { it.copy(accentColor = c) } },
                        theme = theme
                    )
                    IOSRowDivider(theme)
                    IOSSwitchRow(
                        title = "显示状态栏",
                        checked = cfg.statusBarVisible,
                        theme = theme,
                        onCheckedChange = { v -> ConfigStore.edit { it.copy(statusBarVisible = v) } }
                    )
                    IOSRowDivider(theme)
                    IOSSwitchRow(
                        title = "显示页面指示点",
                        checked = cfg.showPageIndicator,
                        theme = theme,
                        onCheckedChange = { v -> ConfigStore.edit { it.copy(showPageIndicator = v) } }
                    )
                }
            }

            // ================= 排序 =================
            item { IOSSectionHeader("应用排序", theme) }
            item {
                IOSCard(theme) {
                    IOSSegmented(
                        options = SortMode.entries.toList(),
                        selected = cfg.sortMode,
                        labelOf = { it.label },
                        onSelect = { m -> ConfigStore.edit { it.copy(sortMode = m) } },
                        theme = theme,
                        modifier = Modifier.padding(12.dp),
                        maxPerRow = 2
                    )
                }
            }

            // ================= 其他 =================
            item { IOSSectionHeader("其他", theme) }
            item {
                IOSCard(theme) {
                    IOSRow(
                        title = "恢复默认设置",
                        theme = theme,
                        onClick = { ConfigStore.reset() }
                    ) {
                        Text("重置", color = IOS.SystemRed, fontSize = IOS.BodySize)
                    }
                }
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

/** 开关行（标题 + 副标题 + 右侧 iOS 开关） */
@Composable
private fun IOSSwitchRow(
    title: String,
    checked: Boolean,
    theme: IOSTheme,
    onCheckedChange: (Boolean) -> Unit,
    subtitle: String? = null
) {
    IOSRow(
        title = title,
        subtitle = subtitle,
        theme = theme,
        trailing = {
            IOSSwitch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                theme = theme
            )
        }
    )
}