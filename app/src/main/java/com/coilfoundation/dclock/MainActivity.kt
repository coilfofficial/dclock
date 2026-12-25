package com.coilfoundation.dclock

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URI
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        enableEdgeToEdge()
        applyImmersiveMode()

        setContent {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = Color(0xFF06053B)
            ) {
                DClockScreen()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        applyImmersiveMode()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            applyImmersiveMode()
        }
    }

    private fun applyImmersiveMode() {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }
}

@Composable
private fun DClockScreen() {
    val context = LocalContext.current
    val systemZoneId = remember { TimeZone.getDefault().id }

    var now by remember { mutableStateOf(Date(System.currentTimeMillis())) }
    var timezoneId by remember { mutableStateOf(systemZoneId) }
    var locationLabel by remember { mutableStateOf("Sistem Saati") }

    LaunchedEffect(Unit) {
        while (true) {
            now = Date(System.currentTimeMillis())
            delay(1000L)
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            if (hasActiveNetwork(context)) {
                val info = fetchIpLocationInfo()
                if (info != null) {
                    timezoneId = info.timezone
                    locationLabel = info.label
                } else {
                    timezoneId = systemZoneId
                    locationLabel = "Sistem Saati"
                }
            } else {
                timezoneId = systemZoneId
                locationLabel = "Sistem Saati (Ağ Yok)"
            }
            delay(60_000L)
        }
    }

    val formatter = remember(timezoneId) {
        SimpleDateFormat("HH:mm:ss", Locale.getDefault()).apply {
            timeZone = TimeZone.getTimeZone(timezoneId)
        }
    }

    val dateFormatter = remember(timezoneId) {
        SimpleDateFormat("dd MMMM yyyy, EEEE", Locale("tr")).apply {
            timeZone = TimeZone.getTimeZone(timezoneId)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF06053B))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = formatter.format(now),
                color = Color(0xFFFF0045),
                fontSize = 84.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                style = MaterialTheme.typography.displayLarge
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = dateFormatter.format(now),
                color = Color(0xFFEDA7BA),
                fontSize = 20.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "$locationLabel • $timezoneId",
                color = Color(0xFFD924D5),
                fontSize = 14.sp
            )
        }
    }
}

private fun hasActiveNetwork(context: Context): Boolean {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        ?: return false
    val network = cm.activeNetwork ?: return false
    val caps = cm.getNetworkCapabilities(network) ?: return false
    return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
        caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
}

private data class IpLocationInfo(
    val timezone: String,
    val label: String
)

private suspend fun fetchIpLocationInfo(): IpLocationInfo? = withContext(Dispatchers.IO) {
    val connection = (URI("http://ip-api.com/json/?lang=en").toURL().openConnection() as HttpURLConnection).apply {
        connectTimeout = 5000
        readTimeout = 5000
        requestMethod = "GET"
    }

    try {
        if (connection.responseCode != HttpURLConnection.HTTP_OK) {
            return@withContext null
        }
        val body = connection.inputStream.bufferedReader().use { it.readText() }
        val json = JSONObject(body)
        if (json.optString("status") != "success") {
            return@withContext null
        }
        val tz = json.optString("timezone").ifBlank { TimeZone.getDefault().id }
        val city = json.optString("city")
        val country = json.optString("country")
        val label = listOf(city, country).filter { it.isNotBlank() }.joinToString(", ").ifBlank { "IP Konumu" }
        IpLocationInfo(timezone = tz, label = label)
    } catch (_: Exception) {
        null
    } finally {
        connection.disconnect()
    }
}
