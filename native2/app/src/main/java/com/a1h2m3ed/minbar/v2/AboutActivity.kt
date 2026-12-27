package com.a1h2m3ed.minbar.v2

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.core.content.res.ResourcesCompat

/** عن التطبيق */
class AboutActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_about)

        val ruqaa = ResourcesCompat.getFont(this, R.font.aref_ruqaa_700)
        val kufi = ResourcesCompat.getFont(this, R.font.noto_kufi_regular)
        findViewById<TextView>(R.id.about_title)?.typeface =
            ResourcesCompat.getFont(this, R.font.scheherazade_regular)
        findViewById<TextView>(R.id.about_name)?.typeface = ruqaa
        findViewById<TextView>(R.id.about_version)?.apply {
            typeface = kufi
            text = "الإصدار 0.1 · A1H2M3ED"
        }
        findViewById<TextView>(R.id.about_body)?.apply {
            typeface = kufi
            text = "تطبيق يجمع سير علماء الأمة وخطبهم المسموعة، بخطوط عربية أصيلة وواجهة هادئة.\n\n" +
                "المحتوى: سير ثمانية من العلماء، وخطب مسموعة تعمل بدون إنترنت.\n\n" +
                "الخطوط: Aref Ruqaa، Noto Kufi Arabic، Amiri Quran.\n" +
                "الصور: ويكيميديا كومنز (CC BY 3.0) والقنوات الرسمية للشيوخ."
        }
        findViewById<View>(R.id.about_back)?.setOnClickListener { finish() }
    }
}
