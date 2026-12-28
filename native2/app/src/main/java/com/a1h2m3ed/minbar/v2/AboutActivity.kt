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

/** عن التطبيق — تصميم من فريم ٤٩.٥ث */
class AboutActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_about)

        val ruqaa = ResourcesCompat.getFont(this, R.font.aref_ruqaa_700)
        val kufi = ResourcesCompat.getFont(this, R.font.noto_kufi_regular)
        val naskh = ResourcesCompat.getFont(this, R.font.noto_naskh_regular)
        val d = resources.displayMetrics.density

        findViewById<TextView>(R.id.about_title)?.typeface =
            ResourcesCompat.getFont(this, R.font.scheherazade_regular)
        findViewById<TextView>(R.id.about_name)?.typeface = ruqaa
        listOf(R.id.about_tagline, R.id.about_version, R.id.about_dev, R.id.about_body,
               R.id.about_sources_head).forEach {
            findViewById<TextView>(it)?.typeface = kufi
        }

        val root = JSONObject(assets.open("content.json").bufferedReader().use { it.readText() })
        findViewById<TextView>(R.id.about_tagline)?.text = "سيرة الإمام محمد متولي الشعراوي ومواقفه"
        findViewById<TextView>(R.id.about_version)?.text = "الإصدار " + ar(root.optInt("version").toString())
        findViewById<TextView>(R.id.about_dev)?.text = "المطور A1H2M3ED"
        findViewById<TextView>(R.id.about_body)?.text =
            "سيرة الإمام محمد متولي الشعراوي للقراءة، ويعمل بدون إنترنت"

        val rows = findViewById<LinearLayout>(R.id.about_rows)
        val credits = listOf(
            Triple("صورة الشيخ أبو إسحاق الحويني", "القناة الرسمية للشيخ، ويكيميديا كومنز — CC BY 3.0", ""),
            Triple("صورة الشيخ محمد راتب النابلسي", "ويكيميديا كومنز — Ayman dhū alghinā · CC BY-SA 4.0", ""),
            Triple("صورة الشيخ محمد بن صالح العثيمين", "ويكيميديا كومنز — CC BY-SA 4.0 · المؤلف غير معروف", ""),
            Triple("صورة الشيخ محمد متولي الشعراوي", "ويكيميديا كومنز — CC0 (مش لازم إسناد)", ""),
            Triple("صورة الشيخ عبد الحميد كشك", "ويكيميديا كومنز — Public domain (مش لازم إسناد)", "")
        )
        for ((title, sub, _) in credits) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding((16 * d).toInt(), (7 * d).toInt(), (16 * d).toInt(), (7 * d).toInt())
                background = resources.getDrawable(R.drawable.row_glass_about, theme)
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = (4 * d).toInt() }
            }
            row.addView(TextView(this).apply {
                text = title
                typeface = naskh
                setTextColor(0xFFFFFBF0.toInt())
                textSize = 17.5f
                gravity = Gravity.RIGHT
                includeFontPadding = false
            })
            row.addView(TextView(this).apply {
                text = sub
                typeface = kufi
                setTextColor(0xFFC6D8CF.toInt())
                textSize = 12.5f
                gravity = Gravity.RIGHT
                setPadding(0, (4 * d).toInt(), 0, 0)
            })
            rows?.addView(row)
        }

        findViewById<View>(R.id.about_back)?.setOnClickListener { finish() }
    }
}
