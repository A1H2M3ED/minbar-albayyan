package com.a1h2m3ed.minbar.app

import android.content.Intent
import android.os.Bundle
import android.os.Process
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.a1h2m3ed.minbar.app.ui.MinbarApp
import com.a1h2m3ed.minbar.app.ui.MinbarTheme
import java.io.File
import kotlin.system.exitProcess

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        logStep("STEP0_enter")
        installCrashHandler()

        try {
            enableEdgeToEdge()
            logStep("STEP1_edgeToEdge")
        } catch (t: Throwable) {
            crashNow(t)
        }

        super.onCreate(savedInstanceState)
        logStep("STEP2_super")

        try {
            setContent {
                MinbarTheme {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        SideEffect { logStep("STEP4_composed") }
                        MinbarApp()
                    }
                }
            }
            logStep("STEP3_setContent")
        } catch (t: Throwable) {
            crashNow(t)
        }
    }

    private fun installCrashHandler() {
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            val trace = "thread=${thread.name}\n" + error.stackTraceToString()
            runCatching { File(filesDir, "crash.txt").writeText(trace) }
            runCatching {
                startActivity(
                    Intent(this, CrashActivity::class.java)
                        .putExtra(CrashActivity.EXTRA_TRACE, trace)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                )
            }
            // CrashActivity في عملية :crash منفصلة، فقتل العملية دي مبيأثرهاش
            Thread.sleep(500)
            Process.killProcess(Process.myPid())
            exitProcess(10)
        }
    }

    private fun crashNow(t: Throwable) {
        logStep("STEP_ERR " + t.javaClass.simpleName + ": " + (t.message ?: ""))
        runCatching { File(filesDir, "crash.txt").writeText(t.stackTraceToString()) }
        runCatching {
            startActivity(
                Intent(this, CrashActivity::class.java)
                    .putExtra(CrashActivity.EXTRA_TRACE, t.stackTraceToString())
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            )
        }
    }

    private fun logStep(step: String) {
        runCatching {
            File(filesDir, "steps.txt").appendText(step + " @" + System.currentTimeMillis() + "\n")
        }
    }
}
