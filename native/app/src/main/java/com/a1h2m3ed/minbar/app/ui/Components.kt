package com.a1h2m3ed.minbar.app.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

val ElinEase = CubicBezierEasing(0.22f, 0.61f, 0.36f, 1f)

/** ضغط = scale ٠٫٩٨ + شفافية ٠٫٨٥ لمدة ٠٫١٢ث (من المواصفات) */
@Composable
fun Modifier.pressedTransform(src: MutableInteractionSource): Modifier {
    val pressed by src.collectIsPressedAsState()
    val pressedScale by animateFloatAsState(if (pressed) 0.98f else 1f, tween(120), label = "pressScale")
    val pressedAlpha by animateFloatAsState(if (pressed) 0.85f else 1f, tween(120), label = "pressAlpha")
    return this.graphicsLayer {
        scaleX = pressedScale
        scaleY = pressedScale
        alpha = pressedAlpha
    }
}

/** كارت زجاجي: تدرّج أبيض خفيف + حد شعرية */
fun Modifier.glass(shape: Shape, border: Color = GlassBorder): Modifier = this
    .background(
        Brush.verticalGradient(0f to GlassTop, 0.45f to GlassMid, 1f to GlassBottom), shape
    )
    .border(1.dp, border, shape)

@Composable
fun StageBackground(content: @Composable () -> Unit) {
    Box(
        Modifier.background(
            Brush.verticalGradient(
                0f to StageTop,
                0.10f to Color(0xFF0E221A),
                0.45f to StageMid,
                0.72f to Color(0xFF050E08),
                1f to StageBottom
            )
        )
    ) { content() }
}

/** دخول عنصر: opacity 0 + translateY +18dp + scale .97 (elIn) */
@Composable
fun Enter(
    delayMs: Int,
    durationMs: Int = 420,
    fromY: Int = 18,
    fromScale: Float = 0.97f,
    content: @Composable () -> Unit
) {
    val p = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(delayMs.toLong())
        p.animateTo(1f, tween(durationMs, easing = ElinEase))
    }
    Box(
        Modifier.graphicsLayer {
            alpha = p.value
            translationY = (1f - p.value) * fromY.dp.toPx()
            val s = fromScale + (1f - fromScale) * p.value
            scaleX = s
            scaleY = s
        }
    ) { content() }
}
