package com.a1h2m3ed.minbar.v2

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View

/**
 * السبلاش: خلفية = فريم الفيديو نفسه (تدرّج + هالة + النصوص زي الفيديو بالحرف)،
 * وفوقه زر «ابدأ» حقيقي شفاف في مكانه المقاس (694–748dp، 214×58dp).
 */
class SplashActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        findViewById<android.widget.TextView>(R.id.splash_title)?.typeface =
            androidx.core.content.res.ResourcesCompat.getFont(this, R.font.scheherazade_regular)

        val bg = findViewById<View>(R.id.splash_bg)
        bg.alpha = 0f
        bg.animate().alpha(1f).setDuration(500).start()

        findViewById<View>(R.id.start)?.setOnClickListener { v ->
            v.animate().alpha(0.85f).scaleX(0.98f).scaleY(0.98f).setDuration(120).start()
            v.postDelayed({
                startActivity(Intent(this, HomeActivity::class.java))
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            }, 130)
        }
    }
}
