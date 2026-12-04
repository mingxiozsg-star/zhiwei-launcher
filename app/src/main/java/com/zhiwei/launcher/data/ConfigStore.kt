package com.zhiwei.launcher.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * 配置持久化 + 全局可观察状态。
 * 设置页改动 -> StateFlow 发射 -> 桌面立即重组，无需重启。
 */
object ConfigStore {

    private const val PREFS = "zhiwei_launcher_config"

    private lateinit var sp: SharedPreferences

    private val _config = MutableStateFlow(LauncherConfig())
    val config: StateFlow<LauncherConfig> = _config.asStateFlow()

    fun init(context: Context) {
        if (::sp.isInitialized) return
        sp = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        _config.value = read()
    }

    /** 从磁盘读取全部配置 */
    private fun read(): LauncherConfig {
        val d = LauncherConfig()
        return LauncherConfig(
            columns = sp.getInt("columns", d.columns),
            rows = sp.getInt("rows", d.rows),
            horizontalGap = sp.getInt("horizontalGap", d.horizontalGap),
            verticalGap = sp.getInt("verticalGap", d.verticalGap),
            pageHorizontalPadding = sp.getInt("pageHorizontalPadding", d.pageHorizontalPadding),

            iconSize = sp.getInt("iconSize", d.iconSize),
            iconShape = enumOf(sp.getString("iconShape", null), d.iconShape),
            iconCornerPercent = sp.getInt("iconCornerPercent", d.iconCornerPercent),
            iconPadding = sp.getInt("iconPadding", d.iconPadding),
            iconShadow = sp.getBoolean("iconShadow", d.iconShadow),
            showLabel = sp.getBoolean("showLabel", d.showLabel),
            labelSize = sp.getInt("labelSize", d.labelSize),
            labelWeight = enumOf(sp.getString("labelWeight", null), d.labelWeight),
            labelMaxLines = sp.getInt("labelMaxLines", d.labelMaxLines),
            iconPressScale = sp.getFloat("iconPressScale", d.iconPressScale),
            iconHaptic = sp.getBoolean("iconHaptic", d.iconHaptic),

            dockEnabled = sp.getBoolean("dockEnabled", d.dockEnabled),
            dockPackages = (sp.getString("dockPackages", null) ?: "")
                .split('\n').filter { it.isNotBlank() },
            dockCount = sp.getInt("dockCount", d.dockCount),
            dockHeight = sp.getInt("dockHeight", d.dockHeight),
            dockGlass = enumOf(sp.getString("dockGlass", null), d.dockGlass),
            dockCornerPercent = sp.getInt("dockCornerPercent", d.dockCornerPercent),

            backgroundMode = enumOf(sp.getString("backgroundMode", null), d.backgroundMode),
            solidColor = sp.getLong("solidColor", d.solidColor),
            gradientStart = sp.getLong("gradientStart", d.gradientStart),
            gradientEnd = sp.getLong("gradientEnd", d.gradientEnd),
            gradientAngle = sp.getInt("gradientAngle", d.gradientAngle),
            backgroundImageUri = sp.getString("backgroundImageUri", d.backgroundImageUri) ?: "",
            wallpaperBlur = sp.getFloat("wallpaperBlur", d.wallpaperBlur),
            backgroundDim = sp.getFloat("backgroundDim", d.backgroundDim),

            accentColor = sp.getLong("accentColor", d.accentColor),
            statusBarVisible = sp.getBoolean("statusBarVisible", d.statusBarVisible),
            iconTintEnabled = sp.getBoolean("iconTintEnabled", d.iconTintEnabled),
            iconTintColor = sp.getLong("iconTintColor", d.iconTintColor),
            glassStyle = enumOf(sp.getString("glassStyle", null), d.glassStyle),
            cardAlpha = sp.getFloat("cardAlpha", d.cardAlpha),

            showClock = sp.getBoolean("showClock", d.showClock),
            clockSize = sp.getInt("clockSize", d.clockSize),
            clockShowSeconds = sp.getBoolean("clockShowSeconds", d.clockShowSeconds),
            clockShowDate = sp.getBoolean("clockShowDate", d.clockShowDate),
            clockCustomText = sp.getString("clockCustomText", d.clockCustomText) ?: "",

            launchAnim = enumOf(sp.getString("launchAnim", null), d.launchAnim),
            launchDuration = sp.getInt("launchDuration", d.launchDuration),
            launchEasing = enumOf(sp.getString("launchEasing", null), d.launchEasing),
            launchFocusFromIcon = sp.getBoolean("launchFocusFromIcon", d.launchFocusFromIcon),
            launchSystemTransition = sp.getBoolean("launchSystemTransition", d.launchSystemTransition),

            enterAnim = enumOf(sp.getString("enterAnim", null), d.enterAnim),
            enterDuration = sp.getInt("enterDuration", d.enterDuration),
            enterEasing = enumOf(sp.getString("enterEasing", null), d.enterEasing),

            introAnimEnabled = sp.getBoolean("introAnimEnabled", d.introAnimEnabled),
            introDuration = sp.getInt("introDuration", d.introDuration),
            introStagger = sp.getInt("introStagger", d.introStagger),
            introFromBottom = sp.getBoolean("introFromBottom", d.introFromBottom),

            sortMode = enumOf(sp.getString("sortMode", null), d.sortMode),
            hiddenPackages = sp.getStringSet("hiddenPackages", d.hiddenPackages) ?: emptySet(),

            showPageIndicator = sp.getBoolean("showPageIndicator", d.showPageIndicator),
            pageIndicatorColor = sp.getLong("pageIndicatorColor", d.pageIndicatorColor)
        )
    }

