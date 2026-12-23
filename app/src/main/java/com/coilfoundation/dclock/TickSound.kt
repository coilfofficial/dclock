package com.coilfoundation.dclock

import android.content.Context
import android.media.MediaPlayer

class TickSound(private val context: Context) {
    private var player: MediaPlayer? = null

    fun playTick() {
        try {
            val resId = context.resources.getIdentifier("tick", "raw", context.packageName)
            if (resId == 0) return
            player?.release()
            player = MediaPlayer.create(context, resId)?.apply {
                setOnCompletionListener { it.release() }
                start()
            }
        } catch (_: Exception) {
        }
    }

    fun release() {
        try {
            player?.release()
        } catch (_: Exception) {
        } finally {
            player = null
        }
    }
}
