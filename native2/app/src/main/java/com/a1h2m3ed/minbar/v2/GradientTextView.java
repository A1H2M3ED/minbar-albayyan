package com.a1h2m3ed.minbar.v2;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Shader;
import android.graphics.Color;
import android.text.TextPaint;
import android.util.AttributeSet;

import androidx.appcompat.widget.AppCompatTextView;

/** TextView whose glyphs are filled with a vertical gold gradient (video owner name). */
public class GradientTextView extends AppCompatTextView {
    private int topColor = Color.parseColor("#F2E5BA");
    private int bottomColor = Color.parseColor("#BF9849");

    public GradientTextView(Context c) { super(c); }
    public GradientTextView(Context c, AttributeSet a) { super(c, a); }
    public GradientTextView(Context c, AttributeSet a, int d) { super(c, a, d); }

    public void setGradient(int top, int bottom) {
        topColor = top; bottomColor = bottom; invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        TextPaint p = getPaint();
        float h = getPaint().getFontMetrics().descent - getPaint().getFontMetrics().ascent;
        float top = getPaint().getFontMetrics().ascent;
        p.setShader(new LinearGradient(0, top, 0, top + h, topColor, bottomColor, Shader.TileMode.CLAMP));
        super.onDraw(canvas);
        p.setShader(null);
    }
}
