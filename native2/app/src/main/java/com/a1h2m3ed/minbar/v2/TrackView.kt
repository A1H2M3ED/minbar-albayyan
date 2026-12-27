package com.a1h2m3ed.minbar.v2

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import android.view.animation.DecelerateInterpolator

/** شريط تقدّم المشغّل: خط رمادي + تعبئة ذهبية + مقبض، والتعبئة بتكبر زي الفيديو. */
class TrackView @JvmOverloads constructor(
    ctx: Context, attrs: AttributeSet? = null, defStyle: Int = 0
) : View(ctx, attrs, defStyle) {

    private val base = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#3C5A4A") }
    private val gold = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#E9C87A") }
    private val knob = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F6E3B4") }
    private val dens = resources.displayMetrics.density

    var fraction = 0.32f
        set(v) { field = v.coerceIn(0f, 1f); invalidate() }

    private val lineH = 3f * dens
    private val knobR = 5.5f * dens
    private val pad = 6f * dens

    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat()
        val cy = height / 2f
        val left = pad
        val right = w - pad
        if (right <= left) return
        val r = lineH / 2f
        canvas.drawRoundRect(left, cy - r, right, cy + r, r, r, base)
        // التعبئة تبدأ من اليمين (RTL) زي الفيديو
        val fillW = (right - left) * fraction
        val fx = right - fillW
        if (fillW > 0f) canvas.drawRoundRect(fx, cy - r, right, cy + r, r, r, gold)
        canvas.drawCircle(fx, cy, knobR, knob)
    }

    /** التعبئة تكبر من صفر لنسبتها في ٧٠٠ms عند فتح الشاشة. */
    fun growTo(target: Float = fraction, duration: Long = 700L) {
        val end = target
        val a = ValueAnimator.ofFloat(0f, end)
        a.duration = duration
        a.interpolator = DecelerateInterpolator(1.2f)
        a.addUpdateListener { fraction = it.animatedValue as Float }
        a.start()
    }
}
