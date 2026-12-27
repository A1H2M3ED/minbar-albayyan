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
                Ticker.run(260L) { p ->
                    m.alpha = p
                    m.translationX = (1f - p) * 40f * resources.displayMetrics.density
                }
            }
        }

        // لون البلاطة مشتق من لون الكارت اللي وراها (زي الفيديو) بدل لون ثابت
        fun tintTile(id: Int, cardMid: IntArray, d: Float) {
            val v = findViewById<View>(id) ?: return
            val gold = intArrayOf(0xD8, 0xA8, 0x7C)
            val mix = 0.42f
            val r = (cardMid[0] + (gold[0] - cardMid[0]) * mix).toInt()
            val g = (cardMid[1] + (gold[1] - cardMid[1]) * mix).toInt()
            val b = (cardMid[2] + (gold[2] - cardMid[2]) * mix).toInt()
            val bg = android.graphics.drawable.GradientDrawable()
            bg.cornerRadius = 15f * d
            bg.setColor(android.graphics.Color.argb(0x2E, r, g, b))
            bg.setStroke((1.1f * d).toInt(), android.graphics.Color.argb(0x8C, 0x91, 0x64, 0x62))
            v.background = bg
        }
        tintTile(R.id.tile_sheikhs, intArrayOf(0x1B, 0x3D, 0x2E), resources.displayMetrics.density)
        tintTile(R.id.tile_sermons, intArrayOf(0x20, 0x42, 0x34), resources.displayMetrics.density)

        // البحث
        findViewById<View>(R.id.home_search_btn)?.setOnClickListener {
            startActivity(Intent(this, SearchActivity::class.java))
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }

        // صفوف القائمة
        findViewById<View>(R.id.menu_about)?.setOnClickListener {
            startActivity(Intent(this, AboutActivity::class.java))
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }
        findViewById<View>(R.id.menu_contact)?.setOnClickListener {
            try {
                startActivity(Intent(Intent.ACTION_SENDTO, android.net.Uri.parse("mailto:ahsal126g@gmail.com")).apply {
                    putExtra(Intent.EXTRA_SUBJECT, "منبر البيان")
                })
            } catch (e: Exception) {
                android.widget.Toast.makeText(this, "مفيش تطبيق بريد على الجهاز", android.widget.Toast.LENGTH_SHORT).show()
            }
        }
        findViewById<View>(R.id.menu_whatsapp)?.setOnClickListener {
            try {
                startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://wa.me/201553250490")))
            } catch (e: Exception) {
                android.widget.Toast.makeText(this, "مفيش واتساب على الجهاز", android.widget.Toast.LENGTH_SHORT).show()
            }
        }
        findViewById<View>(R.id.menu_refresh)?.setOnClickListener {
            android.widget.Toast.makeText(this, "المحتوى محدَّث — الخطب الموجودة أوفلاين", android.widget.Toast.LENGTH_SHORT).show()
        }
        findViewById<View>(R.id.menu_favorites)?.setOnClickListener {
            android.widget.Toast.makeText(this, "المحفوظات جاية في التحديث الجاي", android.widget.Toast.LENGTH_SHORT).show()
        }

        findViewById<View>(R.id.row_sheikhs)?.setOnClickListener {
            startActivity(Intent(this, SheikhsActivity::class.java))
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }

        findViewById<View>(R.id.row_sermons)?.setOnClickListener {
            startActivity(Intent(this, SermonsSheikhsActivity::class.java))
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }

        // حركة دخول الرئيسية زي الفيديو (Choreographer: بتشتغل حتى لو حركات الجهاز مقفولة)
        val d = resources.displayMetrics.density
        val title = findViewById<View>(R.id.home_title)
        val verse = findViewById<View>(R.id.verse_card)
        val verseText = findViewById<View>(R.id.verse_text)
        val verseRef = findViewById<View>(R.id.verse_ref)
        val rows = listOfNotNull(findViewById<View>(R.id.row_sheikhs), findViewById<View>(R.id.row_sermons))

        title?.alpha = 0f
        verse?.alpha = 0f
        verse?.scaleX = 0.92f
        verse?.scaleY = 0.92f
        verseText?.alpha = 0f
        verseText?.translationY = 14f * d
        verseRef?.alpha = 0f
        rows.forEach { it.alpha = 0f; it.translationY = 34f * d }

        Ticker.run(420L) { p ->
            title?.alpha = p
            title?.translationY = (1f - p) * -10f * d
        }
        Ticker.run(520L, 140L) { p ->
            verse?.alpha = p
            verse?.scaleX = 0.92f + 0.08f * p
            verse?.scaleY = 0.92f + 0.08f * p
        }
        Ticker.run(520L, 360L) { p ->
            verseText?.alpha = p
            verseText?.translationY = (1f - p) * 14f * d
        }
        Ticker.run(380L, 560L) { p -> verseRef?.alpha = p }
        rows.forEachIndexed { i, v ->
            Ticker.run(460L, 520L + i * 160L) { p ->
                v.alpha = p
                v.translationY = (1f - p) * 34f * d
            }
        }
    }

    override fun onResume() {
        super.onResume()
        BeamView.play(this)
    }
}
