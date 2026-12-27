package com.a1h2m3ed.minbar.v2

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.res.ResourcesCompat
import org.json.JSONObject

/** قائمة الخطب — صفوف ٣٥٢×٧٢dp بزرار تشغيل */
internal fun ar(s: String): String {
    val d = charArrayOf('٠','١','٢','٣','٤','٥','٦','٧','٨','٩')
    return s.map { if (it in '0'..'9') d[it - '0'] else it }.joinToString("")
}

class SermonsActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sermons)

        val ruqaa = ResourcesCompat.getFont(this, R.font.aref_ruqaa_700)
        val kufi = ResourcesCompat.getFont(this, R.font.noto_kufi_regular)
        val d = resources.displayMetrics.density

        findViewById<TextView>(R.id.sermons_title)?.typeface =
            ResourcesCompat.getFont(this, R.font.scheherazade_regular)
        findViewById<View>(R.id.sermons_back)?.setOnClickListener { finish() }

        val root = JSONObject(assets.open("content.json").bufferedReader().use { it.readText() })
        val sheikhName = intent?.getStringExtra("sheikh")
            ?: root.optJSONArray("sheikhs")?.getJSONObject(0)?.optString("n") ?: ""
        findViewById<TextView>(R.id.sermons_sub)?.apply {
            typeface = kufi
            text = sheikhName.substringAfterLast(" ") + " · " + ar(((root.optJSONObject("sermons")?.optJSONArray(sheikhName)?.length() ?: 0)).toString()) + " خطب"
        }

        val sermons = root.optJSONObject("sermons")?.optJSONArray(sheikhName) ?: return
        val container = findViewById<LinearLayout>(R.id.sermons_rows)

        for (i in 0 until sermons.length()) {
            val s = sermons.getJSONObject(i)
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding((16 * d).toInt(), 0, (16 * d).toInt(), 0)
                background = resources.getDrawable(R.drawable.row_glass, theme)
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, (77 * d).toInt()
                ).apply { bottomMargin = (16 * d).toInt() }
                isClickable = true
            }

            val status = TextView(this).apply {
                layoutParams = LinearLayout.LayoutParams((33 * d).toInt(), (33 * d).toInt())
                background = resources.getDrawable(R.drawable.ctrl_small, theme)
                gravity = Gravity.CENTER
                text = if (i == 0) "✓" else "٠"
                setTextColor(0xFFCFE0D6.toInt())
                textSize = 13f
            }

            val texts = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER_VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                    .apply { marginStart = (14 * d).toInt(); marginEnd = (14 * d).toInt() }
            }
            texts.addView(TextView(this).apply {
                text = s.optString("t")
                typeface = ruqaa
                setTextColor(0xFFF6EFDD.toInt())
                textSize = 22f
                includeFontPadding = false
            })
            texts.addView(TextView(this).apply {
                text = ar(s.optString("d")) + " دقيقة · " + s.optString("size") + " ميجا"
                typeface = kufi
                setTextColor(0xFFB6C9C1.toInt())
                textSize = 12f
            })

            val play = TextView(this).apply {
                layoutParams = LinearLayout.LayoutParams((46 * d).toInt(), (46 * d).toInt())
                background = resources.getDrawable(R.drawable.play_gold, theme)
                gravity = Gravity.CENTER
                text = "▶"
                setTextColor(0xFF14261F.toInt())
                textSize = 15f
            }

            row.addView(play)
            row.addView(texts)
            row.addView(status)
            row.setOnClickListener {
                startActivity(
                    android.content.Intent(this, SermonPlayerActivity::class.java)
                        .putExtra("sheikh", sheikhName)
                        .putExtra("index", i)
                )
            }
            container?.addView(row)
            // stagger: كل صف يدخل من تحت بعد اللي قبله
            val d = resources.displayMetrics.density
            row.alpha = 0f
            row.translationY = 18f * d
            Ticker.run(340L, 60L + i * 55L) { p ->
                row.alpha = p
                row.translationY = (1f - p) * 18f * d
            }
        }
    }
}
