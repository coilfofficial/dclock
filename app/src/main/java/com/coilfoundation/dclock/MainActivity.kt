import android.content.Context
import android.graphics.Typeface
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URI
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.cos
import kotlin.math.sin

data class ClockConfig(
    val clockColor: Color = Color(0xFFFF0045),
    val bgColor: Color = Color(0xFF06053B),
    val dateColor: Color = Color(0xFFEDA7BA),
    val accentColor: Color = Color(0xFFD924D5),
    val fontFamilyName: String = "JetBrains Mono",
    val fontSizeSp: Int = 84,
    val analogEnabled: Boolean = true,
    val showSeconds: Boolean = true,
    val showDate: Boolean = true,
    val showLocation: Boolean = true
)

private fun parseClockConfig(text: String): ClockConfig {
    val map = text.lineSequence()
        .map { it.trim() }
        .filter { it.isNotEmpty() && !it.startsWith("#") && "=" in it }
        .associate {
            val idx = it.indexOf('=')
            it.substring(0, idx).trim().lowercase(Locale.ROOT) to it.substring(idx + 1).trim()
        }

    fun parseHex(key: String, default: Color): Color =
        map[key]?.let { raw ->
            runCatching {
                val normalized = if (raw.startsWith("#")) raw else "#$raw"
                Color(android.graphics.Color.parseColor(normalized))
            }.getOrDefault(default)
        } ?: default

    return ClockConfig(
        clockColor = parseHex("clock_color", Color(0xFFFF0045)),
        bgColor = parseHex("bg_color", Color(0xFF06053B)),
        dateColor = parseHex("date_color", Color(0xFFEDA7BA)),
        accentColor = parseHex("accent_color", Color(0xFFD924D5)),
        fontFamilyName = map["font"] ?: map["font_family"] ?: "JetBrains Mono",
        fontSizeSp = map["font_size"]?.toIntOrNull()?.coerceIn(28, 160) ?: 84,
        analogEnabled = map["analog_enabled"]?.toBooleanStrictOrNull() ?: true,
        showSeconds = map["show_seconds"]?.toBooleanStrictOrNull() ?: true,
        showDate = map["show_date"]?.toBooleanStrictOrNull() ?: true,
        showLocation = map["show_location"]?.toBooleanStrictOrNull() ?: true
    )
}

private suspend fun resolveGoogleFont(context: Context, family: String): FontFamily =
    withContext(Dispatchers.IO) {
        val trimmed = family.trim()
        when (trimmed.lowercase(Locale.ROOT)) {
            "monospace", "mono" -> return@withContext FontFamily.Monospace
            "sans", "sans-serif" -> return@withContext FontFamily.SansSerif
            "serif" -> return@withContext FontFamily.Serif
        }

        val fontsDir = File(context.filesDir, "fonts").apply { mkdirs() }
        val safeName = trimmed.replace(Regex("[^A-Za-z0-9_-]"), "_") + ".ttf"
        val cachedFile = File(fontsDir, safeName)

        if (cachedFile.exists() && cachedFile.length() > 0L) {
            return@withContext runCatching {
                FontFamily(Typeface.createFromFile(cachedFile))
            }.getOrDefault(FontFamily.Monospace)
        }

        val downloaded = runCatching {
            val encoded = URLEncoder.encode(trimmed, "UTF-8")
            val cssUrl = "https://fonts.googleapis.com/css2?family=$encoded:wght@700&display=swap"
            val cssConn = (URI(cssUrl).toURL().openConnection() as HttpURLConnection).apply {
                setRequestProperty(
                    "User-Agent",
                    "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 Chrome/124.0.0.0 Mobile Safari/537.36"
                )
                connectTimeout = 5000
                readTimeout = 5000
            }
            val css = cssConn.inputStream.bufferedReader().use { it.readText() }
            cssConn.disconnect()

            val fontUrl = Regex("url\\((https://[^)]+\\.(?:ttf|otf|woff2))\\)")
                .find(css)?.groupValues?.get(1) ?: return@runCatching false

            val tmpFile = File(fontsDir, "$safeName.tmp")
            val fontConn = (URI(fontUrl).toURL().openConnection() as HttpURLConnection).apply {
                connectTimeout = 7000
                readTimeout = 7000
            }
            fontConn.inputStream.use { input ->
                FileOutputStream(tmpFile).use { output -> input.copyTo(output) }
            }
            fontConn.disconnect()

            if (tmpFile.length() > 0L) {
                tmpFile.renameTo(cachedFile)
                true
            } else {
                tmpFile.delete()
                false
            }
        }.getOrDefault(false)

        if (downloaded && cachedFile.exists()) {
            runCatching { FontFamily(Typeface.createFromFile(cachedFile)) }
                .getOrDefault(FontFamily.Monospace)
        } else {
            FontFamily.Monospace
        }
    }
