package com.zhiwei.launcher.data

/** 图标形状 */
enum class IconShape(val label: String) {
    ORIGINAL("原始形状"),
    ROUNDED("圆角矩形"),
    CIRCLE("圆形"),
    SQUARE("正方形"),
    IRREGULAR("超椭圆")
}

/** 背景模式 */
enum class BackgroundMode(val label: String) {
    COLOR("纯色"),
    GRADIENT("渐变色"),
    WALLPAPER("系统壁纸"),
    IMAGE("自定义图片")
}

/** 打开应用动画（桌面收缩方向） */
enum class LaunchAnimType(val label: String) {
    NONE("无动画"),
    ZOOM_OUT("缩放淡出"),
    FADE_OUT("纯淡出"),
    DROP("下坠收缩"),
    ZOOM_BLUR("放大模糊"),
    SPIN_OUT("旋转飞出"),
    SLIDE_UP("上滑消失"),
    COLLAPSE("向图标收拢")
}

/** 退出应用 / 回到桌面动画（桌面入场方向） */
enum class EnterAnimType(val label: String) {
    NONE("无动画"),
    ZOOM_IN("缩放浮现"),
    FADE_IN("纯淡入"),
    RISE("自下上浮"),
    SPRING("弹性回弹"),
    ZOOM_BLUR("模糊聚焦"),
    FALL_DOWN("自上落下")
}

/** 缓动曲线 */
enum class EasingType(val label: String) {
    STANDARD("标准减速"),
    EMPHASIZED("强调曲线"),
    OVERSHOOT("回弹超调"),
    ANTICIPATE("蓄力回抽"),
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
 * 新增字段请同时更新 [ConfigStore] 的读写与 [LauncherConfig.DEFAULT] 注释。
 */
data class LauncherConfig(
    // ---------- 网格布局 ----------
    val columns: Int = 4,
    val rows: Int = 5,
    val horizontalGap: Int = 8,      // dp
    val verticalGap: Int = 12,       // dp
    val pageHorizontalPadding: Int = 16, // dp

    // ---------- 图标 ----------
    val iconSize: Int = 56,          // dp
    val iconShape: IconShape = IconShape.ROUNDED,
    val iconCornerPercent: Int = 30, // 0..50，仅 ROUNDED 生效
    val iconPadding: Int = 4,        // dp，图标内容内缩
    val showLabel: Boolean = true,
    val labelSize: Int = 12,         // sp
    val labelWeight: LabelWeight = LabelWeight.MEDIUM,
    val labelMaxLines: Int = 1,
    val iconPressScale: Float = 0.88f,
    val iconHaptic: Boolean = true,

    // ---------- 停靠栏 ----------
    val dockEnabled: Boolean = true,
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
