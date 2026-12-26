package org.iroka.android

import android.app.ActivityManager
import android.content.Context
import android.os.Build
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
        model = Build.MODEL,
        processorCount = runtime.availableProcessors(),
        availableHeapMb = runtime.freeMemory() / (1024 * 1024),
        maxHeapMb = runtime.maxMemory() / (1024 * 1024),
        totalDeviceMemoryMb = memoryInfo.totalMem / (1024 * 1024),
        availableDeviceMemoryMb = memoryInfo.availMem / (1024 * 1024)
    )
}

internal fun formatSensorValues(values: FloatArray): String =
    values.joinToString(separator = " · ") {
        String.format(Locale.US, "%.2f", it)
    }
