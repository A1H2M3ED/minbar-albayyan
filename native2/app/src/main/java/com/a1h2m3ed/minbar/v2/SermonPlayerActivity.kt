package com.a1h2m3ed.minbar.v2

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.core.content.res.ResourcesCompat
import org.json.JSONObject

class SermonPlayerActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sermon_player)

        // حركة ١١: كارت المشغّل يدخل من تحت ويكبر شوية
        val card = findViewById<android.view.View>(R.id.player_card)
        card?.alpha = 0f
        card?.translationY = 28f * resources.displayMetrics.density
        card?.scaleX = 0.97f
        card?.scaleY = 0.97f
        card?.animate()?.alpha(1f)?.translationY(0f)?.scaleX(1f)?.scaleY(1f)
            ?.setDuration(420L)?.setStartDelay(80L)?.start()

        // شريط التقدّم: التعبئة الذهبية بتكبر من صفر لنسبتها زي الفيديو
        findViewById<TrackView>(R.id.player_track)?.post {
            findViewById<TrackView>(R.id.player_track)?.growTo(0.32f, 700L)
        }

        val ruqaa = ResourcesCompat.getFont(this, R.font.aref_ruqaa_700)
        val kufi = ResourcesCompat.getFont(this, R.font.noto_kufi_regular)
        val naskh = ResourcesCompat.getFont(this, R.font.noto_naskh_regular)

        findViewById<TextView>(R.id.player_title)?.typeface =
            ResourcesCompat.getFont(this, R.font.scheherazade_regular)
        findViewById<TextView>(R.id.player_sermon)?.typeface = ruqaa
        findViewById<TextView>(R.id.player_meta)?.typeface = kufi
        findViewById<TextView>(R.id.player_chip)?.typeface = kufi
        findViewById<TextView>(R.id.player_text)?.typeface = naskh
        findViewById<View>(R.id.player_back)?.setOnClickListener { finish() }

        val root = JSONObject(assets.open("content.json").bufferedReader().use { it.readText() })
        val sheikh = intent?.getStringExtra("sheikh") ?: "محمد متولي الشعراوي"
        val index = intent?.getIntExtra("index", 0) ?: 0
        val list = root.optJSONObject("sermons")?.optJSONArray(sheikh) ?: return
        val s = list.optJSONObject(index.coerceIn(0, list.length() - 1)) ?: return

        findViewById<TextView>(R.id.player_sermon)?.text = s.optString("t")
        findViewById<TextView>(R.id.player_meta)?.text = sheikh.substringAfterLast(" ") + " · " + ar(s.optInt("d").toString()) + " دقيقة"
        findViewById<TextView>(R.id.player_chip)?.text =
            "✓ متنزلة · " + s.optString("size") + " ميجا · تشتغل بدون إنترنت"
        val body = findViewById<TextView>(R.id.player_text)
        val raw = s.optString("text")
        body?.text = raw
        body?.let { startKaraoke(it, raw, s.optInt("d", 42)) }

        // الصوت من داخل الـAPK (assets/audio/pN.mp3) — بيشتغل بدون إنترنت
        val asset = s.optString("audio").ifEmpty { "audio/p" + (index + 1) + ".mp3" }
        val hasAudio = try { assets.open(asset).close(); true } catch (e: Exception) { false }
        val play = findViewById<TextView>(R.id.player_play)
        if (hasAudio) {
            try {
                val mp = android.media.MediaPlayer()
                try {
                    assets.openFd(asset).use { fd ->
                        mp.setDataSource(fd.fileDescriptor, fd.startOffset, fd.length)
                    }
                } catch (e: Exception) {
                    // لو الـasset مضغوط، ننسخه لكاش وندرجه من المسار
                    val tmp = java.io.File(cacheDir, "p$index.m4a")
                    if (!tmp.exists()) {
                        assets.open(asset).use { i -> tmp.outputStream().use { o -> i.copyTo(o) } }
                    }
                    mp.setDataSource(tmp.absolutePath)
                }
                mp.prepare()
                player = mp
                play?.setOnClickListener {
                    val m = player ?: return@setOnClickListener
                    if (m.isPlaying) { m.pause(); play.text = "▶" }
                    else { m.start(); play.text = "❚❚" }
                }
            } catch (e: Exception) {
                player = null
            }
        }
    }

    private var player: android.media.MediaPlayer? = null

    override fun onDestroy() {
        try { player?.release() } catch (e: Exception) { }
        player = null
        super.onDestroy()
    }

    /** تتبّع الكلمة اللي بتتنطق — التوقيت تقديري (مفيش word timings ولا صوت مرفق). */
    private fun startKaraoke(tv: TextView, text: String, minutes: Int) {
        val ranges = Regex("\\S+").findAll(text).map { intArrayOf(it.range.first, it.range.last + 1) }.toList()
        if (ranges.isEmpty()) return
        val totalMs = minutes.coerceAtLeast(1) * 60_000L
        val weights = ranges.map { it[1] - it[0] + 2 }
        val totalW = weights.sum().toFloat()
        var idx = 0
        val handler = android.os.Handler(android.os.Looper.getMainLooper())
        val step = object : Runnable {
            override fun run() {
                if (isFinishing || isDestroyed) return
                val sp = android.text.SpannableString(text)
                val w = ranges[idx]
                val d = resources.displayMetrics.density
                sp.setSpan(WordHighlight(radius = 6f * d, padH = 4f * d, padV = 2f * d),
                    w[0], w[1], android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                tv.text = sp
                val delay = (totalMs * weights[idx] / totalW).toLong().coerceAtLeast(120L)
                idx = (idx + 1) % ranges.size
                handler.postDelayed(this, delay)
            }
        }
        handler.post(step)
    }
}
