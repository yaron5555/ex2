package com.example.ex1

import android.content.Context
import android.media.MediaPlayer
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.widget.Toast
import java.lang.ref.WeakReference

class SignalManager private constructor(context: Context) {
    private val contextRef = WeakReference(context)
    private var mediaPlayer: MediaPlayer? = null

    companion object {
        @Volatile
        private var instance: SignalManager? = null

        fun init(context: Context) {
            if (instance == null) instance = SignalManager(context)
        }

        fun getInstance(): SignalManager {
            return instance ?: throw IllegalStateException("SignalManager not initialized")
        }
    }

    fun toast(message: String) {
        contextRef.get()?.let { context ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }

    fun vibrate() {
        contextRef.get()?.let { context ->
            val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(500, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(500)
            }
        }
    }

    fun playSound(resId: Int, startFrom: Int = 0) {
        contextRef.get()?.let { context ->
            if (mediaPlayer == null) {
                mediaPlayer = MediaPlayer.create(context, resId)
            }

            // כאן השינוי: אנחנו מדלגים לנקודה הרצויה לפני הניגון
            mediaPlayer?.seekTo(startFrom)
            mediaPlayer?.start()
        }
    }
}