    /** 全量写回 */
    fun update(new: LauncherConfig) {
        _config.value = new
        persist(new)
    }

    /** 局部修改，返回新配置 */
    fun edit(block: (LauncherConfig) -> LauncherConfig) {
        update(block(_config.value))
    }

    private fun persist(c: LauncherConfig) {
        sp.edit()
            .putInt("columns", c.columns)
            .putInt("rows", c.rows)
            .putInt("horizontalGap", c.horizontalGap)
            .putInt("verticalGap", c.verticalGap)
            .putInt("pageHorizontalPadding", c.pageHorizontalPadding)

            .putInt("iconSize", c.iconSize)
            .putString("iconShape", c.iconShape.name)
            .putInt("iconCornerPercent", c.iconCornerPercent)
            .putInt("iconPadding", c.iconPadding)
            .putBoolean("iconShadow", c.iconShadow)
            .putBoolean("showLabel", c.showLabel)
            .putInt("labelSize", c.labelSize)
            .putString("labelWeight", c.labelWeight.name)
            .putInt("labelMaxLines", c.labelMaxLines)
            .putFloat("iconPressScale", c.iconPressScale)
            .putBoolean("iconHaptic", c.iconHaptic)

            .putBoolean("dockEnabled", c.dockEnabled)
            .putString("dockPackages", c.dockPackages.joinToString("\n"))
            .putInt("dockCount", c.dockCount)
            .putInt("dockHeight", c.dockHeight)
            .putString("dockGlass", c.dockGlass.name)
            .putInt("dockCornerPercent", c.dockCornerPercent)

            .putString("backgroundMode", c.backgroundMode.name)
            .putLong("solidColor", c.solidColor)
            .putLong("gradientStart", c.gradientStart)
            .putLong("gradientEnd", c.gradientEnd)
            .putInt("gradientAngle", c.gradientAngle)
            .putString("backgroundImageUri", c.backgroundImageUri)
            .putFloat("wallpaperBlur", c.wallpaperBlur)
            .putFloat("backgroundDim", c.backgroundDim)

            .putLong("accentColor", c.accentColor)
            .putBoolean("statusBarVisible", c.statusBarVisible)
            .putBoolean("iconTintEnabled", c.iconTintEnabled)
            .putLong("iconTintColor", c.iconTintColor)
            .putString("glassStyle", c.glassStyle.name)
            .putFloat("cardAlpha", c.cardAlpha)

            .putBoolean("showClock", c.showClock)
            .putInt("clockSize", c.clockSize)
            .putBoolean("clockShowSeconds", c.clockShowSeconds)
            .putBoolean("clockShowDate", c.clockShowDate)
            .putString("clockCustomText", c.clockCustomText)

            .putString("launchAnim", c.launchAnim.name)
            .putInt("launchDuration", c.launchDuration)
            .putString("launchEasing", c.launchEasing.name)
            .putBoolean("launchFocusFromIcon", c.launchFocusFromIcon)
            .putBoolean("launchSystemTransition", c.launchSystemTransition)

            .putString("enterAnim", c.enterAnim.name)
            .putInt("enterDuration", c.enterDuration)
            .putString("enterEasing", c.enterEasing.name)

            .putBoolean("introAnimEnabled", c.introAnimEnabled)
            .putInt("introDuration", c.introDuration)
            .putInt("introStagger", c.introStagger)
            .putBoolean("introFromBottom", c.introFromBottom)

            .putString("sortMode", c.sortMode.name)
            .putStringSet("hiddenPackages", c.hiddenPackages)

            .putBoolean("showPageIndicator", c.showPageIndicator)
            .putLong("pageIndicatorColor", c.pageIndicatorColor)
            .apply()
    }

    /** 恢复默认 */
    fun reset() {
        sp.edit().clear().apply()
        _config.value = LauncherConfig()
    }

    private inline fun <reified T : Enum<T>> enumOf(name: String?, fallback: T): T =
        try {
            if (name == null) fallback else enumValueOf<T>(name)
        } catch (e: Exception) {
            fallback
        }
}
