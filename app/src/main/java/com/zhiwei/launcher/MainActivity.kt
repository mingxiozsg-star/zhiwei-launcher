package com.zhiwei.launcher

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.lifecycleScope
import com.zhiwei.launcher.anim.rememberLauncherAnimState
import com.zhiwei.launcher.data.AppEntry
import com.zhiwei.launcher.data.AppRepository
import com.zhiwei.launcher.data.ConfigStore
import com.zhiwei.launcher.ui.LauncherScreen
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private var appsState by mutableStateOf<List<AppEntry>>(emptyList())

    /** 每次进入前台 +1，触发一次「回到桌面」动画 */
    private var enterSignal by mutableStateOf(0L)

    private var receiver: BroadcastReceiver? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ConfigStore.init(this)
        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)

        // 桌面不应被返回键退出
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() { /* 桌面拦截返回 */ }
        })

        loadApps()
        registerPackageReceiver()

        setContent {
            val cfg by ConfigStore.config.collectAsState()
            val animState = rememberLauncherAnimState()

            // 状态栏策略
            LaunchedEffect(cfg.statusBarVisible) {
                val controller = WindowInsetsControllerCompat(window, window.decorView)
                if (cfg.statusBarVisible) {
                    controller.show(WindowInsetsCompat.Type.statusBars())
                } else {
                    controller.hide(WindowInsetsCompat.Type.statusBars())
                }
                controller.isAppearanceLightStatusBars = false
                controller.systemBarsBehavior =
                    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }

            LauncherScreen(
                apps = appsState,
                cfg = cfg,
                animState = animState,
                onLaunch = { entry, center, size ->
                    animState.playLaunch(entry, center, size, cfg) {
                        val ok = AppRepository.launch(this@MainActivity, entry)
                        if (!ok) animState.reset()
                    }
                },
                onOpenSettings = {
                    startActivity(Intent(this@MainActivity, SettingsActivity::class.java))
                }
            )

            // 冷启动 / 从应用返回，都走这一条：播放入场动画
            LaunchedEffect(enterSignal) {
                animState.playEnter(cfg)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        enterSignal++
        loadApps()
    }

    override fun onDestroy() {
        receiver?.let { runCatching { unregisterReceiver(it) } }
        super.onDestroy()
    }

    /** 应用安装/卸载/更新时刷新列表 */
    private fun registerPackageReceiver() {
        if (receiver != null) return
        val r = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                when (intent?.action) {
                    Intent.ACTION_PACKAGE_ADDED,
                    Intent.ACTION_PACKAGE_REMOVED,
                    Intent.ACTION_PACKAGE_CHANGED,
                    Intent.ACTION_PACKAGE_REPLACED -> {
                        AppRepository.clearIconCache()
                        com.zhiwei.launcher.ui.components.clearIconBitmapCache()
                        loadApps()
                    }
                }
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addDataScheme("package")
        }
        runCatching { registerReceiver(r, filter) }
        receiver = r
    }

    private fun loadApps() {
        lifecycleScope.launch {
            val cfg = ConfigStore.config.value
            val loaded = AppRepository.loadApps(this@MainActivity, cfg.hiddenPackages)
            appsState = AppRepository.sort(loaded, cfg.sortMode)
        }
    }
}