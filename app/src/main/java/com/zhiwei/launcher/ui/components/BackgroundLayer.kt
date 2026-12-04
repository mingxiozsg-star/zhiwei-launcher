package com.zhiwei.launcher.ui.components

import android.app.WallpaperManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.zhiwei.launcher.data.BackgroundMode
import com.zhiwei.launcher.data.LauncherConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.cos
import kotlin.math.sin

/** 桌面背景层：纯色 / 渐变 / 系统壁纸 / 自定义图片，统一叠加模糊与遮罩 */
@Composable
fun BackgroundLayer(cfg: LauncherConfig, modifier: Modifier = Modifier) {
    val context = LocalContext.current

    val image = produceState<ImageBitmap?>(null, cfg.backgroundMode, cfg.backgroundImageUri) {
        value = when (cfg.backgroundMode) {
            BackgroundMode.WALLPAPER -> withContext(Dispatchers.IO) {
                try {
                    WallpaperManager.getInstance(context).drawable?.let { d ->
                        val w = d.intrinsicWidth.coerceAtLeast(1)
                        val h = d.intrinsicHeight.coerceAtLeast(1)
                        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                        val c = android.graphics.Canvas(bmp)
                        d.setBounds(0, 0, w, h)
                        d.draw(c)
                        bmp.asImageBitmap()
                    }
                } catch (e: Throwable) {
                    null
                }
            }

            BackgroundMode.IMAGE -> withContext(Dispatchers.IO) {
                if (cfg.backgroundImageUri.isBlank()) null else try {
                    context.contentResolver.openInputStream(Uri.parse(cfg.backgroundImageUri))
                        ?.use { BitmapFactory.decodeStream(it)?.asImageBitmap() }
                } catch (e: Throwable) {
                    null
                }
            }

            else -> null
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        // 底层颜色 / 渐变
        when (cfg.backgroundMode) {
            BackgroundMode.COLOR -> Box(
                Modifier
                    .fillMaxSize()
                    .background(Color(cfg.solidColor))
            )

            BackgroundMode.GRADIENT -> Canvas(Modifier.fillMaxSize()) {
                val rad = Math.toRadians(cfg.gradientAngle.toDouble())
                val dx = cos(rad).toFloat()
                val dy = sin(rad).toFloat()
                val len = kotlin.math.hypot(size.width.toDouble(), size.height.toDouble()).toFloat()
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(Color(cfg.gradientStart), Color(cfg.gradientEnd)),
                        start = Offset(size.width / 2f - dx * len / 2f, size.height / 2f - dy * len / 2f),
                        end = Offset(size.width / 2f + dx * len / 2f, size.height / 2f + dy * len / 2f)
                    )
                )
            }

            BackgroundMode.WALLPAPER, BackgroundMode.IMAGE -> {
                Box(Modifier.fillMaxSize().background(Color(cfg.solidColor)))
                val bmp = image.value
                if (bmp != null) {
                    // Modifier.blur 需要 API 31+，低版本直接不模糊，避免运行时无声失效
                    val blurable = cfg.wallpaperBlur > 0f && android.os.Build.VERSION.SDK_INT >= 31
                    Box(
                        Modifier
                            .fillMaxSize()
                            .then(if (blurable) Modifier.blur(cfg.wallpaperBlur.dp) else Modifier)
                    ) {
                        androidx.compose.foundation.Image(
                            bitmap = bmp,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }

        // 遮罩，保证图标可读
        if (cfg.backgroundDim > 0f) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = cfg.backgroundDim.coerceIn(0f, 0.9f)))
            )
        }
    }
}