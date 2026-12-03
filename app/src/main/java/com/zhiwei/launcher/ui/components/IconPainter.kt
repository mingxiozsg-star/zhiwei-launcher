package com.zhiwei.launcher.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.util.LruCache
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import com.zhiwei.launcher.data.AppEntry
import com.zhiwei.launcher.data.AppRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val TARGET_PX = 192

private val bitmapCache = object : LruCache<String, ImageBitmap>(256) {}

/** 把 Drawable 栅格化成 ImageBitmap（已缩放，便于统一裁剪） */
private fun Drawable.rasterize(sizePx: Int): ImageBitmap? = try {
    if (this is BitmapDrawable && bitmap != null) {
        bitmap.asImageBitmap()
    } else {
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        setBounds(0, 0, sizePx, sizePx)
        draw(canvas)
        bmp.asImageBitmap()
    }
} catch (e: Throwable) {
    null
}

/** 同步加载（带缓存），调用方需保证在 IO 线程 */
fun loadIconBitmap(context: Context, entry: AppEntry): ImageBitmap? {
    bitmapCache.get(entry.key)?.let { return it }
    val d = AppRepository.icon(context, entry) ?: return null
    val bmp = d.rasterize(TARGET_PX) ?: return null
    bitmapCache.put(entry.key, bmp)
    return bmp
}

/** Compose 侧：异步加载图标，初次返回 null 后自动刷新 */
@Composable
fun rememberAppIconBitmap(entry: AppEntry): State<ImageBitmap?> {
    val context = LocalContext.current
    return produceState<ImageBitmap?>(initialValue = bitmapCache.get(entry.key), entry.key) {
        if (value == null) {
            value = withContext(Dispatchers.IO) { loadIconBitmap(context, entry) }
        }
    }
}

/** 图标更新后清空位图缓存 */
fun clearIconBitmapCache() = bitmapCache.evictAll()