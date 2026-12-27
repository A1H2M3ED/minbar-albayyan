package com.a1h2m3ed.minbar.v2

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Shader
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.core.content.res.ResourcesCompat

/** الشاشة الرئيسية — Views، مقاساتها من SPEC.md */
class HomeActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        val ruqaa = ResourcesCompat.getFont(this, R.font.aref_ruqaa_700)
        val kufi = ResourcesCompat.getFont(this, R.font.noto_kufi_regular)
        findViewById<TextView>(R.id.home_title)?.typeface =
            ResourcesCompat.getFont(this, R.font.scheherazade_regular)
        val naskh = ResourcesCompat.getFont(this, R.font.noto_naskh_regular)
        findViewById<TextView>(R.id.row_sheikhs_title)?.apply { typeface = kufi; textScaleX = 1.06f }
        findViewById<TextView>(R.id.row_sermons_title)?.apply { typeface = kufi; textScaleX = 1.06f }
        findViewById<TextView>(R.id.verse_text)?.typeface =
            ResourcesCompat.getFont(this, R.font.amiri_quran)
        findViewById<TextView>(R.id.verse_ref)?.typeface = kufi

        // الآية زي الفيديو: سطر واحد قصير (الذاريات ٥٥)
        runCatching {
            val root = org.json.JSONObject(assets.open("content.json").bufferedReader().use { it.readText() })
            val ayat = root.optJSONArray("ayat")
            if (ayat != null && ayat.length() > 0) {
                val v = ayat.optJSONObject(ayat.length() - 1) ?: return@runCatching
                findViewById<TextView>(R.id.verse_text)?.text = v.optString("text")
                findViewById<TextView>(R.id.verse_ref)?.text = v.optString("ref")
            }
        }

        findViewById<TextView>(R.id.home_menu_owner)?.let { owner ->
            owner.typeface = ruqaa
            // تدرج الاسم الذهبي زي الفيديو: فاتح فوق (242,229,186) → غامق تحت (191,152,73)
            owner.post {
                val fm = owner.paint.fontMetrics
                owner.paint.shader = LinearGradient(
                    0f, fm.ascent, 0f, fm.descent,
                    intArrayOf(Color.rgb(255, 250, 220), Color.rgb(228, 192, 116), Color.rgb(218, 178, 100)),
                    floatArrayOf(0f, 0.45f, 1f),
                    Shader.TileMode.CLAMP
                )
                owner.invalidate()
            }
        }
        val menu = findViewById<View>(R.id.home_menu)
        findViewById<View>(R.id.home_menu_btn)?.setOnClickListener {
            val m = menu ?: return@setOnClickListener
            if (m.visibility == View.VISIBLE) {
                m.animate().alpha(0f).translationX(28f * resources.displayMetrics.density)
                    .setDuration(180L).withEndAction { m.visibility = View.GONE }.start()
            } else {
                m.visibility = View.VISIBLE
                m.alpha = 0f
                m.translationX = 40f * resources.displayMetrics.density
                m.animate().alpha(1f).translationX(0f).setDuration(250L).start()
            }
        }

        findViewById<View>(R.id.row_sheikhs)?.setOnClickListener {
            startActivity(Intent(this, SheikhsActivity::class.java))
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }

        findViewById<View>(R.id.row_sermons)?.setOnClickListener {
            startActivity(Intent(this, SermonsSheikhsActivity::class.java))
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }

        // حركة دخول الرئيسية زي الفيديو: العنوان fade، كارت الآية يكبر ٩٥→١٠٠٪، والكارتين من تحت بالتتابع
        val d = resources.displayMetrics.density
        findViewById<View>(R.id.home_title)?.let { t ->
            t.alpha = 0f
            t.animate().alpha(1f).setDuration(300L).start()
        }
        findViewById<View>(R.id.verse_card)?.let { c ->
            c.alpha = 0f
            c.scaleX = 0.95f
            c.scaleY = 0.95f
            c.animate().alpha(1f).scaleX(1f).scaleY(1f)
                .setStartDelay(120L).setDuration(420L).start()
        }
        listOf(R.id.row_sheikhs, R.id.row_sermons).forEachIndexed { i, id ->
            val v = findViewById<View>(id) ?: return@forEachIndexed
            v.alpha = 0f
            v.translationY = 26f * d
            v.animate().alpha(1f).translationY(0f)
                .setStartDelay(420L + i * 120L)
                .setDuration(420L)
                .start()
        }
    }

    override fun onResume() {
        super.onResume()
        BeamView.play(this)
    }
}
