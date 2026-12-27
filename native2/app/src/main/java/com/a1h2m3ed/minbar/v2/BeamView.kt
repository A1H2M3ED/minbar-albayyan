package com.a1h2m3ed.minbar.v2

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.widget.FrameLayout

/** شعاع ضوء ذهبي يعدّي على الشاشة عند الانتقال بين الصفحات (زي الفيديو). */
class BeamView(ctx: Context) : View(ctx) {
    private var progress = -0.45f
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    init {
        setWillNotDraw(false)
    }

    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return
        val band = w * 0.55f
        val cx = progress * (w + band * 2f) - band
        val g = LinearGradient(
            cx - band, 0f, cx + band, 0f,
            intArrayOf(
                Color.TRANSPARENT,
                Color.argb(38, 255, 244, 214),
                Color.argb(64, 255, 248, 226),
                Color.argb(38, 255, 244, 214),
                Color.TRANSPARENT
            ),
            floatArrayOf(0f, 0.35f, 0.5f, 0.65f, 1f),
            Shader.TileMode.CLAMP
        )
        paint.shader = g
        canvas.save()
        canvas.rotate(-18f, w / 2f, h / 2f)
        canvas.drawRect(-w, -h, w * 2f, h * 2f, paint)
        canvas.restore()
    }

    fun sweep(duration: Long = 620L, onDone: (() -> Unit)? = null) {
        val a = ValueAnimator.ofFloat(-0.45f, 1.45f)
        a.duration = duration
        a.interpolator = DecelerateInterpolator(1.4f)
        a.addUpdateListener { progress = it.animatedValue as Float; invalidate() }
        a.addListener(object : android.animation.AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: android.animation.Animator) {
                onDone?.invoke()
            }
        })
        a.start()
    }

    companion object {
        /** يحط الشعاع فوق الشاشة كلها ويمشيه مرة واحدة. */
        fun play(activity: android.app.Activity) {
            val root = activity.findViewById<FrameLayout>(android.R.id.content) ?: return
            val beam = BeamView(activity)
            beam.isClickable = false
            beam.isFocusable = false
            root.addView(beam, FrameLayout.LayoutParams(-1, -1))
            beam.post { beam.sweep(620L) { root.removeView(beam) } }
        }
    }
}
