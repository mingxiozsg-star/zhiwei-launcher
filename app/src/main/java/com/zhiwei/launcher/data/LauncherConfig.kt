package com.zhiwei.launcher.data

/** 图标形状 */
enum class IconShape(val label: String) {
    ORIGINAL("原始"),
    ROUNDED("圆角"),
    CIRCLE("圆形"),
    SQUARE("方形"),
    IRREGULAR("超椭圆")
}

/** 背景模式 */
enum class BackgroundMode(val label: String) {
    COLOR("纯色"),
    GRADIENT("渐变"),
    WALLPAPER("系统壁纸"),
    IMAGE("自定义")
}

/** 打开应用动画（桌面收缩方向） */
enum class LaunchAnimType(val label: String) {
    NONE("无"),
    ZOOM_OUT("缩放"),
    FADE_OUT("淡出"),
    DROP("下坠"),
    ZOOM_BLUR("模糊"),
    SPIN_OUT("旋转"),
    SLIDE_UP("上滑"),
    COLLAPSE("收拢")
}

/** 退出应用 / 回到桌面动画（桌面入场方向） */
enum class EnterAnimType(val label: String) {
    NONE("无"),
    ZOOM_IN("缩放"),
    FADE_IN("淡入"),
    RISE("上浮"),
    SPRING("回弹"),
    ZOOM_BLUR("模糊"),
    FALL_DOWN("下落")
}

/** 缓动曲线 */
enum class EasingType(val label: String) {
    STANDARD("标准"),
    EMPHASIZED("强调"),
    OVERSHOOT("超调"),
    ANTICIPATE("蓄力"),
    LINEAR("线性")
}

/** 排序方式 */
enum class SortMode(val label: String) {
    NAME("按名称"),
    INSTALL_TIME("按安装时间")
}

/** 卡片/控件材质 */
enum class GlassStyle(val label: String) {
    NONE("无"),
    LIGHT("轻玻璃"),
    HEAVY("重玻璃")
}

/** 标签字体粗细 */
enum class LabelWeight(val label: String) {
    LIGHT("细体"),
    NORMAL("常规"),
    MEDIUM("中等"),
    BOLD("加粗")
}

/**
 * 桌面全部可自定义项。
 * 新增字段请同时更新 [ConfigStore] 的读写。
 *
 * 默认值按 iOS 桌面取向设定：4 列 × 6 行全平铺、超椭圆图标、无 Dock 玻璃底。
 */
data class LauncherConfig(
    // ---------- 网格布局 ----------
    val columns: Int = 4,
    val rows: Int = 6,
    val horizontalGap: Int = 8,      // dp
    val verticalGap: Int = 10,       // dp
    val pageHorizontalPadding: Int = 20, // dp

    // ---------- 图标 ----------
    val iconSize: Int = 60,          // dp
    val iconShape: IconShape = IconShape.IRREGULAR,
    val iconCornerPercent: Int = 30, // 0..50，仅 ROUNDED 生效
    val iconPadding: Int = 4,        // dp，图标内容内缩
    val iconShadow: Boolean = true,  // iOS 图标轻微投影
    val showLabel: Boolean = true,
    val labelSize: Int = 11,         // sp
    val labelWeight: LabelWeight = LabelWeight.NORMAL,
    val labelMaxLines: Int = 1,
    val iconPressScale: Float = 0.90f,
    val iconHaptic: Boolean = true,

    // ---------- 停靠栏 ----------
    val dockEnabled: Boolean = true,
    /** Dock 中显示的图标（AppEntry.key 列表）。为空则自动取前 dockCount 个 */
    val dockPackages: List<String> = emptyList(),
    val dockCount: Int = 4,
    val dockHeight: Int = 84,        // dp
    val dockGlass: GlassStyle = GlassStyle.LIGHT,
    val dockCornerPercent: Int = 40,

    // ---------- 背景 ----------
    val backgroundMode: BackgroundMode = BackgroundMode.GRADIENT,
    val solidColor: Long = 0xFF0E0B14,
    val gradientStart: Long = 0xFF1B1026,
    val gradientEnd: Long = 0xFF0A0A12,
    val gradientAngle: Int = 135,    // 度
    val backgroundImageUri: String = "",
    val wallpaperBlur: Float = 0f,   // 0..40 dp
    val backgroundDim: Float = 0.25f, // 0..0.8 黑色遮罩强度

    // ---------- 主题 / 配色 ----------
    val accentColor: Long = 0xFFFF5FA2,
    val statusBarVisible: Boolean = true,
    val iconTintEnabled: Boolean = false,
    val iconTintColor: Long = 0xFFFFFFFF,
    val glassStyle: GlassStyle = GlassStyle.LIGHT,
    val cardAlpha: Float = 0.18f,    // 0..1

    // ---------- 时钟 ----------
    val showClock: Boolean = true,
    val clockSize: Int = 54,         // sp
    val clockShowSeconds: Boolean = false,
    val clockShowDate: Boolean = true,
    val clockCustomText: String = "",

    // ---------- 打开动画 ----------
    val launchAnim: LaunchAnimType = LaunchAnimType.ZOOM_OUT,
    val launchDuration: Int = 240,   // ms
    val launchEasing: EasingType = EasingType.EMPHASIZED,
    val launchFocusFromIcon: Boolean = true, // 以点击图标为缩放原点
    /** 使用系统级图标展开过渡（真·从图标展开，非桌面自演） */
    val launchSystemTransition: Boolean = true,

    // ---------- 退出 / 回到桌面动画 ----------
    val enterAnim: EnterAnimType = EnterAnimType.ZOOM_IN,
    val enterDuration: Int = 300,    // ms
    val enterEasing: EasingType = EasingType.EMPHASIZED,

    // ---------- 桌面首次进入动画 ----------
    val introAnimEnabled: Boolean = true,
    val introDuration: Int = 420,    // ms 每个图标
    val introStagger: Int = 45,      // ms 逐个延迟
    val introFromBottom: Boolean = true,

    // ---------- 排序 / 过滤 ----------
    val sortMode: SortMode = SortMode.NAME,
    val hiddenPackages: Set<String> = emptySet(),
    val hiddenAppsHash: Int = 0,     // 用于变更检测

    // ---------- 页面 ----------
    val showPageIndicator: Boolean = true,
    val pageIndicatorColor: Long = 0xFFFFFFFF
) {
    /** 每页能放的应用数量 */
    val perPage: Int get() = columns * rows
}