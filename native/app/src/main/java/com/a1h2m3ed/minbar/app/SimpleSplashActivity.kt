package com.a1h2m3ed.minbar.app

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.core.content.res.ResourcesCompat

/**
 * نسخة تشخيصية: Activity واحدة، Views عادية، من غير Compose ولا navigation.
 */
class SimpleSplashActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_simple)

        val ruqaa = ResourcesCompat.getFont(this, R.font.aref_ruqaa_700)
        val kufi = ResourcesCompat.getFont(this, R.font.noto_kufi_arabic_regular)
        findViewById<TextView>(R.id.simple_title)?.typeface = ruqaa
        findViewById<TextView>(R.id.simple_owner)?.typeface = kufi
        findViewById<TextView>(R.id.simple_start)?.typeface = kufi

        listOf(R.id.simple_title, R.id.simple_logo, R.id.simple_owner, R.id.simple_start)
            .forEachIndexed { i, id ->
                val v = findViewById<View>(id) ?: return@forEachIndexed
                v.alpha = 0f
                v.translationY = 24f
                v.animate().alpha(1f).translationY(0f)
                    .setStartDelay((i * 90).toLong())
                    .setDuration(400)
                    .start()
            }
    }
}
