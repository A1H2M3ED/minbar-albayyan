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
            text = sheikhName
        }

        val sermons = root.optJSONObject("sermons")?.optJSONArray(sheikhName) ?: return
        val container = findViewById<LinearLayout>(R.id.sermons_rows)

        for (i in 0 until sermons.length()) {
            val s = sermons.getJSONObject(i)
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding((14 * d).toInt(), 0, (14 * d).toInt(), 0)
                background = resources.getDrawable(R.drawable.glass_row, theme)
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, (72 * d).toInt()
                ).apply { bottomMargin = (10 * d).toInt() }
            }

            val play = TextView(this).apply {
                layoutParams = LinearLayout.LayoutParams((44 * d).toInt(), (44 * d).toInt())
                background = resources.getDrawable(R.drawable.cream_circle, theme)
                gravity = Gravity.CENTER
                text = "▶"
                setTextColor(0xFF14261F.toInt())
                textSize = 16f
            }

            val texts = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                    .apply { marginStart = (12 * d).toInt() }
            }
            texts.addView(TextView(this).apply {
                text = s.optString("t")
                typeface = ruqaa
                setTextColor(0xFFF6DCA4.toInt())
                textSize = 18f
            })
            texts.addView(TextView(this).apply {
                text = s.optString("d") + " دقيقة · " + s.optString("size") + " ميجا"
                typeface = kufi
                setTextColor(0xFFB6C9C1.toInt())
                textSize = 11.5f
            })

            row.addView(play)
            row.addView(texts)
            container?.addView(row)
        }
    }
}
