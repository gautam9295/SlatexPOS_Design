package com.slatex.pos.core.utils

import android.os.Environment
import android.util.Log
import com.slatex.pos.BuildConfig
import java.io.BufferedWriter
import java.io.File
import java.io.FileWriter
import java.io.IOException

object Logger {
    private val IS_LOG_PRINT = BuildConfig.DEBUG
    private const val TAG = "MyPosLinkDemo"
    private const val DETAIL_ENABLE = true
    private const val MAX_LOG_LENGTH = 4000

    /** Build detailed log message with file, line and method info */
    /*private fun buildMsg(msg: String): String {
        if (!DETAIL_ENABLE) return msg

        val stackTraceElement = Thread.currentThread().stackTrace[5] // Shifted one deeper
        return "[ ${stackTraceElement.fileName}:${stackTraceElement.lineNumber}:${stackTraceElement.methodName}() ]\n$msg"
    }*/
    private fun buildMsg(msg: String): String {
        if (!DETAIL_ENABLE) return msg

        val stackTrace = Thread.currentThread().stackTrace
        var targetElement: StackTraceElement? = null

        for (element in stackTrace) {
            // Skip any calls that come from Logger itself
            if (!element.className.contains(Logger::class.java.name)) {
                // Also skip getStackTrace, VMStack, etc.
                if (!element.className.contains("java.lang.Thread") &&
                    !element.className.contains("dalvik.system.VMStack")
                ) {
                    targetElement = element
                    break
                }
            }
        }

        return if (targetElement != null) {
            "[ ${targetElement.fileName}:${targetElement.lineNumber}:${targetElement.methodName}() ]\n$msg"
        } else {
            msg
        }
    }


    /** Split long logs */
    private inline fun logLong(tag: String, message: String, crossinline logFunction: (String, String) -> Unit) {
        var start = 0
        val length = message.length
        while (start < length) {
            val end = (start + MAX_LOG_LENGTH).coerceAtMost(length)
            logFunction(tag, message.substring(start, end))
            start = end
        }
    }

    /** Generic log method */
    private fun log(priority: Int, tag: String = TAG, msg: String, throwable: Throwable? = null) {
        if (!IS_LOG_PRINT) return

        val message = buildMsg(msg)
        logLong(tag, message) { t, part ->
            when (priority) {
                Log.VERBOSE -> Log.v(t, part, throwable)
                Log.DEBUG -> Log.d(t, part, throwable)
                Log.INFO -> Log.i(t, part, throwable)
                Log.WARN -> Log.w(t, part, throwable)
                Log.ERROR -> Log.e(t, part, throwable)
            }
        }
    }

    // Public APIs
    fun v(msg: String, tag: String = TAG) = log(Log.VERBOSE, tag, msg)
    fun d(msg: String, tag: String = TAG) = log(Log.DEBUG, tag, msg)
    fun i(msg: String, tag: String = TAG) = log(Log.INFO, tag, msg)
    fun w(msg: String, throwable: Throwable? = null, tag: String = TAG) = log(Log.WARN, tag, msg, throwable)
    fun e(msg: String, throwable: Throwable? = null, tag: String = TAG) = log(Log.ERROR, tag, msg, throwable)

    /** For custom exception logging */
    fun exception(exception: String?, exceptionMessage: String) {
        log(Log.ERROR, TAG, "$exception : $exceptionMessage")
    }

    /** Write logs into file (⚠️ use SAF or context.filesDir instead of external storage in modern Android) */
    fun appendLog(text: String?) {
        if (text.isNullOrEmpty()) return

        val logFile = File(Environment.getExternalStorageDirectory(), "Priority1-PrepLabel.txt")
        try {
            if (!logFile.exists()) logFile.createNewFile()
            BufferedWriter(FileWriter(logFile, true)).also { buf ->
                buf.append(text)
                buf.newLine()
                buf.close()
            }
        } catch (e: IOException) {
            Log.e(TAG, "File write error", e)
        }
    }
}