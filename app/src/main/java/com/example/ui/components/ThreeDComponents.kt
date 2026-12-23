package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PerformanceMode
import com.example.ui.theme.PvTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Atmospheric 3D layered background with subtle ambient orbs and optional floating particles.
 */
@Composable
fun FuturisticBackground(
    modifier: Modifier = Modifier,
    showParticles: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    val pv = PvTheme.colors
    val config = PvTheme.renderConfig
    val enableParticles = showParticles &&
        !config.reducedMotion &&
        config.performanceMode != PerformanceMode.PERFORMANCE

    val infiniteTransition = rememberInfiniteTransition(label = "bg_float")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(18000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "bg_phase"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(pv.bgTop, pv.bgMid, pv.bgBottom)
                )
            )
            .drawBehind {
                val orbAlpha = if (pv.isDark) 0.16f else 0.08f
                val t = if (config.reducedMotion) 0f else phase
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(pv.primaryGlow.copy(alpha = orbAlpha), Color.Transparent),
                        center = Offset(size.width * (0.15f + 0.04f * cos(t)), size.height * 0.12f),
                        radius = size.maxDimension * 0.45f
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(pv.secondaryGlow.copy(alpha = orbAlpha * 1.1f), Color.Transparent),
                        center = Offset(size.width * (0.88f + 0.03f * sin(t)), size.height * 0.48f),
                        radius = size.maxDimension * 0.5f
                    )
                )
                if (enableParticles) {
                    val count = if (config.performanceMode == PerformanceMode.HIGH_QUALITY) 18 else 9
                    for (i in 0 until count) {
                        val baseX = ((i * 73) % 100) / 100f
                        val baseY = ((i * 41 + 17) % 100) / 100f
                        val driftX = cos(t + i * 0.8f) * 0.015f
                        val driftY = sin(t * 0.7f + i * 1.1f) * 0.02f
                        val r = if (i % 3 == 0) 2.6.dp.toPx() else 1.5.dp.toPx()
                        val col = if (i % 2 == 0) pv.primaryGlow else pv.secondaryGlow
                        drawCircle(
                            color = col.copy(alpha = if (pv.isDark) 0.28f else 0.18f),
                            radius = r,
                            center = Offset(
                                (baseX + driftX) * size.width,
                                (baseY + driftY) * size.height
                            )
                        )
                    }
                }
            },
        content = content
    )
}

/**
 * Premium 3D Glassmorphism Card with depth shadow, luminous top edge, and optional tilt press effect.
 */
@Composable
fun GlassCard3D(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 22.dp,
    accentBorder: Color? = null,
    strong: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val pv = PvTheme.colors
    val config = PvTheme.renderConfig
    val shape = RoundedCornerShape(cornerRadius)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && !config.reducedMotion) 0.975f else 1f,
        animationSpec = spring(stiffness = 500f, dampingRatio = 0.65f),
        label = "card_scale"
    )
    val tiltX by animateFloatAsState(
        targetValue = if (isPressed && config.performanceMode == PerformanceMode.HIGH_QUALITY && !config.reducedMotion) 3.5f else 0f,
        animationSpec = spring(stiffness = 400f),
        label = "card_tilt"
    )

    val borderBrush = Brush.linearGradient(
        colors = listOf(
            (accentBorder ?: pv.glassHighlight).copy(alpha = if (accentBorder != null) 0.65f else if (pv.isDark) 0.35f else 0.9f),
            pv.glassBorder.copy(alpha = if (pv.isDark) 0.28f else 0.55f),
            (accentBorder ?: pv.secondaryGlow).copy(alpha = if (accentBorder != null) 0.28f else if (pv.isDark) 0.14f else 0.25f)
        )
    )

    val clickModifier = if (onClick != null) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick
        )
    } else Modifier

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                rotationX = tiltX
                cameraDistance = 12f * density
            }
            .shadow(
                elevation = if (pv.isDark) 12.dp else 8.dp,
                shape = shape,
                ambientColor = accentBorder?.copy(alpha = 0.35f) ?: pv.shadowColor,
                spotColor = accentBorder?.copy(alpha = 0.45f) ?: pv.shadowColor
            )
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = if (strong) {
                        listOf(pv.glassSurfaceStrong, pv.glassSurface)
                    } else {
                        listOf(pv.glassSurface, pv.glassSurface.copy(alpha = if (pv.isDark) 0.78f else 0.95f))
                    }
                )
            )
            .border(width = 1.dp, brush = borderBrush, shape = shape)
            .then(clickModifier)
            .padding(contentPadding),
        content = content
    )
}

