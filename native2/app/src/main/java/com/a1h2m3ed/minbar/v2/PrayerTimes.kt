package com.a1h2m3ed.minbar.v2

import java.util.Calendar
import java.util.GregorianCalendar
import java.util.TimeZone
import kotlin.math.*

/** حساب مواقيت الصلاة محليًا بدون إنترنت — طريقة الهيئة المصرية العامة للمساحة. */
object PrayerTimes {
    const val FAJR_ANGLE = 19.5
    const val ISHA_ANGLE = 17.5

    data class Result(val fajr: Int, val sunrise: Int, val dhuhr: Int, val asr: Int, val maghrib: Int, val isha: Int)

    private fun dsin(d: Double) = sin(Math.toRadians(d))
    private fun dcos(d: Double) = cos(Math.toRadians(d))
    private fun dtan(d: Double) = tan(Math.toRadians(d))
    private fun darcsin(x: Double) = Math.toDegrees(asin(x))
    private fun darccos(x: Double) = Math.toDegrees(acos(x))
    private fun darctan2(y: Double, x: Double) = Math.toDegrees(atan2(y, x))
    private fun darccot(x: Double) = Math.toDegrees(atan(1.0 / x))
    private fun fixAngle(a: Double): Double { var v = a % 360.0; if (v < 0) v += 360.0; return v }
    private fun fixHour(a: Double): Double { var v = a % 24.0; if (v < 0) v += 24.0; return v }

    /** يرجع الدقائق من منتصف الليل بالتوقيت المحلي. */
    fun compute(year: Int, month: Int, day: Int, lat: Double, lon: Double, tzHours: Double): Result {
        // اليوم اليولياني
        var y = year
        var m = month
        if (m <= 2) { y -= 1; m += 12 }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        val jd = floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5

        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * dsin(g) + 0.020 * dsin(2 * g))
        val e = 23.439 - 0.00000036 * d
        val ra = fixHour(darctan2(dcos(e) * dsin(l), dcos(l)) / 15.0)
        val decl = darcsin(dsin(e) * dsin(l))
        val eqt = q / 15.0 - ra

        fun timeForAngle(angle: Double, beforeNoon: Boolean): Double {
            val numerator = -dsin(angle) - dsin(decl) * dsin(lat)
            val denominator = dcos(decl) * dcos(lat)
            val ratio = numerator / denominator
            if (ratio > 1.0 || ratio < -1.0) return Double.NaN
            val t = darccos(ratio) / 15.0
            val noon = fixHour(12.0 + tzHours - lon / 15.0 - eqt)
            return fixHour(if (beforeNoon) noon - t else noon + t)
        }

        val noon = fixHour(12.0 + tzHours - lon / 15.0 - eqt)
        val fajr = timeForAngle(FAJR_ANGLE, true)
        val sunrise = timeForAngle(0.833, true)
        val maghrib = timeForAngle(0.833, false)
        val isha = timeForAngle(ISHA_ANGLE, false)

        // العصر: ظل مثل الشيء (مذهب الشافعي)
        val asrAngle = -darccot(1.0 + dtan(abs(lat - decl)))
        val asr = timeForAngle(asrAngle, false)

        fun toMin(h: Double): Int = if (h.isNaN()) -1 else ((h + 0.5 / 60.0) * 60.0).roundToInt()

        return Result(toMin(fajr), toMin(sunrise), toMin(noon), toMin(asr), toMin(maghrib), toMin(isha))
    }

    /** توقيت مصر — المواقيت بتتحسب وتتعرض بتوقيت البلد نفسه مهما كان توقيت الجهاز. */
    val EGYPT: TimeZone = TimeZone.getTimeZone("Africa/Cairo")

    fun computeFor(cal: Calendar, lat: Double, lon: Double, zone: TimeZone = EGYPT): Result {
        val c = Calendar.getInstance(zone).apply {
            timeInMillis = cal.timeInMillis
        }
        val tz = zone.getOffset(c.timeInMillis) / 3600000.0
        return compute(c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH), lat, lon, tz)
    }

    /** المدن الجاهزة (بدون إنترنت). */
    val cities = listOf(
        Triple("القاهرة", 30.0444, 31.2357),
        Triple("الجيزة", 30.0131, 31.2089),
        Triple("الإسكندرية", 31.2001, 29.9187),
        Triple("المنصورة", 31.0409, 31.3785),
        Triple("طنطا", 30.7885, 31.0019),
        Triple("أسيوط", 27.1809, 31.1837),
        Triple("الأقصر", 25.6872, 32.6396),
        Triple("أسوان", 24.0889, 32.8998),
        Triple("بني مزار", 28.5036, 30.8006),
        Triple("المنيا", 28.1099, 30.7503)
    )
}
