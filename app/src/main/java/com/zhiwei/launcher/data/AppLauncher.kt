package com.zhiwei.launcher.data

import android.app.Activity
import android.app.ActivityOptions
import android.content.ComponentName
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Toast

/**
 * 应用启动器 —— 让目标应用**从图标位置真实展开**，而不是"桌面演一遍再跳转"。
 *
 * 原理：
 *  - [ActivityOptions.makeScaleUpAnimation] 会把"起始矩形"交给系统窗口管理器，
 *    由 SystemUI / WindowManager 在目标 Activity 窗口上加真正的 scale + alpha 过渡。
 *  - 起点坐标是**相对 source View** 的；把 source 设为 decorView，
 *    则 Compose 的 `positionInWindow()` 坐标可直接复用，无需换算。
 *  - 桌面自身的收缩动画必须与 `startActivity` **并行**，不能等它播完再启动。
 */
object AppLauncher {

    /** 构造启动 Intent */
    fun buildIntent(entry: AppEntry): Intent = Intent(Intent.ACTION_MAIN).apply {
        addCategory(Intent.CATEGORY_LAUNCHER)
        component = ComponentName(entry.packageName, entry.activityName)
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
    }

    /**
     * 启动应用（带图标展开过渡）。
     *
     * @param anchor Compose 里的任意已附着 View（通常是 LocalView），用于取 windowToken
     * @param left/top 图标相对**窗口**的左上角（px），即 `positionInWindow()`
     * @param width/height 图标的实际像素尺寸
     * @param enableScaleUp 是否启用系统级展开过渡
     */
    fun launch(
        context: Context,
        entry: AppEntry,
        anchor: View? = null,
        left: Int = 0,
        top: Int = 0,
        width: Int = 0,
        height: Int = 0,
        enableScaleUp: Boolean = true
    ): Boolean {
        val intent = buildIntent(entry)
        val source = resolveSourceView(context, anchor)

        val options: Bundle? = if (enableScaleUp && width > 0 && height > 0 && source != null) {
            try {
                // source 必须是已 attached、有 windowToken 的 View，否则 toBundle() 会抛 NPE。
                // 用 decorView 时，(left, top) 就是相对窗口的坐标 —— 与 positionInWindow 一致。
                ActivityOptions.makeScaleUpAnimation(
                    source,
                    left,
                    top,
                    width.coerceAtLeast(1),
                    height.coerceAtLeast(1)
                ).toBundle()
            } catch (_: Throwable) {
                null
            }
        } else {
            null
        }

        return try {
            if (options != null) {
                context.startActivity(intent, options)
            } else {
                context.startActivity(intent)
            }
            true
        } catch (_: Throwable) {
            // 主入口失败：退回启动器入口（有些应用只有 leanback / launcher 别名）
            try {
                context.startActivity(intent)
                true
            } catch (_: Throwable) {
                false
            }
        }
    }

    /** 找到可用的 source View：优先 decorView（坐标与 positionInWindow 对齐） */
    private fun resolveSourceView(context: Context, anchor: View?): View? {
        val activity = context.findActivity()
        val decor = activity?.window?.decorView
        if (decor != null && decor.windowToken != null) return decor
        if (anchor != null && anchor.windowToken != null) return anchor
        return null
    }

    private fun Context.findActivity(): Activity? {
        var ctx: Context? = this
        while (ctx is ContextWrapper) {
            if (ctx is Activity) return ctx
            ctx = ctx.baseContext
        }
        return null
    }

