package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.ProgressRing3D
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.PvTheme
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SplashScreen(
    isReady: Boolean,
    onFinished: () -> Unit
) {
    val pv = PvTheme.colors
    var targetProgress by remember { mutableFloatStateOf(0.15f) }
    val progress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "splash_progress"
    )

    val infinite = rememberInfiniteTransition(label = "splash_loop")
    val spin by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart),
        label = "cap_spin"
    )
    val floatY by infinite.animateFloat(
        initialValue = -8f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(tween(2200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "cap_float"
    )
    val wavePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart),
        label = "wave"
    )

    val latestReady = androidx.compose.runtime.rememberUpdatedState(isReady)
    val latestFinish = androidx.compose.runtime.rememberUpdatedState(onFinished)

    LaunchedEffect(Unit) {
        targetProgress = 0.45f
        delay(600)
        targetProgress = 0.78f
        delay(600)
        targetProgress = 1f
        delay(650)
        var waits = 0
        while (!latestReady.value && waits < 10) {
            delay(150)
            waits++
        }
        latestFinish.value()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF050816))
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_splash_hero),
            contentDescription = "ProgressView 3D holographic academic background",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.55f)
        )
        // Atmospheric overlay for crisp typography readability
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xCC050816),
                            Color(0x88080D24),
                            Color(0xF0050816)
                        )
                    )
                )
        )

        // Animated holographic graph wave & floating particles
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val baseWaveY = h * 0.72f
            val path = Path().apply {
                moveTo(0f, baseWaveY)
                var x = 0f
                while (x <= w) {
                    val y = baseWaveY + sin(x / 95f + wavePhase) * 24f + cos(x / 52f - wavePhase) * 10f
                    lineTo(x, y)
                    x += 12f
                }
            }
            drawPath(
                path = path,
                brush = Brush.horizontalGradient(listOf(ElectricCyan, ElectricPurple, NeonMagenta)),
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )
            for (i in 0 until 18) {
                val px = ((i * 67 + 20) % 100) / 100f * w
                val py = ((i * 43 + 12) % 85) / 100f * h + sin(wavePhase + i) * 14f
                drawCircle(
                    color = (if (i % 2 == 0) ElectricCyan else ElectricPurple).copy(alpha = 0.45f),
                    radius = if (i % 3 == 0) 3.dp.toPx() else 1.8.dp.toPx(),
                    center = Offset(px, py)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 28.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                TextButton(
                    onClick = onFinished,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .testTag("skip_splash_button")
                ) {
                    Text(
                        text = "Skip",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xCCFFFFFF)
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // 3D Rotating Emblem + Progress Ring
                Box(contentAlignment = Alignment.Center) {
                    ProgressRing3D(
                        progress = progress,
                        size = 190.dp,
                        strokeWidth = 7.dp,
                        accentColor = ElectricCyan,
                        secondaryColor = ElectricPurple,
                        showLabel = false
                    )
                    Box(
                        modifier = Modifier
                            .size(144.dp)
                            .graphicsLayer {
                                translationY = floatY
                                rotationY = sin(Math.toRadians(spin.toDouble())).toFloat() * 24f
                                cameraDistance = 14f * density
                            }
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(Color(0xFF142152), Color(0xFF090F2B))
                                )
                            )
                            .border(
                                width = 1.5.dp,
                                brush = Brush.linearGradient(listOf(ElectricCyan, ElectricPurple)),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_launcher_art),
                            contentDescription = "ProgressView 3D Logo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(116.dp)
                                .clip(CircleShape)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                Text(
                    text = "PROGRESSVIEW 3D",
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 2.sp
                    ),
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Monitoring & Analyzing Student Academic Success",
                    style = MaterialTheme.typography.bodyLarge,
                    color = ElectricCyan.copy(alpha = 0.92f),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(14.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0x337C4DFF))
                        .border(1.dp, Color(0x66B388FF), RoundedCornerShape(50))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "ULTIMATE ACADEMIC PLATFORM • DEMO EDITION",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFEAE3FF)
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = when {
                        progress < 0.5f -> "Initializing relational database..."
                        progress < 0.85f -> "Loading 3D analytics engine..."
                        else -> "Launching portals..."
                    },
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = Color(0xB8DDE8FF)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "${(progress * 100).toInt()}%",
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = pv.accentCyan
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}
