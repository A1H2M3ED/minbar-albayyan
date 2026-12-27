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

        // لمعة الشعار: شريط بيلف على الدايرة كل ٢.٦ ثانية
        val gloss = findViewById<View>(R.id.splash_gloss)
        val boxW = 210f * resources.displayMetrics.density
        gloss?.let { g ->
            fun sweep() {
                g.translationX = -boxW
                Ticker.run(1500L, 0L) { p -> g.translationX = -boxW + 2f * boxW * p }
                g.postDelayed({ if (!isFinishing) sweep() }, 2600L)
            }
            g.postDelayed({ sweep() }, 900L)
        }

        // الآيات: تظهر واحدة واحدة وتتغير كل ٣.٤ ثانية
        val verseView = findViewById<android.widget.TextView>(R.id.splash_verse)
        val ayat = try {
            val root = org.json.JSONObject(assets.open("content.json").bufferedReader().use { it.readText() })
            val arr = root.optJSONArray("splashAyat") ?: root.optJSONArray("ayat")
            val list = mutableListOf<String>()
            if (arr != null) for (i in 0 until arr.length()) list.add(arr.getJSONObject(i).optString("text"))
            list
        } catch (e: Exception) { mutableListOf<String>() }
        verseView?.typeface =
            androidx.core.content.res.ResourcesCompat.getFont(this, R.font.noto_naskh_regular)
        if (ayat.isNotEmpty()) {
            var idx = 0
            val d = resources.displayMetrics.density
            fun showVerse() {
                val v = verseView ?: return
                v.text = ayat[idx % ayat.size]
                v.alpha = 0f
                v.translationY = 10f * d
                Ticker.run(560L) { p ->
                    v.alpha = p
                    v.translationY = (1f - p) * 10f * d
                }
                v.postDelayed({
                    if (isFinishing) return@postDelayed
                    Ticker.run(420L) { p -> v.alpha = 1f - p }
                    v.postDelayed({ if (!isFinishing) { idx++; showVerse() } }, 520L)
                }, 3400L)
            }
            showVerse()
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
