package com.a1h2m3ed.minbar.app

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.text.method.ScrollingMovementMethod
import android.view.ViewGroup
import android.widget.ScrollView
import android.widget.TextView

/**
 * شاشة استثناء نيتف عادية (مش Compose) بتشتغل في عملية منفصلة (:crash)
 * عشان تقدر تعرض الـstack trace حتى لو العملية الرئيسية اتقتلت.
 */
class CrashActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val trace = intent?.getStringExtra(EXTRA_TRACE) ?: "لا يوجد stack trace"
        val tv = TextView(this).apply {
            text = "منبر البيان — استثناء\n\n$trace"
            setTextColor(Color.RED)
            textSize = 10f
            setBackgroundColor(Color.BLACK)
            setPadding(24, 48, 24, 24)
            setTextIsSelectable(true)
            movementMethod = ScrollingMovementMethod()
        }
        setContentView(ScrollView(this).apply {
            setBackgroundColor(Color.BLACK)
            addView(tv, ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        })
    }

    companion object {
        const val EXTRA_TRACE = "crash_trace"
    }
}
