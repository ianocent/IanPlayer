package com.ianocent.musicplayer

import android.Manifest
import android.app.Application
import android.content.Context
import android.os.Build
import com.google.firebase.database.FirebaseDatabase
import com.ianocent.musicplayer.data.RemoteErrorLogger
import com.zemer.cipher.ZemerCipher
import timber.log.Timber

class IanPlayerApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        try {
            FirebaseDatabase.getInstance().setPersistenceEnabled(true)
        } catch (_: Exception) {
            // Persistence may already be enabled; ignore.
        }
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }
        ZemerCipher.initialize(
            context = applicationContext,
            debugLogging = BuildConfig.DEBUG
        )

        // Global crash reporter: best-effort upload to RTDB before process dies.
        val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            RemoteErrorLogger.logThrowableSync(applicationContext, throwable, "uncaught/${thread.name}")
            defaultHandler?.uncaughtException(thread, throwable)
        }
    }
}
