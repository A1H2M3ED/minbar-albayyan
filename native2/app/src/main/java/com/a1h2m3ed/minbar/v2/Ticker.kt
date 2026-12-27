package com.a1h2m3ed.minbar.v2

import android.os.SystemClock
import android.view.Choreographer
import kotlin.math.min

/**
 * محرّك حركة بيعتمد على إطارات الشاشة (Choreographer) بدل ViewPropertyAnimator،
 * عشان الحركة تشتغل حتى لو "مدة حركة الرسوم" في إعدادات الجهاز على صفر.
 */
object Ticker {
    /** لما تكون true (زي وقت تصوير الشاشات) الحركة بتتخطى والقيمة النهائية بتتحط فورًا. */
    var instant = false

    fun run(durationMs: Long, delayMs: Long = 0L, onUpdate: (Float) -> Unit, onEnd: (() -> Unit)? = null) {
        if (instant) { onUpdate(1f); onEnd?.invoke(); return }
        val start = SystemClock.uptimeMillis() + delayMs
        val c = Choreographer.getInstance()
        val cb = object : Choreographer.FrameCallback {
            override fun doFrame(frameTime: Long) {
                val now = SystemClock.uptimeMillis()
                if (now < start) { c.postFrameCallback(this); return }
                val t = min(1f, (now - start).toFloat() / durationMs.toFloat())
                onUpdate(easeOut(t))
                if (t < 1f) c.postFrameCallback(this) else onEnd?.invoke()
            }
        }
        c.postFrameCallback(cb)
    }

    fun easeOut(t: Float): Float = 1f - (1f - t) * (1f - t)
}
