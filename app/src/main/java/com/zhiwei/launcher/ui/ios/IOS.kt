package com.zhiwei.launcher.ui.ios

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * iOS 风格设计令牌。
 * 数值对照 iOS Human Interface Guidelines：
 * 分组卡片圆角 10，行高 44，分组间距 35，图标 29x29。
 */
object IOS {
    // ---------- 底色 ----------
    /** 浅色模式页面底（iOS systemGroupedBackground） */
    val LightBg = Color(0xFFF2F2F7)
    /** 浅色模式卡片（iOS secondarySystemGroupedBackground） */
    val LightCard = Color(0xFFFFFFFF)
    /** 深色模式页面底 */
    val DarkBg = Color(0xFF000000)
    /** 深色模式卡片（grouped 卡片，略高于黑） */
    val DarkCard = Color(0xFF1C1C1E)
    /** 深色模式分组底 */
    val DarkGroupedBg = Color(0xFF000000)

    // ---------- 文字 ----------
    val LabelLight = Color(0xFF000000)
    val SecondaryLight = Color(0xFF8A8A8E)
    val TertiaryLight = Color(0xFFC7C7CC)
    val LabelDark = Color(0xFFFFFFFF)
    val SecondaryDark = Color(0xFF98989F)
    val TertiaryDark = Color(0xFF48484A)

    // ---------- 分隔线 ----------
    /** iOS 分隔线并不延伸到左边缘，起始于文字左侧 */
    val SeparatorLight = Color(0xFFC6C6C8)
    val SeparatorDark = Color(0xFF38383A)

    // ---------- 强调色 ----------
    /** iOS 系统蓝 */
    val SystemBlue = Color(0xFF007AFF)
    val SystemGreen = Color(0xFF34C759)
    val SystemRed = Color(0xFFFF3B30)
    val SystemOrange = Color(0xFFFF9500)
    val SystemGray = Color(0xFF8E8E93)

    // ---------- 尺寸 ----------
    /** 分组卡片圆角 */
    val CardRadius = 10.dp
    /** 分组之间（含标题）的间距 */
    val SectionSpacing = 32.dp
    /** 分组标题左右缩进 */
    val SectionHeaderInset = 32.dp
    /** 行内容左右内边距 */
    val RowHorizontal = 16.dp
    /** 普通行最小高度 */
    val RowMinHeight = 44.dp
    /** iOS 设置图标尺寸 */
    val SymbolSize = 29.dp
    /** 分组卡片左右距屏边 */
    val ScreenInset = 16.dp

    // ---------- 字号 ----------
    val BodySize = 17.sp
    val SecondarySize = 13.sp
    val HeaderSize = 13.sp
    val ValueSize = 17.sp
}

/**
 * iOS 分组卡片内相邻两行之间的分隔线。
 * 起始于左侧 inset，不铺满整行 —— iOS 的特征细节。
 */
object IOSDivider {
    val Inset = 16.dp
}
