package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PvTheme
import kotlin.math.roundToInt

private fun safePercentText(value: Float): String {
    val safe = if (value.isFinite()) value else 0f
    return "${safe.roundToInt()}%"
}

private fun safeFloat(value: Float, fallback: Float = 0f): Float = if (value.isFinite()) value else fallback

data class ChartBarEntry(
    val label: String,
    val value: Float,
    val maxValue: Float = 100f,
    val color: Color,
    val valueText: String = safePercentText(value)
)

/**
 * Animated 3D isometric bar chart with top beveled cap, side extrusion shadow, and baseline glow.
 */
@Composable
fun BarChart3D(
    entries: List<ChartBarEntry>,
    modifier: Modifier = Modifier,
    height: Dp = 190.dp
) {
    val safeHeight = height.coerceAtLeast(100.dp)
    val pv = PvTheme.colors
    val config = PvTheme.renderConfig
    var started by remember { mutableStateOf(config.reducedMotion) }
    LaunchedEffect(entries) { started = true }

    val animFraction by animateFloatAsState(
        targetValue = if (started) 1f else 0f,
        animationSpec = tween(durationMillis = if (config.reducedMotion) 0 else 800, easing = FastOutSlowInEasing),
        label = "bar3d_anim"
    )

    if (entries.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(height),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No chart data available yet",
                style = MaterialTheme.typography.bodyMedium,
                color = pv.textMuted
            )
        }
        return
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height((safeHeight - 34.dp).coerceAtLeast(60.dp))
        ) {
            val gridColor = pv.glassBorder.copy(alpha = 0.25f)
            val topPad = 14.dp.toPx()
            val bottomPad = 6.dp.toPx()
            val usableH = (size.height - topPad - bottomPad).coerceAtLeast(1f)

            // Horizontal reference lines
            for (i in 0..4) {
                val y = topPad + usableH * (i / 4f)
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            val slotW = size.width / entries.size.coerceAtLeast(1)
            val barW = (slotW * 0.50f).coerceIn(14.dp.toPx(), 42.dp.toPx())
            val depthX = barW * 0.26f
            val depthY = barW * 0.16f

            entries.forEachIndexed { idx, entry ->
                val v = safeFloat(entry.value)
                val maxV = safeFloat(entry.maxValue, 100f).coerceAtLeast(1f)
                val norm = (v / maxV).coerceIn(0.03f, 1f)
                val barH = (usableH * norm * animFraction).coerceAtLeast(4.dp.toPx())
                val x = slotW * idx + (slotW - barW) / 2f - depthX * 0.35f
                val yBottom = topPad + usableH
                val yTop = yBottom - barH

                // Front glowing face
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        listOf(entry.color, entry.color.copy(alpha = 0.55f))
                    ),
                    topLeft = Offset(x, yTop),
                    size = Size(barW, barH),
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                )

                // Right 3D extruded face
                val rightFace = Path().apply {
                    moveTo(x + barW, yTop)
                    lineTo(x + barW + depthX, yTop - depthY)
                    lineTo(x + barW + depthX, yBottom - depthY)
                    lineTo(x + barW, yBottom)
                    close()
                }
                drawPath(path = rightFace, color = entry.color.copy(alpha = 0.38f))

                // Top 3D cap
                val topFace = Path().apply {
                    moveTo(x, yTop)
                    lineTo(x + depthX, yTop - depthY)
                    lineTo(x + barW + depthX, yTop - depthY)
                    lineTo(x + barW, yTop)
                    close()
                }
                drawPath(path = topFace, color = Color.White.copy(alpha = if (pv.isDark) 0.42f else 0.55f))
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            entries.forEach { entry ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = entry.valueText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = entry.color,
                        maxLines = 1
                    )
                    Text(
                        text = entry.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = pv.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

/**
 * Glowing smooth area line chart for performance and attendance trends.
 */
@Composable
fun TrendLineChart3D(
    labels: List<String>,
    values: List<Float>,
    modifier: Modifier = Modifier,
    lineColor: Color = MaterialTheme.colorScheme.primary,
    secondaryColor: Color = MaterialTheme.colorScheme.secondary,
    maxValue: Float = 100f,
    height: Dp = 170.dp
) {
    val pv = PvTheme.colors
    val config = PvTheme.renderConfig
    var started by remember { mutableStateOf(config.reducedMotion) }
    LaunchedEffect(values) { started = true }

    val progress by animateFloatAsState(
        targetValue = if (started) 1f else 0f,
        animationSpec = tween(durationMillis = if (config.reducedMotion) 0 else 850, easing = FastOutSlowInEasing),
        label = "line_anim"
    )

    val safeHeight = height.coerceAtLeast(100.dp)
    if (values.size < 2) {
        Box(modifier = modifier.fillMaxWidth().height(safeHeight), contentAlignment = Alignment.Center) {
            Text("Not enough points for trend", color = pv.textMuted, style = MaterialTheme.typography.bodySmall)
        }
        return
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height((safeHeight - 28.dp).coerceAtLeast(60.dp))
        ) {
            val padX = 12.dp.toPx()
            val padY = 16.dp.toPx()
            val usableW = (size.width - padX * 2).coerceAtLeast(1f)
            val usableH = (size.height - padY * 2).coerceAtLeast(1f)

            for (i in 0..3) {
                val y = padY + usableH * (i / 3f)
                drawLine(
                    color = pv.glassBorder.copy(alpha = 0.25f),
                    start = Offset(padX, y),
                    end = Offset(size.width - padX, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            val safeMax = safeFloat(maxValue, 100f).coerceAtLeast(1f)
            val pts = values.mapIndexed { idx, v ->
                val x = padX + usableW * (idx.toFloat() / (values.size - 1).coerceAtLeast(1))
                val norm = (safeFloat(v) / safeMax).coerceIn(0f, 1f)
                val y = padY + usableH * (1f - norm * progress)
                Offset(x, y)
            }

            val linePath = Path().apply {
                moveTo(pts.first().x, pts.first().y)
                for (i in 0 until pts.size - 1) {
                    val midX = (pts[i].x + pts[i + 1].x) / 2f
                    cubicTo(midX, pts[i].y, midX, pts[i + 1].y, pts[i + 1].x, pts[i + 1].y)
                }
            }

            val fillPath = Path().apply {
                addPath(linePath)
                lineTo(pts.last().x, padY + usableH)
                lineTo(pts.first().x, padY + usableH)
                close()
            }

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(lineColor.copy(alpha = 0.34f), Color.Transparent),
                    startY = padY,
                    endY = padY + usableH
                )
            )
            // Soft outer glow stroke
            drawPath(
                path = linePath,
                color = lineColor.copy(alpha = 0.28f),
                style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            drawPath(
                path = linePath,
                brush = Brush.horizontalGradient(listOf(lineColor, secondaryColor)),
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            pts.forEach { pt ->
                drawCircle(color = lineColor, radius = 5.dp.toPx(), center = pt)
                drawCircle(color = if (pv.isDark) Color(0xFF0A1130) else Color.White, radius = 2.5.dp.toPx(), center = pt)
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            labels.forEach { label ->
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = pv.textMuted,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

/**
 * Horizontal segmented progress bar row used for placement funnels and subject attendance heat rows.
 */
@Composable
fun HorizontalMeter3D(
    label: String,
    valueText: String,
    progress: Float,
    color: Color,
    modifier: Modifier = Modifier
) {
    val pv = PvTheme.colors
    val config = PvTheme.renderConfig
    var started by remember { mutableStateOf(config.reducedMotion) }
    LaunchedEffect(progress) { started = true }
    val safeProgress = safeFloat(progress).coerceIn(0f, 1f)
    val animP by animateFloatAsState(
        targetValue = if (started) safeProgress else 0f,
        animationSpec = tween(durationMillis = if (config.reducedMotion) 0 else 700, easing = FastOutSlowInEasing),
        label = "meter_anim"
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(color)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                ),
                color = color
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(CircleShape)
                .background(if (pv.isDark) Color(0x336D8DE0) else Color(0x245B74B5))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animP.coerceAtLeast(0.02f))
                    .height(10.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.horizontalGradient(
                            listOf(color.copy(alpha = 0.72f), color)
                        )
                    )
            )
        }
    }
}
