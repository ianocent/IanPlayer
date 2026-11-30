package com.ianocent.musicplayer.data

import android.content.Context
import android.os.Build
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.tasks.await
import timber.log.Timber
import java.io.PrintWriter
import java.io.StringWriter

/**
 * Best-effort remote logging for unexpected failures. Writes a small structured
 * payload (stack trace included, capped) to RTDB so device-specific bugs can be
 * diagnosed without a physical logcat. Requires an `error_logs` node with
 * `.write: "auth != null"` in the database rules.
 */
object RemoteErrorLogger {

    suspend fun logThrowable(context: Context, throwable: Throwable, tag: String = "uncaught") {
        try {
            val auth = FirebaseAuth.getInstance()
            if (auth.currentUser == null) {
                auth.signInAnonymously().await()
            }
            val uid = auth.currentUser?.uid ?: "anonymous"
            val sw = StringWriter()
            throwable.printStackTrace(PrintWriter(sw))
            val stack = sw.toString().take(4000)
            val payload = mapOf(
                "tag" to tag,
                "message" to (throwable.message ?: throwable.javaClass.simpleName),
                "stack" to stack,
                "device" to "${Build.MANUFACTURER} ${Build.MODEL}".trim(),
                "android" to Build.VERSION.RELEASE,
                "sdk" to Build.VERSION.SDK_INT,
                "timestamp" to System.currentTimeMillis()
            )
            FirebaseDatabase.getInstance()
                .getReference("error_logs")
                .child(uid)
                .push()
                .setValue(payload)
                .await()
        } catch (e: Exception) {
            Timber.w(e, "RemoteErrorLogger: failed to upload")
        }
    }

    /** Synchronous best-effort upload for use from an uncaught-exception handler. */
    fun logThrowableSync(context: Context, throwable: Throwable, tag: String = "uncaught") {
        try {
            kotlinx.coroutines.runBlocking {
                logThrowable(context, throwable, tag)
            }
        } catch (_: Exception) {
        }
    }
}