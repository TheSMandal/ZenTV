package app.netlify.zayntv.data

import android.content.Context
import android.os.Build
import java.io.File

/**
 * Crash catcher (v1.0.1): v1.0.0 exited silently during loading on the
 * owner's phone, with no visible error. This records the exact exception
 * (name, message, stack trace, phase, device) to a file before the process
 * dies, so the next launch can SHOW the real cause on screen instead of
 * guessing. The owner screenshots it and sends it back.
 */
object CrashLog {
    @Volatile var phase: Int = 0

    private const val NAME = "crash-last.txt"

    fun install(context: Context) {
        val appCtx = context.applicationContext
        val prev = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            try {
                val trace = buildString {
                    append("ZaynTV crash report\n")
                    append("phase=").append(phase).append("\n")
                    append("device=").append(Build.MODEL)
                        .append(" android=").append(Build.VERSION.RELEASE).append("\n")
                    append(error.toString()).append("\n")
                    error.stackTrace.forEach {
                        append("  at ").append(it.toString()).append("\n")
                    }
                    error.cause?.let {
                        append("Caused by: ").append(it.toString()).append("\n")
                    }
                }
                File(appCtx.filesDir, NAME).writeText(trace)
            } catch (_: Exception) {
                // Never let the recorder itself break the crash chain.
            }
            prev?.uncaughtException(thread, error)
        }
    }

    fun read(context: Context): String? {
        val f = File(context.filesDir, NAME)
        return if (f.exists()) f.readText() else null
    }

    fun clear(context: Context) {
        File(context.filesDir, NAME).delete()
    }
}