/**
 * 3D elevated metallic/neon icon orb used across stat cards, subjects, and quick actions.
 */
@Composable
fun IconOrb3D(
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    iconSize: Dp = 22.dp
) {
    val pv = PvTheme.colors
    Box(
        modifier = modifier
            .size(size)
            .shadow(
                elevation = if (pv.isDark) 10.dp else 5.dp,
                shape = RoundedCornerShape(size * 0.34f),
                ambientColor = color.copy(alpha = 0.55f),
                spotColor = color.copy(alpha = 0.55f)
            )
            .clip(RoundedCornerShape(size * 0.34f))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        color.copy(alpha = if (pv.isDark) 0.34f else 0.22f),
                        color.copy(alpha = if (pv.isDark) 0.14f else 0.10f)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(color.copy(alpha = 0.85f), color.copy(alpha = 0.2f))
                ),
                shape = RoundedCornerShape(size * 0.34f)
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (pv.isDark) color else color.copy(alpha = 0.95f),
            modifier = Modifier.size(iconSize)
        )
    }
}

/**
 * Large animated 3D KPI Stat Card with counting animation and optional progress indicator.
 */
@Composable
fun StatCard3D(
    title: String,
    targetValue: Int,
    suffix: String = "",
    subtitle: String = "",
    icon: ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier,
    progress: Float? = null,
    onClick: (() -> Unit)? = null
) {
    val config = PvTheme.renderConfig
    var started by remember { mutableStateOf(config.reducedMotion) }
    LaunchedEffect(targetValue) { started = true }

    val animatedVal by animateIntAsState(
        targetValue = if (started) targetValue else 0,
        animationSpec = tween(durationMillis = if (config.reducedMotion) 0 else 750, easing = FastOutSlowInEasing),
        label = "stat_count"
    )
    val pv = PvTheme.colors

    GlassCard3D(
        modifier = modifier,
        accentBorder = accentColor.copy(alpha = 0.45f),
        contentPadding = PaddingValues(14.dp),
        onClick = onClick
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconOrb3D(icon = icon, color = accentColor, size = 40.dp, iconSize = 20.dp)
                if (progress != null) {
                    ProgressRing3D(
                        progress = progress,
                        size = 44.dp,
                        strokeWidth = 4.5.dp,
                        accentColor = accentColor,
                        showLabel = false
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "${String.format(java.util.Locale.US, "%,d", animatedVal)}$suffix",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle.isNotBlank()) {
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = accentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Animated 3D glowing progress ring with dual-tone sweep gradient and drop shadow track.
 */
@Composable
fun ProgressRing3D(
    progress: Float,
    modifier: Modifier = Modifier,
    size: Dp = 84.dp,
    strokeWidth: Dp = 9.dp,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    secondaryColor: Color = MaterialTheme.colorScheme.secondary,
    showLabel: Boolean = true,
    centerLabel: String? = null
) {
    val pv = PvTheme.colors
    val config = PvTheme.renderConfig
    val clamped = if (progress.isFinite()) progress.coerceIn(0f, 1f) else 0f
    var started by remember { mutableStateOf(config.reducedMotion) }
    LaunchedEffect(clamped) { started = true }

    val animatedProgress by animateFloatAsState(
        targetValue = if (started) clamped else 0f,
        animationSpec = tween(durationMillis = if (config.reducedMotion) 0 else 850, easing = FastOutSlowInEasing),
        label = "ring_progress"
    )

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = strokeWidth.toPx()
            val inset = stroke / 2f + 2f
            val arcW = (this.size.width - inset * 2).coerceAtLeast(1f)
            val arcH = (this.size.height - inset * 2).coerceAtLeast(1f)
            val arcSize = androidx.compose.ui.geometry.Size(arcW, arcH)
            val topLeft = Offset(inset, inset)

            // Recessed track
            drawArc(
                color = if (pv.isDark) Color(0x336D8DE0) else Color(0x285B74B5),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            // Soft outer glow
            if (animatedProgress > 0.01f && config.performanceMode != PerformanceMode.PERFORMANCE) {
                drawArc(
                    color = accentColor.copy(alpha = if (pv.isDark) 0.25f else 0.14f),
                    startAngle = -90f,
                    sweepAngle = animatedProgress * 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke + 5.dp.toPx(), cap = StrokeCap.Round)
                )
            }
            // Main neon arc
            if (animatedProgress > 0.005f) {
                drawArc(
                    brush = Brush.sweepGradient(
                        listOf(accentColor, secondaryColor, accentColor)
                    ),
                    startAngle = -90f,
                    sweepAngle = animatedProgress * 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            }
        }
        if (showLabel) {
            val safePct = if (animatedProgress.isFinite()) (animatedProgress * 100f).roundToInt() else 0
            Text(
                text = centerLabel ?: "$safePct%",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = (size.value * 0.22f).coerceIn(11f, 22f).sp
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

/**
 * Compact status/role/demo pill badge.
 */
@Composable
fun StatusBadge(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    val pv = PvTheme.colors
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = if (pv.isDark) 0.18f else 0.12f))
            .border(1.dp, color.copy(alpha = 0.45f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(13.dp)
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Futuristic gradient primary button with 3D shadow.
 */
@Composable
fun GlowButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    loading: Boolean = false,
    testTag: String? = null
) {
    val pv = PvTheme.colors
    val shape = RoundedCornerShape(16.dp)
    val baseMod = if (testTag != null) modifier.testTag(testTag) else modifier

    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        shape = shape,
        contentPadding = PaddingValues(0.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent
        ),
        modifier = baseMod
            .height(50.dp)
            .shadow(
                elevation = if (enabled) (if (pv.isDark) 10.dp else 6.dp) else 0.dp,
                shape = shape,
                ambientColor = pv.primaryGlow.copy(alpha = 0.5f),
                spotColor = pv.secondaryGlow.copy(alpha = 0.5f)
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (enabled) {
                        Brush.horizontalGradient(listOf(pv.primaryGlow, pv.secondaryGlow))
                    } else {
                        Brush.horizontalGradient(
                            listOf(
                                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.16f),
                                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                            )
                        )
                    }
                )
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            if (loading) {
                CircularProgressIndicator(
                    color = Color.White,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(20.dp)
                )
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (icon != null) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (pv.isDark && enabled) Color(0xFF041022) else Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = text,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = if (pv.isDark && enabled) Color(0xFF041022) else Color.White
                    )
                }
            }
        }
    }
}

/**
 * Reusable styled search bar with clear button.
 */
@Composable
fun PvSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    testTag: String = "search_bar"
) {
    val pv = PvTheme.colors
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = {
            Text(
                text = placeholder,
                style = MaterialTheme.typography.bodyMedium,
                color = pv.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = "Search",
                tint = MaterialTheme.colorScheme.primary
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Clear search",
                        tint = pv.textMuted
                    )
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = pv.glassBorder,
            focusedContainerColor = pv.glassSurface,
            unfocusedContainerColor = pv.glassSurface.copy(alpha = 0.72f)
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag(testTag)
    )
}

/**
 * Section header with optional trailing action label.
 */
@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = PvTheme.colors.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (actionLabel != null && onAction != null) {
            Surface(
                onClick = onAction,
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                )
            }
        }
    }
}