    /**
     * 本应用是否为当前默认桌面。
     * API 29+ 优先用 RoleManager（能正确反映用户的角色授予），否则退回 resolveActivity。
     */
    fun isDefaultLauncher(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= 29) {
            try {
                val rm = context.getSystemService(android.app.role.RoleManager::class.java)
                if (rm != null && rm.isRoleAvailable(android.app.role.RoleManager.ROLE_HOME)) {
                    return rm.isRoleHeld(android.app.role.RoleManager.ROLE_HOME)
                }
            } catch (_: Throwable) {
            }
        }
        return resolveHomePackage(context) == context.packageName
    }

    private fun resolveHomePackage(context: Context): String? {
        val home = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val res = try {
            if (Build.VERSION.SDK_INT >= 33) {
                context.packageManager.resolveActivity(
                    home,
                    android.content.pm.PackageManager.ResolveInfoFlags.of(0L)
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.resolveActivity(home, 0)
            }
        } catch (_: Throwable) {
            null
        }
        return res?.activityInfo?.packageName
    }

    /** 系统首页选择器（部分 ROM 会弹出"使用哪个桌面"，部分直接进设置） */
    fun showHomePicker(context: Context) {
        try {
            context.startActivity(
                Intent(Intent.ACTION_MAIN)
                    .addCategory(Intent.CATEGORY_HOME)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        } catch (_: Throwable) {
            requestDefaultLauncher(context)
        }
    }

    /**
     * 引导用户把本应用设为默认桌面。
     * 顺序：API 29+ 角色请求 → 各 ROM 默认应用设置页 → 首页选择器 → 文字提示。
     *
     * @param activity 非空且 API 29+ 时可用 RoleManager 直接弹系统授权框（最可靠）
     */
    fun requestDefaultLauncher(context: Context, activity: Activity? = null): Boolean {
        if (isDefaultLauncher(context)) return true

        // 1. API 29+：RoleManager 直接弹系统"是否设为默认桌面"，这是唯一真正可靠的入口
        if (Build.VERSION.SDK_INT >= 29 && activity != null) {
            try {
                val rm = activity.getSystemService(android.app.role.RoleManager::class.java)
                if (rm != null && rm.isRoleAvailable(android.app.role.RoleManager.ROLE_HOME)
                    && !rm.isRoleHeld(android.app.role.RoleManager.ROLE_HOME)
                ) {
                    val intent = rm.createRequestRoleIntent(android.app.role.RoleManager.ROLE_HOME)
                    activity.startActivityForResult(intent, REQUEST_HOME_ROLE)
                    return true
                }
            } catch (_: Throwable) {
            }
        }

        // 2. 各家 ROM 的"默认应用 / 主屏幕"设置页
        val candidates = buildList {
            if (Build.VERSION.SDK_INT >= 29) {
                add(Intent(android.provider.Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS))
            }
            add(Intent("android.settings.HOME_SETTINGS"))
            add(Intent(android.provider.Settings.ACTION_HOME_SETTINGS))
            add(Intent(android.provider.Settings.ACTION_SETTINGS))
        }
        for (i in candidates) {
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            val ok = try {
                context.packageManager.resolveActivity(i, 0) != null
            } catch (_: Throwable) {
                false
            }
            if (ok) {
                try {
                    context.startActivity(i)
                    return true
                } catch (_: Throwable) {
                }
            }
        }

        // 3. 兜底：触发系统首页选择器
        try {
            context.startActivity(
                Intent(Intent.ACTION_MAIN)
                    .addCategory(Intent.CATEGORY_HOME)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
            return true
        } catch (_: Throwable) {
        }

        Toast.makeText(
            context,
            "请到 设置 → 应用 → 默认应用 → 桌面 中选择「知微桌面」",
            Toast.LENGTH_LONG
        ).show()
        return false
    }

    const val REQUEST_HOME_ROLE = 4101

    /** 打开本应用的系统详情页（用于权限/默认应用引导） */
    fun openAppSettings(context: Context) {
        try {
            context.startActivity(
                Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                    .setData(android.net.Uri.parse("package:${context.packageName}"))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        } catch (_: Throwable) {
            Toast.makeText(context, "无法打开系统设置", Toast.LENGTH_SHORT).show()
        }
    }
}
