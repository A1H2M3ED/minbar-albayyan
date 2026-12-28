package com.a1h2m3ed.minbar.v2

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.pm.PackageManager
import android.location.LocationManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.res.ResourcesCompat
import java.util.Calendar

/** مواقيت الصلاة — حساب محلي بدون إنترنت (طريقة الهيئة المصرية). */
class PrayerActivity : Activity() {

    private var lat = 30.0444
    private var lon = 31.2357
    private var city = "القاهرة"
    private val handler = Handler(Looper.getMainLooper())
    private var tick: Runnable? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_prayer)

        val kufi = ResourcesCompat.getFont(this, R.font.noto_kufi_regular)
        val d = resources.displayMetrics.density

        val prefs = getSharedPreferences("prayer", MODE_PRIVATE)
        city = prefs.getString("city", "القاهرة") ?: "القاهرة"
        lat = prefs.getFloat("lat", 30.0444f).toDouble()
        lon = prefs.getFloat("lon", 31.2357f).toDouble()

        findViewById<View>(R.id.prayer_back)?.setOnClickListener { finish() }
        findViewById<TextView>(R.id.prayer_city)?.apply { typeface = kufi }
        findViewById<TextView>(R.id.prayer_city_btn)?.setOnClickListener { pickCity() }

        render(kufi, d)
    }

    private fun pickCity() {
        val names = PrayerTimes.cities.map { it.first }.toMutableList()
        names.add("موقعي الحالي")
        AlertDialog.Builder(this)
            .setTitle("اختار المدينة")
            .setItems(names.toTypedArray()) { _, i ->
                if (i < PrayerTimes.cities.size) {
                    val c = PrayerTimes.cities[i]
                    city = c.first; lat = c.second; lon = c.third
                    save()
                } else {
                    useLocation()
                }
            }
            .show()
    }

    private fun useLocation() {
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION), 7)
            return
        }
        val lm = getSystemService(LOCATION_SERVICE) as LocationManager
        val loc = try {
            lm.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                ?: lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
        } catch (e: SecurityException) { null }
        if (loc != null) {
            lat = loc.latitude; lon = loc.longitude; city = "موقعي الحالي"; save()
        } else {
            android.widget.Toast.makeText(this, "مش لاقي موقع — افتح الـGPS أو اختار مدينة", android.widget.Toast.LENGTH_LONG).show()
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 7) useLocation()
    }

    private fun save() {
        getSharedPreferences("prayer", MODE_PRIVATE).edit()
            .putString("city", city).putFloat("lat", lat.toFloat()).putFloat("lon", lon.toFloat()).apply()
        render(ResourcesCompat.getFont(this, R.font.noto_kufi_regular), resources.displayMetrics.density)
    }

    private fun render(kufi: android.graphics.Typeface?, d: Float) {
        findViewById<TextView>(R.id.prayer_city)?.text = city
        val cal = Calendar.getInstance(PrayerTimes.EGYPT)
        val t = PrayerTimes.computeFor(cal, lat, lon)

        val rows = listOf(
            "الفجر" to t.fajr, "الشروق" to t.sunrise, "الظهر" to t.dhuhr,
            "العصر" to t.asr, "المغرب" to t.maghrib, "العشاء" to t.isha
        )
        val container = findViewById<LinearLayout>(R.id.prayer_rows)
        container?.removeAllViews()
        rows.forEachIndexed { i, (name, minutes) ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPaddingRelative((16 * d).toInt(), 0, (16 * d).toInt(), 0)
                background = resources.getDrawable(R.drawable.row_glass, theme)
                layoutParams = LinearLayout.LayoutParams(-1, (62 * d).toInt()).apply { bottomMargin = (10 * d).toInt() }
            }
            row.addView(TextView(this).apply {
                text = name; typeface = kufi; setTextColor(0xFFF7F3E8.toInt()); textSize = 15f
                layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
            })
            row.addView(TextView(this).apply {
                text = fmt(minutes); typeface = kufi; setTextColor(0xFFE4CE9A.toInt()); textSize = 15f
            })
            container?.addView(row)
            row.alpha = 0f
            Ticker.run(320L, 60L + i * 45L) { p -> row.alpha = p }
        }

        tick?.let { handler.removeCallbacks(it) }
        tick = object : Runnable {
            override fun run() {
                updateNext(rows)
                handler.postDelayed(this, 1000L)
            }
        }
        handler.post(tick!!)
    }

    private fun updateNext(rows: List<Pair<String, Int>>) {
        val now = Calendar.getInstance(PrayerTimes.EGYPT)
        val mins = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
        val upcoming = rows.drop(1).firstOrNull { it.second > mins } ?: rows[1]
        val diff = if (upcoming.second > mins) upcoming.second - mins else (24 * 60 - mins) + upcoming.second
        findViewById<TextView>(R.id.prayer_next)?.text = "الصلاة القادمة · " + upcoming.first
        findViewById<TextView>(R.id.prayer_next_time)?.text = fmt(upcoming.second)
        findViewById<TextView>(R.id.prayer_countdown)?.text =
            "باقي " + ar((diff / 60).toString()) + " ساعة و" + ar((diff % 60).toString()) + " دقيقة"
    }

    private fun fmt(minutes: Int): String {
        if (minutes < 0) return "—"
        val h = minutes / 60; val m = minutes % 60
        return ar(String.format("%02d:%02d", h, m))
    }

    override fun onDestroy() {
        tick?.let { handler.removeCallbacks(it) }
        super.onDestroy()
    }
}
