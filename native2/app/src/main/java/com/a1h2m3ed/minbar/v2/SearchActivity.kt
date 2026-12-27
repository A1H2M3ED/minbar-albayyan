package com.a1h2m3ed.minbar.v2

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.res.ResourcesCompat
import org.json.JSONObject

/** بحث حقيقي في المشايخ والخطب — بيدي نتيجة واحدة لكل شيخ وكل خطبة. */
class SearchActivity : Activity() {

    private val sheikhNames = mutableListOf<String>()
    private val sheikhYears = mutableListOf<String>()
    private val sermonTitle = mutableListOf<String>()
    private val sermonSheikh = mutableListOf<String>()
    private val sermonIndex = mutableListOf<Int>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_search)

        val kufi = ResourcesCompat.getFont(this, R.font.noto_kufi_regular)
        val d = resources.displayMetrics.density

        findViewById<View>(R.id.search_back)?.setOnClickListener { finish() }

        val root = JSONObject(assets.open("content.json").bufferedReader().use { it.readText() })
        val arr = root.optJSONArray("sheikhs")
        if (arr != null) {
            for (i in 0 until arr.length()) {
                val s = arr.getJSONObject(i)
                sheikhNames.add(s.optString("n"))
                sheikhYears.add(s.optString("y"))
            }
        }
        val sermons = root.optJSONObject("sermons")
        if (sermons != null) {
            val keys = sermons.keys()
            while (keys.hasNext()) {
                val name = keys.next()
                val list = sermons.optJSONArray(name) ?: continue
                for (i in 0 until list.length()) {
                    val o = list.getJSONObject(i)
                    sermonTitle.add(o.optString("t"))
                    sermonSheikh.add(name)
                    sermonIndex.add(i)
                }
            }
        }

        val input = findViewById<EditText>(R.id.search_input)
        input.typeface = kufi
        input.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun afterTextChanged(s: Editable?) { render(s?.toString()?.trim().orEmpty(), kufi, d) }
        })

        render("", kufi, d)
    }

    private fun norm(s: String) = s.replace("أ", "ا").replace("إ", "ا").replace("آ", "ا")
        .replace("ى", "ي").replace("ة", "ه").replace("ـ", "")

    private fun render(q: String, kufi: android.graphics.Typeface?, d: Float) {
        val container = findViewById<LinearLayout>(R.id.search_rows)
        val empty = findViewById<TextView>(R.id.search_empty)
        container?.removeAllViews()
        val query = norm(q)
        var shown = 0

        fun row(title: String, sub: String, onClick: () -> Unit) {
            val box = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER_VERTICAL
                setPaddingRelative((16 * d).toInt(), 0, (16 * d).toInt(), 0)
                background = resources.getDrawable(R.drawable.row_glass, theme)
                layoutParams = LinearLayout.LayoutParams(-1, (66 * d).toInt()).apply {
                    bottomMargin = (10 * d).toInt()
                }
                setOnClickListener { onClick() }
            }
            box.addView(TextView(this).apply {
                text = title; typeface = kufi; setTextColor(0xFFF7F3E8.toInt()); textSize = 15f
            })
            box.addView(TextView(this).apply {
                text = sub; typeface = kufi; setTextColor(0xFFB6C9C1.toInt()); textSize = 11.5f
            })
            container?.addView(box)
            shown++
        }

        for (i in sheikhNames.indices) {
            if (query.isEmpty() || norm(sheikhNames[i]).contains(query)) {
                val idx = i
                row(sheikhNames[i], sheikhYears[i]) {
                    startActivity(Intent(this, SheikhActivity::class.java).putExtra("index", idx))
                }
            }
        }
        for (i in sermonTitle.indices) {
            if (query.isEmpty() || norm(sermonTitle[i]).contains(query) || norm(sermonSheikh[i]).contains(query)) {
                val idx = i
                row(sermonTitle[i], sermonSheikh[i] + " · " + (sermonIndex[i] + 1)) {
                    startActivity(
                        Intent(this, SermonPlayerActivity::class.java)
                            .putExtra("sheikh", sermonSheikh[idx])
                            .putExtra("index", sermonIndex[idx])
                    )
                }
            }
            if (shown >= 40) break
        }
        empty?.visibility = if (shown == 0) View.VISIBLE else View.GONE
        empty?.text = if (q.isEmpty()) "اكتب اسم شيخ أو عنوان خطبة" else "مفيش نتيجة لـ «$q»"
    }
}
