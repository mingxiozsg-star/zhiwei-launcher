package com.zhiwei.launcher.data

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.os.Build
import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** 一个可启动的应用条目 */
data class AppEntry(
    val packageName: String,
    val activityName: String,
    val label: String,
    val firstInstallTime: Long
) {
    /** 唯一键，用于 key() 与偏好存储 */
    val key: String get() = "$packageName/$activityName"
}

/**
 * 已安装应用扫描与图标缓存。
 * 图标读取较慢，这里做内存 LRU 缓存，滚动不卡顿。
 */
object AppRepository {

    private const val ICON_CACHE_SIZE = 200

    private val iconCache = object : LruCache<String, Drawable>(ICON_CACHE_SIZE) {}

    /** 扫描所有可启动应用 */
    suspend fun loadApps(context: Context, hidden: Set<String>): List<AppEntry> =
        withContext(Dispatchers.IO) {
            val pm = context.packageManager
            val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            val resolved = if (Build.VERSION.SDK_INT >= 33) {
                pm.queryIntentActivities(
                    intent,
                    PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_ALL.toLong())
                )
            } else {
                @Suppress("DEPRECATION")
                pm.queryIntentActivities(intent, PackageManager.MATCH_ALL)
            }

            val self = context.packageName
            resolved.asSequence()
                .mapNotNull { ri ->
                    val ai = ri.activityInfo ?: return@mapNotNull null
                    val pkg = ai.packageName ?: return@mapNotNull null
                    if (pkg == self) return@mapNotNull null
                    val label = try {
                        ri.loadLabel(pm).toString()
                    } catch (e: Exception) {
                        pkg
                    }
                    val installTime = try {
                        pm.getPackageInfo(pkg, 0).firstInstallTime
                    } catch (e: Exception) {
                        0L
                    }
                    AppEntry(pkg, ai.name ?: "", label, installTime)
                }
                .distinctBy { it.key }
                .filter { it.key !in hidden }
                .toList()
        }

    /** 按配置排序 */
    fun sort(apps: List<AppEntry>, mode: SortMode): List<AppEntry> = when (mode) {
        SortMode.NAME -> apps.sortedWith(
            compareBy({ it.label.lowercase() }, { it.packageName })
        )
        SortMode.INSTALL_TIME -> apps.sortedByDescending { it.firstInstallTime }
    }

    /**
     * 取图标。结果统一处理成 [Drawable]，
     * 形状 / 缩放交给 UI 层通过 Modifier + Image 处理。
     */
    fun icon(context: Context, entry: AppEntry): Drawable? {
        iconCache.get(entry.key)?.let { return it }
        return try {
            val d = context.packageManager.getApplicationIcon(entry.packageName)
            iconCache.put(entry.key, d)
            d
        } catch (e: Exception) {
            null
        }
    }

    /** 启动应用 */
    fun launch(context: Context, entry: AppEntry): Boolean = try {
        val i = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
            setClassName(entry.packageName, entry.activityName)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
        }
        context.startActivity(i)
        true
    } catch (e: Exception) {
        false
    }

    /** 清除图标缓存（图标包变化时用） */
    fun clearIconCache() = iconCache.evictAll()
}