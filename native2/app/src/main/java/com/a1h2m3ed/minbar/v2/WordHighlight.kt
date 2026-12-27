package com.a1h2m3ed.minbar.v2

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.text.style.ReplacementSpan

class WordHighlight(
    private val fill: Int = 0x33FFFFFF,
    private val radius: Float = 6f,
    private val padH: Float = 4f,
    private val padV: Float = 2f
) : ReplacementSpan() {
    override fun getSize(paint: Paint, text: CharSequence, start: Int, end: Int, fm: Paint.FontMetricsInt?): Int =
        (paint.measureText(text, start, end) + padH * 2).toInt()

    override fun draw(canvas: Canvas, text: CharSequence, start: Int, end: Int, x: Float,
                      top: Int, y: Int, bottom: Int, paint: Paint) {
        val w = paint.measureText(text, start, end)
        val fm = paint.fontMetrics
        val r = RectF(x, y + fm.ascent - padV, x + w + padH * 2, y + fm.descent + padV)
        val p = Paint(paint)
        p.color = fill
        p.style = Paint.Style.FILL
        canvas.drawRoundRect(r, radius, radius, p)
        canvas.drawText(text, start, end, x + padH, y.toFloat(), paint)
    }
}
