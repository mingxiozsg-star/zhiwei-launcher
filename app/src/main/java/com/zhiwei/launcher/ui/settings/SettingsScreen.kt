package com.zhiwei.launcher.ui.settings

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.clickable
import com.zhiwei.launcher.data.BackgroundMode
import com.zhiwei.launcher.data.ConfigStore
import com.zhiwei.launcher.data.EasingType
import com.zhiwei.launcher.data.EnterAnimType
import com.zhiwei.launcher.data.GlassStyle
import com.zhiwei.launcher.data.IconShape
import com.zhiwei.launcher.data.LabelWeight
import com.zhiwei.launcher.data.LaunchAnimType
import com.zhiwei.launcher.data.SortMode

@Composable
fun SettingsScreen(onBack: () -> Unit) {
    val cfg by ConfigStore.config.collectAsState()
    val context = LocalContext.current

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

    Column(
        Modifier
            .fillMaxSize()
            .background(SettingsColors.Bg)
    ) {
        SettingsTopBar(title = "桌面设置", onBack = onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 40.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // ---------------- 布局 ----------------
            item { SectionTitle("布局与网格") }
            item {
                SettingsCard {
                    IntSliderRow("列数", cfg.columns, 3..7, { v ->
                        ConfigStore.edit { it.copy(columns = v) }
                    })
                    IntSliderRow("行数", cfg.rows, 3..7, { v ->
                        ConfigStore.edit { it.copy(rows = v) }
                    })
                    IntSliderRow("水平间距", cfg.horizontalGap, 0..32, { v ->
                        ConfigStore.edit { it.copy(horizontalGap = v) }
                    }, "dp")
                    IntSliderRow("垂直间距", cfg.verticalGap, 0..48, { v ->
                        ConfigStore.edit { it.copy(verticalGap = v) }
                    }, "dp")
                    IntSliderRow("页面左右边距", cfg.pageHorizontalPadding, 0..40, { v ->
                        ConfigStore.edit { it.copy(pageHorizontalPadding = v) }
                    }, "dp")
                }
            }

            // ---------------- 图标 ----------------
            item { SectionTitle("图标外观") }
            item {
                SettingsCard {
                    IntSliderRow("图标大小", cfg.iconSize, 36..88, { v ->
                        ConfigStore.edit { it.copy(iconSize = v) }
                    }, "dp")
                    OptionGroup(
                        title = "图标形状",
                        options = IconShape.entries.toList(),
                        selected = cfg.iconShape,
                        labelOf = { it.label },
                        onSelect = { s -> ConfigStore.edit { it.copy(iconShape = s) } }
                    )
                    if (cfg.iconShape == IconShape.ROUNDED) {
                        IntSliderRow("圆角比例", cfg.iconCornerPercent, 0..50, { v ->
                            ConfigStore.edit { it.copy(iconCornerPercent = v) }
                        }, "%")
                    }
                    IntSliderRow("图标内边距", cfg.iconPadding, 0..16, { v ->
                        ConfigStore.edit { it.copy(iconPadding = v) }
                    }, "dp")
                    SwitchRow(
                        title = "图标着色",
                        subtitle = "把图标统一染成指定颜色",
                        checked = cfg.iconTintEnabled,
                        onCheckedChange = { v -> ConfigStore.edit { it.copy(iconTintEnabled = v) } }
                    )
                    if (cfg.iconTintEnabled) {
                        ColorRow(
                            title = "着色颜色",
                            color = cfg.iconTintColor,
                            palette = CommonPalette,
                            onPick = { c -> ConfigStore.edit { it.copy(iconTintColor = c) } }
                        )
                    }
                    SliderRow(
                        title = "按压缩放",
                        value = cfg.iconPressScale,
                        range = 0.6f..1f,
                        valueText = "${(cfg.iconPressScale * 100).toInt()}%",
                        onValueChange = { v -> ConfigStore.edit { it.copy(iconPressScale = v) } }
                    )
                    SwitchRow(
                        title = "点击振动",
                        checked = cfg.iconHaptic,
                        onCheckedChange = { v -> ConfigStore.edit { it.copy(iconHaptic = v) } }
                    )
                }
            }

            // ---------------- 文字标签 ----------------
            item { SectionTitle("名称标签") }
            item {
                SettingsCard {
                    SwitchRow(
                        title = "显示名称",
                        checked = cfg.showLabel,
                        onCheckedChange = { v -> ConfigStore.edit { it.copy(showLabel = v) } }
                    )
                    if (cfg.showLabel) {
                        IntSliderRow("字号", cfg.labelSize, 8..18, { v ->
                            ConfigStore.edit { it.copy(labelSize = v) }
                        }, "sp")
                        IntSliderRow("最多行数", cfg.labelMaxLines, 1..3, { v ->
                            ConfigStore.edit { it.copy(labelMaxLines = v) }
                        })
                        OptionGroup(
                            title = "字重",
                            options = LabelWeight.entries.toList(),
                            selected = cfg.labelWeight,
                            labelOf = { it.label },
                            onSelect = { w -> ConfigStore.edit { it.copy(labelWeight = w) } }
                        )
                    }
                }
            }

            // ---------------- 停靠栏 ----------------
            item { SectionTitle("底部停靠栏") }
            item {
                SettingsCard {
                    SwitchRow(
                        title = "启用停靠栏",
                        checked = cfg.dockEnabled,
                        onCheckedChange = { v -> ConfigStore.edit { it.copy(dockEnabled = v) } }
                    )
                    if (cfg.dockEnabled) {
                        IntSliderRow("图标数量", cfg.dockCount, 2..6, { v ->
                            ConfigStore.edit { it.copy(dockCount = v) }
                        })
                        IntSliderRow("高度", cfg.dockHeight, 60..120, { v ->
                            ConfigStore.edit { it.copy(dockHeight = v) }
                        }, "dp")
                        IntSliderRow("圆角", cfg.dockCornerPercent, 0..50, { v ->
                            ConfigStore.edit { it.copy(dockCornerPercent = v) }
                        }, "%")
                        OptionGroup(
                            title = "玻璃材质",
                            options = GlassStyle.entries.toList(),
                            selected = cfg.dockGlass,
                            labelOf = { it.label },
                            onSelect = { g -> ConfigStore.edit { it.copy(dockGlass = g) } }
                        )
                    }
                }
            }

            // ---------------- 背景 ----------------
            item { SectionTitle("背景") }
            item {
                SettingsCard {
                    OptionGroup(
                        title = "背景模式",
                        options = BackgroundMode.entries.toList(),
                        selected = cfg.backgroundMode,
                        labelOf = { it.label },
                        onSelect = { m -> ConfigStore.edit { it.copy(backgroundMode = m) } }
                    )
                    when (cfg.backgroundMode) {
                        BackgroundMode.COLOR -> ColorRow(
                            title = "背景色",
                            color = cfg.solidColor,
                            palette = DarkPalette,
                            onPick = { c -> ConfigStore.edit { it.copy(solidColor = c) } }
                        )

                        BackgroundMode.GRADIENT -> {
                            ColorRow(
                                title = "渐变起始色",
                                color = cfg.gradientStart,
                                palette = DarkPalette,
                                onPick = { c -> ConfigStore.edit { it.copy(gradientStart = c) } }
                            )
                            ColorRow(
                                title = "渐变结束色",
                                color = cfg.gradientEnd,
                                palette = DarkPalette,
                                onPick = { c -> ConfigStore.edit { it.copy(gradientEnd = c) } }
                            )
                            IntSliderRow("渐变角度", cfg.gradientAngle, 0..360, { v ->
                                ConfigStore.edit { it.copy(gradientAngle = v) }
                            }, "°")
                        }

                        BackgroundMode.IMAGE -> {
                            SettingRow(
                                title = "选择图片",
                                subtitle = if (cfg.backgroundImageUri.isBlank()) "未选择" else "已选择",
                                onClick = { pickImage.launch(arrayOf("image/*")) }
                            ) {
                                Text("选择", color = SettingsColors.Primary, fontSize = 14.sp)
                            }
                        }

                        else -> Unit
                    }
                    if (cfg.backgroundMode == BackgroundMode.WALLPAPER ||
                        cfg.backgroundMode == BackgroundMode.IMAGE
                    ) {
                        SliderRow(
                            title = "壁纸模糊",
                            value = cfg.wallpaperBlur,
                            range = 0f..40f,
                            valueText = "${cfg.wallpaperBlur.toInt()}dp",
                            onValueChange = { v -> ConfigStore.edit { it.copy(wallpaperBlur = v) } }
                        )
                    }
                    SliderRow(
                        title = "暗化程度",
                        value = cfg.backgroundDim,
                        range = 0f..0.85f,
                        valueText = "${(cfg.backgroundDim * 100).toInt()}%",
                        onValueChange = { v -> ConfigStore.edit { it.copy(backgroundDim = v) } }
                    )
                }
            }

            // ---------------- 时钟 ----------------
            item { SectionTitle("时钟") }
            item {
                SettingsCard {
                    SwitchRow(
                        title = "显示时钟",
                        checked = cfg.showClock,
                        onCheckedChange = { v -> ConfigStore.edit { it.copy(showClock = v) } }
                    )
                    if (cfg.showClock) {
                        IntSliderRow("字号", cfg.clockSize, 28..96, { v ->
                            ConfigStore.edit { it.copy(clockSize = v) }
                        }, "sp")
                        SwitchRow(
                            title = "显示秒",
                            checked = cfg.clockShowSeconds,
                            onCheckedChange = { v -> ConfigStore.edit { it.copy(clockShowSeconds = v) } }
                        )
                        SwitchRow(
                            title = "显示日期",
                            checked = cfg.clockShowDate,
                            onCheckedChange = { v -> ConfigStore.edit { it.copy(clockShowDate = v) } }
                        )
                        TextInputRow(
                            title = "自定义文字",
                            value = cfg.clockCustomText,
                            placeholder = "显示在日期下方，可留空",
                            onValueChange = { v -> ConfigStore.edit { it.copy(clockCustomText = v) } }
                        )
                    }
                }
            }

            // ---------------- 打开动画 ----------------
            item { SectionTitle("打开应用动画") }
            item {
                SettingsCard {
                    OptionGroup(
                        title = "动画类型",
                        options = LaunchAnimType.entries.toList(),
                        selected = cfg.launchAnim,
                        labelOf = { it.label },
                        onSelect = { a -> ConfigStore.edit { it.copy(launchAnim = a) } }
                    )
                    if (cfg.launchAnim != LaunchAnimType.NONE) {
                        IntSliderRow("时长", cfg.launchDuration, 80..700, { v ->
                            ConfigStore.edit { it.copy(launchDuration = v) }
                        }, "ms")
                        OptionGroup(
                            title = "缓动曲线",
                            options = EasingType.entries.toList(),
                            selected = cfg.launchEasing,
                            labelOf = { it.label },
                            onSelect = { e -> ConfigStore.edit { it.copy(launchEasing = e) } }
                        )
                        SwitchRow(
                            title = "以点击图标为原点",
                            subtitle = "收拢类动画从图标位置开始",
                            checked = cfg.launchFocusFromIcon,
                            onCheckedChange = { v -> ConfigStore.edit { it.copy(launchFocusFromIcon = v) } }
                        )
                    }
                }
            }

            // ---------------- 回到桌面动画 ----------------
            item { SectionTitle("退出应用 / 回到桌面动画") }
            item {
                SettingsCard {
                    OptionGroup(
                        title = "动画类型",
                        options = EnterAnimType.entries.toList(),
                        selected = cfg.enterAnim,
                        labelOf = { it.label },
                        onSelect = { a -> ConfigStore.edit { it.copy(enterAnim = a) } }
                    )
                    if (cfg.enterAnim != EnterAnimType.NONE) {
                        IntSliderRow("时长", cfg.enterDuration, 80..900, { v ->
                            ConfigStore.edit { it.copy(enterDuration = v) }
                        }, "ms")
                        OptionGroup(
                            title = "缓动曲线",
                            options = EasingType.entries.toList(),
                            selected = cfg.enterEasing,
                            labelOf = { it.label },
                            onSelect = { e -> ConfigStore.edit { it.copy(enterEasing = e) } }
                        )
                    }
                }
            }

            // ---------------- 逐图标入场 ----------------
            item { SectionTitle("图标逐个入场") }
            item {
                SettingsCard {
                    SwitchRow(
                        title = "启用逐个入场",
                        subtitle = "进入桌面时图标按顺序浮现",
                        checked = cfg.introAnimEnabled,
                        onCheckedChange = { v -> ConfigStore.edit { it.copy(introAnimEnabled = v) } }
                    )
                    if (cfg.introAnimEnabled) {
                        IntSliderRow("单个时长", cfg.introDuration, 100..900, { v ->
                            ConfigStore.edit { it.copy(introDuration = v) }
                        }, "ms")
                        IntSliderRow("间隔延迟", cfg.introStagger, 0..150, { v ->
                            ConfigStore.edit { it.copy(introStagger = v) }
                        }, "ms")
                        SwitchRow(
                            title = "从下方升起",
                            subtitle = "关闭则从上方落下",
                            checked = cfg.introFromBottom,
                            onCheckedChange = { v -> ConfigStore.edit { it.copy(introFromBottom = v) } }
                        )
                    }
                }
            }

            // ---------------- 主题 ----------------
            item { SectionTitle("主题与状态栏") }
            item {
                SettingsCard {
                    ColorRow(
                        title = "主题强调色",
                        color = cfg.accentColor,
                        palette = CommonPalette,
                        onPick = { c -> ConfigStore.edit { it.copy(accentColor = c) } }
                    )
                    SwitchRow(
                        title = "显示状态栏",
                        checked = cfg.statusBarVisible,
                        onCheckedChange = { v -> ConfigStore.edit { it.copy(statusBarVisible = v) } }
                    )
                    SwitchRow(
                        title = "显示页面指示器",
                        checked = cfg.showPageIndicator,
                        onCheckedChange = { v -> ConfigStore.edit { it.copy(showPageIndicator = v) } }
                    )
                }
            }

            // ---------------- 排序 ----------------
            item { SectionTitle("应用排序") }
            item {
                SettingsCard {
                    OptionGroup(
                        title = "排序方式",
                        options = SortMode.entries.toList(),
                        selected = cfg.sortMode,
                        labelOf = { it.label },
                        onSelect = { m -> ConfigStore.edit { it.copy(sortMode = m) } }
                    )
                }
            }

            // ---------------- 重置 ----------------
            item { SectionTitle("其他") }
            item {
                SettingsCard {
                    SettingRow(
                        title = "恢复默认设置",
                        subtitle = "所有外观与动画参数将重置",
                        onClick = { ConfigStore.reset() }
                    ) {
                        Text("重置", color = SettingsColors.Primary, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

/** 顶部栏 */
@Composable
private fun SettingsTopBar(title: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable { onBack() },
            contentAlignment = Alignment.Center
        ) {
            Text("‹", color = SettingsColors.Text, fontSize = 26.sp, fontWeight = FontWeight.Light)
        }
        Text(
            title,
            color = SettingsColors.Text,
            fontSize = 19.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(start = 4.dp)
        )
    }
}