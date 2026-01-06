package com.example.ex1

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager


class TiltDetector(context: Context, private val callback: TiltCallback) {
    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val sensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private var sensorEventListener: SensorEventListener? = null

    private var timestamp: Long = 0L

    interface TiltCallback {
        fun tiltLeft()
        fun tiltRight()
        fun tiltFast()   //back
        fun tiltSlow()   //front
        fun tiltNormal() // regular
    }

    fun start() {
        if (sensorEventListener == null) {
            sensorEventListener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    val x = event.values[0]
                    val y = event.values[1]
                    calculateTilt(x, y)
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
                }
            }
            sensorManager.registerListener(sensorEventListener, sensor, SensorManager.SENSOR_DELAY_GAME)
        }
    }

    fun stop() {
        sensorEventListener?.let {
            sensorManager.unregisterListener(it)
            sensorEventListener = null
        }
    }

    private fun calculateTilt(x: Float, y: Float) {
        if (System.currentTimeMillis() - timestamp > 300) {
            if (x > 3.0) {
                callback.tiltLeft()
                timestamp = System.currentTimeMillis()
            } else if (x < -3.0) {
                callback.tiltRight()
                timestamp = System.currentTimeMillis()
            }
//check
            if (y < 3.0) {
                callback.tiltFast()
            } else if (y > 8.5) {
                callback.tiltSlow()
            } else {
                callback.tiltNormal()
            }
        }
    }
}