package com.ayhankorkmaz.loca.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Text
import com.ayhankorkmaz.loca.data.Precip
import kotlin.math.sin
import kotlin.random.Random

/** Dakika değişince yalnız değişen rakam aşağıdan kayarak gelir. */
@Composable
fun RollingText(text: String, style: TextStyle) {
    Row {
        text.forEachIndexed { i, ch ->
            AnimatedContent(
                targetState = ch,
                transitionSpec = {
                    (slideInVertically(tween(450)) { it } + fadeIn(tween(450))) togetherWith
                        (slideOutVertically(tween(450)) { -it } + fadeOut(tween(300)))
                },
                label = "digit$i",
            ) { c -> Text(c.toString(), style = style) }
        }
    }
}

/** Yağmur çizgileri ya da kar taneleri; göz yormayacak kadar az. */
@Composable
fun PrecipOverlay(kind: Precip) {
    if (kind == Precip.NONE) return
    val drops = remember { List(36) { Triple(Random.nextFloat(), Random.nextFloat(), 0.7f + Random.nextFloat() * 0.6f) } }
    val t by rememberInfiniteTransition(label = "precip").animateFloat(
        0f, 1f, infiniteRepeatable(tween(if (kind == Precip.SNOW) 9000 else 1800, easing = LinearEasing)), label = "t",
    )
    Canvas(Modifier.fillMaxSize()) {
        drops.forEach { (x, y0, speed) ->
            val y = ((y0 + t * speed) % 1f) * size.height
            if (kind == Precip.SNOW) {
                val dx = sin((t * 6.28f + x * 10f)) * 8.dp.toPx()
                drawCircle(Color.White.copy(alpha = 0.45f), 2.5.dp.toPx(), Offset(x * size.width + dx, y))
            } else {
                drawLine(
                    Color(0xFFB5D4F4).copy(alpha = 0.28f),
                    Offset(x * size.width, y), Offset(x * size.width - 3.dp.toPx(), y + 14.dp.toPx()),
                    strokeWidth = 1.dp.toPx(),
                )
            }
        }
    }
}

@Composable
fun Sparkline(points: List<Double>, color: Color, modifier: Modifier) {
    if (points.size < 2) return
    Canvas(modifier) {
        val min = points.min(); val max = points.max()
        val range = (max - min).takeIf { it > 0 } ?: 1.0
        val p = Path()
        points.forEachIndexed { i, v ->
            val x = i / (points.size - 1f) * size.width
            val y = size.height - ((v - min) / range).toFloat() * size.height
            if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
        }
        drawPath(p, color, style = Stroke(1.5.dp.toPx(), cap = StrokeCap.Round))
    }
}