/**
 * Friendly empty state card so screens never look blank.
 */
@Composable
fun EmptyStateCard(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Rounded.Inbox,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    val pv = PvTheme.colors
    GlassCard3D(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(28.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            IconOrb3D(icon = icon, color = pv.primaryGlow, size = 56.dp, iconSize = 28.dp)
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = pv.textMuted,
                textAlign = TextAlign.Center
            )
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(16.dp))
                GlowButton(text = actionLabel, onClick = onAction)
            }
        }
    }
}

/**
 * Subtle toast / banner feedback pill for CRUD actions.
 */
@Composable
fun ToastBanner(
    message: String,
    isError: Boolean = false,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pv = PvTheme.colors
    val color = if (isError) pv.danger else pv.success
    Row(
        modifier = modifier
            .fillMaxWidth()
            .shadow(12.dp, RoundedCornerShape(16.dp), spotColor = color.copy(alpha = 0.5f))
            .clip(RoundedCornerShape(16.dp))
            .background(pv.glassSurfaceStrong)
            .border(1.dp, color.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        IconButton(onClick = onDismiss) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Dismiss notification",
                tint = pv.textMuted,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

/**
 * Small pulsing shimmer skeleton block for loading states.
 */
@Composable
fun SkeletonBlock(
    modifier: Modifier = Modifier,
    height: Dp = 80.dp,
    cornerRadius: Dp = 18.dp
) {
    val pv = PvTheme.colors
    val infinite = rememberInfiniteTransition(label = "skeleton")
    val alpha by infinite.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.6f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "skeleton_alpha"
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(cornerRadius))
            .background(pv.glassBorder.copy(alpha = alpha))
    )
}
