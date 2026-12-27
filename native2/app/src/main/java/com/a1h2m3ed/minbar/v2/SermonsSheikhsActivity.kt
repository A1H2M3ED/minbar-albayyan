package com.a1h2m3ed.minbar.v2

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.res.ResourcesCompat
import org.json.JSONArray

/** الخطب — اختيار الشيخ (نفس شكل قائمة المشايخ، عنوان «الخطب») زي الفيديو 26.44–35.64ث */
class SermonsSheikhsActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sheikhs)

        val ruqaa = ResourcesCompat.getFont(this, R.font.aref_ruqaa_700)
        val kufi = ResourcesCompat.getFont(this, R.font.noto_kufi_regular)
        val d = resources.displayMetrics.density

        findViewById<TextView>(R.id.list_title)?.apply {
            typeface = ResourcesCompat.getFont(this@SermonsSheikhsActivity, R.font.scheherazade_regular)
            text = "الخطب"
        }
        findViewById<TextView>(R.id.list_sub)?.text = "ثمانية من أهل العلم · خطب ودروس صوتية"
        findViewById<android.view.View>(R.id.list_back)?.setOnClickListener { exitWithStagger() }

        val root = org.json.JSONObject(assets.open("content.json").bufferedReader().use { it.readText() })
        val arr: JSONArray = root.optJSONArray("sheikhs") ?: return
        val container = findViewById<LinearLayout>(R.id.list_rows)

        for (i in 0 until arr.length()) {
            val s = arr.getJSONObject(i)
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPaddingRelative((16 * d).toInt(), 0, (12 * d).toInt(), 0)
                background = resources.getDrawable(R.drawable.row_glass, theme)
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, (76 * d).toInt()
                ).apply { bottomMargin = (12 * d).toInt() }
            }

            val avatarName = s.optString("img").substringAfterLast('/').substringBeforeLast('.')
            val circleId = resources.getIdentifier("circle_$avatarName", "drawable", packageName)
            val avatarId = if (circleId != 0) circleId else resources.getIdentifier(avatarName, "drawable", packageName)
            val avatar: android.view.View = if (avatarId != 0) {
                ImageView(this).apply {
                    layoutParams = LinearLayout.LayoutParams((46 * d).toInt(), (46 * d).toInt())
                    scaleType = ImageView.ScaleType.CENTER_CROP
                    setImageResource(avatarId)
                    clipToOutline = true
                    outlineProvider = android.view.ViewOutlineProvider.BACKGROUND
                }
            } else {
                TextView(this).apply {
                    layoutParams = LinearLayout.LayoutParams((46 * d).toInt(), (46 * d).toInt())
                    background = resources.getDrawable(R.drawable.cream_circle, theme)
                    gravity = Gravity.CENTER
                    typeface = ruqaa
                    setTextColor(0xFF14261F.toInt())
                    textSize = 20f
                    text = s.optString("n").trim().take(1)
                }
            }

            val texts = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                    .apply { marginStart = (12 * d).toInt() }
            }
            texts.addView(TextView(this).apply {
                text = s.optString("n")
                typeface = ruqaa
                setTextColor(0xFFF3F7F5.toInt())
                textSize = 19f
            })
            texts.addView(TextView(this).apply {
                val count = root.optJSONObject("sermons")?.optJSONArray(s.optString("n"))?.length() ?: 0
                text = s.optString("short")  // زي الفيديو: الدور والسنين بس، من غير عدد الخطب
                typeface = kufi
                setTextColor(0xFFB6C9C1.toInt())
                textSize = 11.5f
            })

            val chevron = ImageView(this).apply {
                layoutParams = LinearLayout.LayoutParams((16 * d).toInt(), (16 * d).toInt())
                setImageResource(R.drawable.ic_chevron_left)
                scaleType = ImageView.ScaleType.FIT_CENTER
            }

            row.addView(avatar); row.addView(texts); row.addView(chevron)
            row.setOnClickListener {
                startActivity(
                    Intent(this, SermonsActivity::class.java).putExtra("sheikh", s.optString("n"))
                )
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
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

    private var leaving = false

    /** حركة ١٣: الرجوع بتتابع معاكس — آخر صف يخرج الأول. */
    private fun exitWithStagger() {
        if (leaving) return
        leaving = true
        val container = findViewById<android.view.ViewGroup>(R.id.list_rows)
        val rows = container?.childCount ?: 0
        if (rows == 0) { finish(); return }
        val d = resources.displayMetrics.density
        for (i in 0 until rows) {
            val row = container?.getChildAt(i) ?: continue
            row.animate().alpha(0f).translationY(-14f * d)
                .setStartDelay((rows - 1 - i) * 28L).setDuration(180L).start()
        }
        container?.postDelayed({ finish() }, (rows - 1) * 28L + 190L)
    }
}
