package com.a1h2m3ed.minbar.v2

import android.app.Activity
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.res.ResourcesCompat
import org.json.JSONObject

/** صفحة الشيخ — Views، مقاساتها من SPEC.md (صورة ١٨٦dp عند ٣٦dp، كروت 20dp) */
class SheikhActivity : Activity() {

    private val sectionTitles = listOf(
        "born" to "المولد والنشأة",
        "edu" to "التعليم والعمل",
        "died" to "الوفاة",
        "works" to "الأعمال"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sheikh)

        val ruqaa = ResourcesCompat.getFont(this, R.font.aref_ruqaa_700)
        val kufi = ResourcesCompat.getFont(this, R.font.noto_kufi_regular)
        val naskh = ResourcesCompat.getFont(this, R.font.noto_naskh_regular)
        val d = resources.displayMetrics.density

        val index = intent?.getIntExtra("index", 0) ?: 0
        val root = JSONObject(assets.open("content.json").bufferedReader().use { it.readText() })
        val arr = root.optJSONArray("sheikhs") ?: return
        val s = arr.getJSONObject(index.coerceIn(0, arr.length() - 1))

        findViewById<TextView>(R.id.sheikh_page_title)?.typeface =
            ResourcesCompat.getFont(this, R.font.scheherazade_regular)
        findViewById<TextView>(R.id.sheikh_name)?.apply {
            text = s.optString("n")
            typeface = ruqaa
        }
        findViewById<TextView>(R.id.sheikh_years)?.apply {
            text = s.optString("short").ifBlank { s.optString("y") }
            typeface = kufi
        }

        val photo = findViewById<ImageView>(R.id.sheikh_photo)
        val resName = s.optString("img").substringAfterLast('/').substringBeforeLast('.')
        val circleId = resources.getIdentifier("circle_$resName", "drawable", packageName)
        val resId = if (circleId != 0) circleId else resources.getIdentifier(resName, "drawable", packageName)
        photo?.clipToOutline = true
        photo?.outlineProvider = android.view.ViewOutlineProvider.BACKGROUND
        if (resId != 0) {
            photo?.setImageResource(resId)
        } else {
            photo?.visibility = View.INVISIBLE
        }

        // حركة صفحة الشيخ زي الفيديو: الدايرة تكبر ٨٠→١٠٠٪ والكروت تطلع من تحت بالتتابع
        photo?.alpha = 0f
        photo?.scaleX = 0.8f
        photo?.scaleY = 0.8f
        photo?.animate()?.alpha(1f)?.scaleX(1f)?.scaleY(1f)?.setDuration(420L)?.start()

        // حركة ٨: الحلقة الذهبية بتلف مرة وتظهر مع الدايرة
        val ring = findViewById<View>(R.id.sheikh_ring)
        ring?.alpha = 0f
        ring?.rotation = -60f
        ring?.animate()?.alpha(1f)?.rotation(0f)?.setDuration(720L)?.start()

        val container = findViewById<LinearLayout>(R.id.sheikh_sections)
        var idx = 0
        sectionTitles.forEach { (key, title) ->
            val body = s.optString(key, "")
            if (body.isBlank()) return@forEach
            val c = card(title, body, d)
            container?.addView(c)
            c.alpha = 0f
            c.translationY = 20f * d
            c.animate().alpha(1f).translationY(0f)
                .setStartDelay(260L + idx * 110L).setDuration(380L).start()
            idx++
        }

        findViewById<View>(R.id.sheikh_back)?.setOnClickListener { finish() }
    }

    private fun card(title: String, body: String, d: Float): View {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding((16 * d).toInt(), (16 * d).toInt(), (16 * d).toInt(), (16 * d).toInt())
            background = resources.getDrawable(R.drawable.card_glass, theme)
        }
        val lp = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = (19 * d).toInt() }
        card.layoutParams = lp

        val heading = TextView(this).apply {
            text = title
            typeface = ResourcesCompat.getFont(this@SheikhActivity, R.font.noto_naskh_regular)
            setTextColor(Color.parseColor("#EBDCB4"))
            textSize = 15f
            gravity = Gravity.RIGHT
        }
        val content = TextView(this).apply {
            text = body
            typeface = ResourcesCompat.getFont(this@SheikhActivity, R.font.noto_naskh_regular)
            setTextColor(Color.parseColor("#f3f7f5"))
            textSize = 13.5f
            setLineSpacing(0f, 1.25f)
            setPadding(0, (8 * d).toInt(), 0, 0)
        }
        card.addView(heading)
        card.addView(content)
        return card
    }

    override fun onResume() {
        super.onResume()
        BeamView.play(this)
    }
}
