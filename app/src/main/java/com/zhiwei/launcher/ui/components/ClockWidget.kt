package com.zhiwei.launcher.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.zhiwei.launcher.data.LauncherConfig
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** 桌面顶部时钟 */
@Composable
fun ClockWidget(cfg: LauncherConfig, modifier: Modifier = Modifier) {
    if (!cfg.showClock) return

    var now by remember { mutableStateOf(Date()) }

    LaunchedEffect(cfg.clockShowSeconds) {
        while (true) {
            now = Date()
            delay(if (cfg.clockShowSeconds) 1000L else 10_000L)
        }
    }

    val timeFmt = remember(cfg.clockShowSeconds) {
        SimpleDateFormat(if (cfg.clockShowSeconds) "HH:mm:ss" else "HH:mm", Locale.getDefault())
    }
    val dateFmt = remember {
        SimpleDateFormat("M月d日 EEEE", Locale.CHINA)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = timeFmt.format(now),
            color = Color.White,
            fontSize = cfg.clockSize.sp,
            fontWeight = FontWeight.Light,
            letterSpacing = 2.sp
        )
        if (cfg.clockShowDate) {
            Text(
                text = dateFmt.format(now),
                color = Color.White.copy(alpha = 0.72f),
                fontSize = (cfg.clockSize / 4.2f).sp,
                fontWeight = FontWeight.Normal
            )
        }
        if (cfg.clockCustomText.isNotBlank()) {
            Text(
                text = cfg.clockCustomText,
                color = Color(cfg.accentColor),
                fontSize = (cfg.clockSize / 4f).sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}