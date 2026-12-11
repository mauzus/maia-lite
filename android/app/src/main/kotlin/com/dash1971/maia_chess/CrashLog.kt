package com.dash1971.maia_chess

import android.app.ActivityManager
import android.content.Context
import android.util.Log
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * On-device crash breadcrumbs for failures that kill the process outright
 * (native ONNX Runtime crashes, low-memory kills), where logcat is not an
 * option. Appends timestamped lines to a plain-text file in the app's
 * external files directory — no runtime permission needed — and flushes
 * after every write so the final line survives a sudden native crash.
 * Logging must never throw into the app.
 */
internal object CrashLog {
    /** Master switch for on-device crash logging. While false the app writes
     *  nothing to disk — older phones shouldn't be written to without a real
     *  need. Set to true and rebuild when a field issue needs the evidence. */
    const val LOGGING_ENABLED = false

    private const val TAG = "CrashLog"
    private const val FILE_NAME = "maia_crash.log"
    private const val MAX_BYTES = 512 * 1024

    private val timestampFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US)
    private var appContext: Context? = null
    private var file: File? = null

    fun init(context: Context) {
        if (!LOGGING_ENABLED) return
        synchronized(this) {
            if (file != null) return
            appContext = context.applicationContext
            restart()
        }
    }

    @Synchronized
    private fun restart() {
        val context = appContext ?: return
        val directory = context.getExternalFilesDir(null) ?: context.noBackupFilesDir
        val target = File(directory, FILE_NAME)
        try {
            if (target.length() > MAX_BYTES) target.delete()
            FileOutputStream(target, true).use { output ->
                output.write(
                    "=== log start ${timestampFormat.format(Date())} ===\n"
                        .toByteArray(Charsets.UTF_8),
                )
                output.flush()
            }
            file = target
            Log.i(TAG, "crash log at ${target.absolutePath}")
        } catch (error: Throwable) {
            Log.w(TAG, "crash log unavailable", error)
        }
    }

    @Synchronized
    fun log(event: String) {
        if (!LOGGING_ENABLED) return
        val target = file ?: return
        try {
            FileOutputStream(target, true).use { output ->
                output.write(
                    "${timestampFormat.format(Date())} $event\n".toByteArray(Charsets.UTF_8),
                )
                output.flush()
            }
            if (target.length() > MAX_BYTES) {
                file = null
                restart()
            }
        } catch (error: Throwable) {
            Log.w(TAG, "crash log write failed", error)
            file = null
        }
    }

    fun memoryLine(context: Context): String {
        if (!LOGGING_ENABLED) return ""
        return try {
            val activityManager =
                context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            val memory = ActivityManager.MemoryInfo().also(activityManager::getMemoryInfo)
            val runtime = Runtime.getRuntime()
            "ramTotalMiB=${memory.totalMem / 1048576} " +
                "ramAvailMiB=${memory.availMem / 1048576} " +
                "lowRam=${activityManager.isLowRamDevice} " +
                "heapMaxMiB=${runtime.maxMemory() / 1048576} " +
                "heapFreeMiB=${runtime.freeMemory() / 1048576}"
        } catch (error: Throwable) {
            "memory-unavailable:${error.javaClass.simpleName}"
        }
    }
}