package com.coilfoundation.dclock

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun ButtonlessClockScreen(
    syncState: SyncResult,
    onSecondTick: () -> Unit
) {
    var now by remember { mutableStateOf(TimeSync.nowWithDrift(syncState.driftMillis)) }
    var lastSecond by remember { mutableIntStateOf(-1) }

    LaunchedEffect(syncState.driftMillis) {
        while (true) {
            val current = TimeSync.nowWithDrift(syncState.driftMillis)
            now = current
            if (current.second != lastSecond) {
                if (lastSecond != -1) {
                    onSecondTick()
                }
                lastSecond = current.second
            }
            delay(16L)
        }
    }

    val dateStr = remember(now.dayOfYear) {
        try {
            now.format(DateTimeFormatter.ofPattern("dd MMMM yyyy EEEE", Locale.getDefault()))
        } catch (_: Exception) {
            now.format(DateTimeFormatter.ISO_LOCAL_DATE)
        }
    }

    val millis = now.nano / 1_000_000
    val rawTimeStr = String.format(
        Locale.US,
        "%02d:%02d:%02d:%03d",
        now.hour,
        now.minute,
        now.second,
        millis
    )

    val statusText = if (syncState.synced) "Synchronized" else "Web sync failed (Using local time)"
    val statusColor = if (syncState.synced) Color(0xFF333333) else Color(0xFF552222)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .systemBarsPadding()
            .padding(horizontal = 44.dp, vertical = 32.dp)
    ) {
        // Top-left date (mirrors Python date_label pack nw, padx=60, pady=50)
        Text(
            text = dateStr,
            color = Color(0xFF555555),
            fontSize = 20.sp,
            fontWeight = FontWeight.Light,
            fontFamily = FontFamily.SansSerif,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 16.dp, top = 18.dp)
        )

        // Center clock (mirrors Python time_label center)
        Text(
            text = rawTimeStr,
            color = Color.White,
            fontSize = 84.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.SansSerif,
            letterSpacing = 2.sp,
            maxLines = 1,
            modifier = Modifier.align(Alignment.Center)
        )

        // Bottom-left sync status (mirrors Python status_label relx=0.02, rely=0.95)
        Text(
            text = statusText,
            color = statusColor,
            fontSize = 14.sp,
            fontWeight = FontWeight.Light,
            fontFamily = FontFamily.SansSerif,
            modifier = Modifier.align(Alignment.BottomStart)
        )

        // Bottom-right location (mirrors Python location_label relx=0.98, rely=0.95)
        Text(
            text = syncState.locationLabel,
            color = Color(0xFF555555),
            fontSize = 20.sp,
            fontWeight = FontWeight.Light,
            fontFamily = FontFamily.SansSerif,
            modifier = Modifier.align(Alignment.BottomEnd)
        )
    }
}
