package org.iroka.android

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.Debug
import java.util.Locale

internal data class DeviceComputeSnapshot(
    val model: String,
    val processorCount: Int,
    val availableHeapMb: Long,
    val maxHeapMb: Long,
    val totalDeviceMemoryMb: Long?,
    val availableDeviceMemoryMb: Long?
)

internal fun readDeviceComputeSnapshot(context: Context): DeviceComputeSnapshot {
    val runtime = Runtime.getRuntime()
    val memoryInfo = ActivityManager.MemoryInfo()
    val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    activityManager.getMemoryInfo(memoryInfo)

    return DeviceComputeSnapshot(
        model = Build.MODEL ?: "Unknown Android device",
        processorCount = runtime.availableProcessors(),
        availableHeapMb = (runtime.freeMemory() / (1024 * 1024)),
        maxHeapMb = (runtime.maxMemory() / (1024 * 1024)),
        totalDeviceMemoryMb = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN) {
            memoryInfo.totalMem / (1024 * 1024)
        } else {
            null
        },
        availableDeviceMemoryMb = memoryInfo.availMem / (1024 * 1024)
    )
}

internal fun formatSensorValues(values: FloatArray): String =
    values.joinToString(separator = " · ") {
        String.format(Locale.US, "%.2f", it)
    }
