package com.example

import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.ProgressViewApp
import com.example.viewmodel.ProgressViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installCrashRecorder(applicationContext)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val prefs = applicationContext.getSharedPreferences(CRASH_PREFS, Context.MODE_PRIVATE)
        val recoveredFromCrash = prefs.getBoolean(KEY_HAS_CRASH, false)
        val lastCrashDetail = prefs.getString(KEY_CRASH_DETAIL, null)
        if (recoveredFromCrash) {
            prefs.edit().remove(KEY_HAS_CRASH).remove(KEY_CRASH_DETAIL).apply()
        }

        setContent {
            val vm: ProgressViewModel = viewModel()
            LaunchedEffect(recoveredFromCrash) {
                if (recoveredFromCrash) {
                    vm.reportRecoveryError(
                        message = "The app recovered from an unexpected error. Please retry or return to the login screen.",
                        detail = if (BuildConfig.DEBUG) lastCrashDetail else null
                    )
                }
            }
            ProgressViewApp(vm = vm)
        }
    }

    companion object {
        private const val TAG = "ProgressViewApp"
        private const val CRASH_PREFS = "pv_crash_guard"
        private const val KEY_HAS_CRASH = "has_crash"
        private const val KEY_CRASH_DETAIL = "crash_detail"

        @Volatile
        private var handlerInstalled = false

        private fun installCrashRecorder(appContext: Context) {
            if (handlerInstalled) return
            synchronized(this) {
                if (handlerInstalled) return
                val previous = Thread.getDefaultUncaughtExceptionHandler()
                Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
                    try {
                        Log.e(TAG, "Uncaught exception on thread ${thread.name}", throwable)
                        val detail = "${throwable::class.java.simpleName}: ${throwable.message ?: "No details"}"
                            .take(240)
                        appContext.getSharedPreferences(CRASH_PREFS, Context.MODE_PRIVATE)
                            .edit()
                            .putBoolean(KEY_HAS_CRASH, true)
                            .putString(KEY_CRASH_DETAIL, detail)
                            .commit()
                    } catch (e: Throwable) {
                        Log.w(TAG, "Failed to record crash details", e)
                    } finally {
                        previous?.uncaughtException(thread, throwable)
                    }
                }
                handlerInstalled = true
            }
        }
    }
}
