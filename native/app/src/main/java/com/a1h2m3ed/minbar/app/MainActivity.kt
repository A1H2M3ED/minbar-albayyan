package com.a1h2m3ed.minbar.app

import android.content.Intent
import android.os.Bundle
import android.os.Process
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.a1h2m3ed.minbar.app.ui.MinbarApp
import com.a1h2m3ed.minbar.app.ui.MinbarTheme
import java.io.File
import kotlin.system.exitProcess

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        // ١) علامة إن الـonCreate اتنفذ فعلاً
        runCatching { File(filesDir, "boot.txt").writeText("STARTED ${System.currentTimeMillis()}\n") }

        // ٢) أي استثناء غير ملتقط → يتكتب في ملف، والتطبيق يفتح شاشة تعرضه
        Thread.setDefaultUncaughtExceptionHandler { _, e ->
            val trace = e.stackTraceToString()
            runCatching { File(filesDir, "crash.txt").writeText(trace) }
            runCatching {
                startActivity(
                    Intent(this, MainActivity::class.java)
                        .putExtra(EXTRA_CRASH, trace)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                )
            }
            Process.killProcess(Process.myPid())
            exitProcess(10)
        }

        val previousCrash = intent?.getStringExtra(EXTRA_CRASH)

        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            MinbarTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    if (previousCrash != null) {
                        CrashScreen("استثناء سابق (uncaught):\n\n$previousCrash")
                    } else {
                        var error by remember { mutableStateOf<Throwable?>(null) }
                        val current = error
                        if (current != null) {
                            CrashScreen("استثناء في الـCompose:\n\n" + current.stackTraceToString())
                        } else {
                            try {
                                MinbarApp()
                            } catch (t: Throwable) {
                                runCatching { File(filesDir, "compose.txt").writeText(t.stackTraceToString()) }
                                error = t
                            }
                        }
                    }
                }
            }
        }
    }

    companion object {
        const val EXTRA_CRASH = "diag_crash"
    }
}

@Composable
private fun CrashScreen(text: String) {
    Column(
        Modifier
            .fillMaxSize()
            .background(Color.Black)
            .verticalScroll(rememberScrollState())
            .padding(12.dp)
    ) {
        Text(
            text = text,
            color = Color.Red,
            fontSize = 10.sp,
            modifier = Modifier.padding(bottom = 24.dp)
        )
    }
}
