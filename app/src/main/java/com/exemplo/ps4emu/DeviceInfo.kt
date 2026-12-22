package com.exemplo.ps4emu

import android.os.Build
import android.app.ActivityManager
import android.content.Context

class DeviceInfo(private val context: Context) {

fun getProcessor(): String {
    return Build.SOC_MODEL
}

fun getAndroidVersion(): String {
    return Build.VERSION.RELEASE
}

fun getAvailableMemory(): Long {

    val manager = context.getSystemService(
        Context.ACTIVITY_SERVICE
    ) as ActivityManager

    val memoryInfo = ActivityManager.MemoryInfo()

    manager.getMemoryInfo(memoryInfo)

    return memoryInfo.availMem / (1024 * 1024)
}

fun getDeviceInfo(): String {
    return """
        Modelo: ${Build.MODEL}
        Processador: ${getProcessor()}
        Android: ${getAndroidVersion()}
        RAM disponível: ${getAvailableMemory()} MB
    """.trimIndent()
}

}
