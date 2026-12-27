package com.a1h2m3ed.minbar.v2

import android.app.Activity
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
        listOf(R.id.title, R.id.logo, R.id.owner, R.id.start).forEachIndexed { i, id ->
            val v = findViewById<View>(id) ?: return@forEachIndexed
            v.alpha = 0f
            v.translationY = 24f
            v.animate().alpha(1f).translationY(0f).setStartDelay((i * 90).toLong()).setDuration(400).start()
        }
    }
}
