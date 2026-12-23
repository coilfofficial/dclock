package com.coilfoundation.dclock

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

data class SyncResult(
    val locationLabel: String,
    val driftMillis: Long,
    val synced: Boolean
)

object TimeSync {
    suspend fun syncLocationAndTime(): SyncResult = withContext(Dispatchers.IO) {
        val location = fetchLocation()
        val drift = fetchNetworkDriftMillis()
        SyncResult(
            locationLabel = location,
            driftMillis = drift ?: 0L,
            synced = drift != null
        )
    }

    private fun fetchLocation(): String {
        return try {
            val conn = (URL("http://ip-api.com/json/?lang=en").openConnection() as HttpURLConnection).apply {
                connectTimeout = 4000
                readTimeout = 4000
                requestMethod = "GET"
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()
            val json = JSONObject(body)
            if (json.optString("status") == "success") {
                val city = json.optString("city", "").takeIf { it.isNotBlank() && !it.all(Char::isDigit) }
                val region = json.optString("regionName", "").takeIf { it.isNotBlank() }
                val country = json.optString("country", "").takeIf { it.isNotBlank() }
                when {
                    city != null && region != null && !city.equals(region, true) && country != null ->
                        "$city, $region, $country"
                    region != null && country != null -> "$region, $country"
                    city != null && country != null -> "$city, $country"
                    country != null -> country
                    else -> "Local Location"
                }
            } else {
                "Local Location"
            }
        } catch (_: Exception) {
            "Local Location"
        }
    }

    private fun fetchNetworkDriftMillis(): Long? {
        return try {
            val t0 = System.currentTimeMillis()
            val conn = (URL("https://www.google.com").openConnection() as HttpURLConnection).apply {
                connectTimeout = 4000
                readTimeout = 4000
                requestMethod = "HEAD"
            }
            val dateHeader = conn.getHeaderField("Date") ?: return null
            val t1 = System.currentTimeMillis()
            conn.disconnect()

            val serverInstant = Instant.from(DateTimeFormatter.RFC_1123_DATE_TIME.parse(dateHeader))
            val latency = (t1 - t0) / 2L
            (serverInstant.toEpochMilli() + latency) - System.currentTimeMillis()
        } catch (_: Exception) {
            null
        }
    }

    fun nowWithDrift(driftMillis: Long): ZonedDateTime {
        return Instant.ofEpochMilli(System.currentTimeMillis() + driftMillis)
            .atZone(ZoneId.systemDefault())
    }
}
