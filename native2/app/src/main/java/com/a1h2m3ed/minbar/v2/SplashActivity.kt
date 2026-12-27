package com.a1h2m3ed.minbar.v2

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.core.content.res.ResourcesCompat

/**
 * شاشة واحدة، Views عادية، بدون Compose.
 * الهدف الأول: نتأكد إن التطبيق بيفتح على جهاز أحمد.
 */
class SplashActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        val ruqaa = ResourcesCompat.getFont(this, R.font.aref_ruqaa_700)
        val kufi = ResourcesCompat.getFont(this, R.font.noto_kufi_regular)
        findViewById<TextView>(R.id.title)?.typeface = ruqaa
        findViewById<TextView>(R.id.owner)?.typeface = kufi
        findViewById<TextView>(R.id.start)?.typeface = kufi

        // حركة دخول بسيطة على الـUI thread
        // زر «ابدأ» → الرئيسية (ضغط ١٢٠ms، انتقال ٨٨٠ms)
        findViewById<View>(R.id.start)?.setOnClickListener { v ->
            v.animate().alpha(0.85f).scaleX(0.98f).scaleY(0.98f).setDuration(120).start()
            v.postDelayed({
                startActivity(Intent(this, HomeActivity::class.java))
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            }, 130)
        }

        listOf(R.id.title, R.id.logo, R.id.owner, R.id.start).forEachIndexed { i, id ->
            val v = findViewById<View>(id) ?: return@forEachIndexed
            v.alpha = 0f
            v.translationY = 24f
            v.animate().alpha(1f).translationY(0f).setStartDelay((i * 90).toLong()).setDuration(400).start()
        }
    }
}
