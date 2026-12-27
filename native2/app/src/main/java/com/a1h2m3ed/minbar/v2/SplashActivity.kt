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

        // السبلاش: الخلفية بتظهر وتكبر شوية (١.٠٤ → ١)، وزرار «ابدأ» بيطلع من تحت بعدها.
        val bg = findViewById<View>(R.id.splash_bg)
        bg.alpha = 0f
        bg.scaleX = 1.06f
        bg.scaleY = 1.06f
        Ticker.run(760L) { p ->
            bg.alpha = p
            bg.scaleX = 1.06f - 0.06f * p
            bg.scaleY = 1.06f - 0.06f * p
        }

        val startBtn = findViewById<View>(R.id.start)
        startBtn.alpha = 0f
        startBtn.translationY = 24f * resources.displayMetrics.density
        Ticker.run(460L, 660L) { p ->
            startBtn.alpha = p
            startBtn.translationY = (1f - p) * 24f * resources.displayMetrics.density
        }

        findViewById<View>(R.id.start)?.setOnClickListener { v ->
            v.animate().alpha(0.85f).scaleX(0.98f).scaleY(0.98f).setDuration(120).start()
            v.postDelayed({
                startActivity(Intent(this, HomeActivity::class.java))
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            }, 130)
        }
    }
}
