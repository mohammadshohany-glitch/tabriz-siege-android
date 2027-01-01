package com.tabriz.siege

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset

/** کج‌شدن گوشی، بین ‎-۱ تا ۱ در هر محور؛ برای عمق و برق طلایی. */
object Tilt : SensorEventListener {
    var value by mutableStateOf(Offset.Zero)
        private set
    private var manager: SensorManager? = null

    fun start(context: Context) {
        val m = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager ?: return
        val sensor = m.getDefaultSensor(Sensor.TYPE_GRAVITY) ?: m.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) ?: return
        manager = m
        m.registerListener(this, sensor, SensorManager.SENSOR_DELAY_UI)
    }

    fun stop() {
        manager?.unregisterListener(this)
        manager = null
    }

    override fun onSensorChanged(event: SensorEvent) {
        val x = (-event.values[0] / 5f).coerceIn(-1f, 1f)
        val y = ((event.values[1] - 6.5f) / 5f).coerceIn(-1f, 1f)
        // صاف کردن لرزش دست
        val next = value + (Offset(x, y) - value) * 0.18f
        if ((next - value).getDistance() > 0.004f) value = next
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}
