package com.faros.launcher

import android.app.ActivityOptions
import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.faros.launcher.data.AppInfo
import com.faros.launcher.data.loadApps
import com.faros.launcher.ui.home.HomeScreen
import com.faros.launcher.ui.panel.ButtonRow
import com.faros.launcher.ui.panel.VolumeSlider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// Wallpapers: each one is just three colors
private val themes = listOf(
    listOf(Color(0xFF1B2A5E), Color(0xFF4A2D73), Color(0xFF0A0D1C)),
    listOf(Color(0xFF006D77), Color(0xFF1D3557), Color(0xFF03101A)),
    listOf(Color(0xFFB23A48), Color(0xFF6A2C70), Color(0xFF17071B)),
    listOf(Color(0xFF222222), Color(0xFF101010), Color(0xFF000000))
)

class MainActivity : ComponentActivity() {
    private var panelOpen by mutableStateOf(false)
    private var search by mutableStateOf("")
    private var refresh by mutableIntStateOf(0)
    private var torchOn = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val bars = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
        val saved = getSharedPreferences("faros", Context.MODE_PRIVATE)

        setContent {
            var theme by remember { mutableIntStateOf(saved.getInt("theme", 0)) }
            var columns by remember { mutableIntStateOf(saved.getInt("columns", 4)) }
            var icon by remember { mutableIntStateOf(saved.getInt("icon", 58)) }
            var apps by remember { mutableStateOf(emptyList<AppInfo>()) }
            LaunchedEffect(refresh) {
                apps = withContext(Dispatchers.IO) { loadApps(applicationContext) }
            }
            fun save(key: String, value: Int) = saved.edit().putInt(key, value).apply()

            BackHandler { panelOpen = false; search = "" }

            Box(Modifier.fillMaxSize().background(Brush.linearGradient(themes[theme]))) {
                HomeScreen(apps, columns, icon, search, { search = it }, { panelOpen = true }, ::open)

                AnimatedVisibility(
                    visible = panelOpen,
                    enter = slideInVertically(spring(dampingRatio = 0.75f)) { -it } + fadeIn(),
                    exit = slideOutVertically { -it } + fadeOut()
                ) {
                    Column(
                        Modifier
                            .fillMaxSize()
                            .background(Color(0xE6101020))
                            .clickable(interactionSource = null, indication = null) { panelOpen = false }
                            .safeDrawingPadding()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val title = TextStyle(color = Color.White, fontSize = 18.sp)
                        BasicText("مرکز کنترل", style = title)
                        ButtonRow(listOf(
                            "🔦 چراغ" to ::toggleTorch,
                            "📶 اینترنت" to ::openInternet,
                            "🔵 بلوتوث" to { go(Settings.ACTION_BLUETOOTH_SETTINGS) }
                        ))
                        BasicText("🔊 صدا", style = title)
                        val audio = getSystemService(AUDIO_SERVICE) as AudioManager
                        val max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
                        VolumeSlider(audio.getStreamVolume(AudioManager.STREAM_MUSIC) / max.toFloat()) {
                            audio.setStreamVolume(AudioManager.STREAM_MUSIC, (it * max).toInt(), 0)
                        }
                        BasicText("🎨 شخصی‌سازی", style = title)
                        ButtonRow(listOf(
                            "رنگ" to { theme = (theme + 1) % themes.size; save("theme", theme) },
                            "ستون: $columns" to { columns = if (columns == 5) 3 else columns + 1; save("columns", columns) },
                            "آیکون: $icon" to { icon = if (icon >= 66) 50 else icon + 8; save("icon", icon) }
                        ))
                        ButtonRow(listOf(
                            "لانچر پیش‌فرض" to { go(Settings.ACTION_HOME_SETTINGS) },
                            "تنظیمات" to { go(Settings.ACTION_SETTINGS) },
                            "بستن" to { panelOpen = false }
                        ))
                    }
                }
            }
        }
    }

    // Reload the app list when we come back (new or removed apps)
    override fun onResume() {
        super.onResume()
        refresh++
    }

    // Pressing Home closes the panel and clears the search
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        panelOpen = false
        search = ""
    }

    // The app grows out of its icon
    private fun open(app: AppInfo, from: Rect) {
        val intent = Intent(Intent.ACTION_MAIN)
            .addCategory(Intent.CATEGORY_LAUNCHER)
            .setComponent(app.component)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        val anim = ActivityOptions.makeScaleUpAnimation(
            window.decorView, from.left.toInt(), from.top.toInt(), from.width.toInt(), from.height.toInt()
        )
        try {
            startActivity(intent, anim.toBundle())
        } catch (e: Exception) {
            toast("باز نشد")
        }
    }

    private fun go(action: String) {
        try {
            startActivity(Intent(action))
        } catch (e: Exception) {
            toast("باز نشد")
        }
    }

    private fun openInternet() = go(
        if (Build.VERSION.SDK_INT >= 29) Settings.Panel.ACTION_INTERNET_CONNECTIVITY
        else Settings.ACTION_WIFI_SETTINGS
    )

    private fun toggleTorch() {
        try {
            val camera = getSystemService(CAMERA_SERVICE) as CameraManager
            val id = camera.cameraIdList.first {
                camera.getCameraCharacteristics(it).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
            camera.setTorchMode(id, !torchOn)
            torchOn = !torchOn
        } catch (e: Exception) {
            toast("چراغ در دسترس نیست")
        }
    }

    private fun toast(text: String) = Toast.makeText(this, text, Toast.LENGTH_SHORT).show()
}
