package com.one066.smsnotify.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

import com.one066.smsnotify.ui.theme.LocalAppThemePreset

/**
 * Unified section header with theme gradient vertical accent bar.
 */
@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    val preset = LocalAppThemePreset.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(18.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(listOf(preset.startColor, preset.endColor))
                    )
            )
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        if (trailing != null) {
            trailing()
        }
    }
}

/**
 * Tactile 3D glass card with subtle bevel border and ambient colored shadow.
 */
@Composable
fun GlassDepthCard(
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.large,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLow,
    elevation: Dp = 10.dp,
    glowColor: Color = MaterialTheme.colorScheme.primary,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val borderBrush = if (isDark) {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.16f),
                Color.White.copy(alpha = 0.04f)
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.95f),
                glowColor.copy(alpha = 0.10f)
            )
        )
    }

    val shadowColor = if (isDark) Color.Black.copy(alpha = 0.65f) else glowColor.copy(alpha = 0.18f)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (onClick != null && isPressed) 0.972f else 1f,
        animationSpec = spring(
            dampingRatio = 0.6f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "cardPressScale"
    )

    Surface(
        modifier = modifier
            .scale(pressScale)
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = shadowColor,
                spotColor = shadowColor
            )
            .clip(shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onClick
                    )
                } else Modifier
            )
            .animateContentSize(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)),
        shape = shape,
        color = containerColor,
        border = BorderStroke(1.dp, borderBrush)
    ) {
        Column(content = content)
    }
}

/**
 * Animated 3-bar equalizer for the Now Playing banner.
 */
@Composable
fun EqualizerBarsIcon(
    color: Color,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "eq")
    val b1 by transition.animateFloat(
        initialValue = 0.28f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(tween(420), RepeatMode.Reverse),
        label = "b1"
    )
    val b2 by transition.animateFloat(
        initialValue = 0.90f,
        targetValue = 0.30f,
        animationSpec = infiniteRepeatable(tween(340), RepeatMode.Reverse),
        label = "b2"
    )
    val b3 by transition.animateFloat(
        initialValue = 0.40f,
        targetValue = 0.88f,
        animationSpec = infiniteRepeatable(tween(500), RepeatMode.Reverse),
        label = "b3"
    )

    Canvas(modifier = modifier.size(24.dp)) {
        val barW = 3.2.dp.toPx()
        val gap = (size.width - barW * 3) / 4f
        listOf(b1, b2, b3).forEachIndexed { idx, ratio ->
            val left = gap + idx * (barW + gap)
            val barH = size.height * ratio
            val top = (size.height - barH) / 2f
            drawRoundRect(
                color = color,
                topLeft = Offset(left, top),
                size = Size(barW, barH),
                cornerRadius = CornerRadius(barW / 2f, barW / 2f)
            )
        }
    }
}

/**
 * Animated concentric breathing sonar rings for the guardian status card.
 */
@Composable
fun BreathingSonarOrb(
    active: Boolean,
    color: Color,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "sonar")
    val phase1 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "p1"
    )
    val phase2 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, delayMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "p2"
    )

    Box(
        modifier = modifier.size(44.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val maxRadius = size.minDimension / 2f
            if (active) {
                listOf(phase1, phase2).forEach { progress ->
                    val radius = maxRadius * (0.35f + 0.65f * progress)
                    val alpha = (1f - progress) * 0.45f
                    drawCircle(
                        color = color.copy(alpha = alpha),
                        radius = radius
                    )
                }
            }
            drawCircle(
                color = color.copy(alpha = if (active) 0.28f else 0.14f),
                radius = maxRadius * 0.44f
            )
            drawCircle(
                color = color,
                radius = maxRadius * 0.24f
            )
        }
    }
}

@Composable
fun StatusPill(
    text: String,
    containerColor: Color,
    contentColor: Color,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        color = containerColor,
        shape = CircleShape,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(13.dp)
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = contentColor
            )
        }
    }
}

enum class DockIconType {
    BELL_WAVE,
    PULSE_LOG,
    SETTINGS_SLIDERS
}

data class DockItem(
    val route: String,
    val label: String,
    val iconType: DockIconType
)

/**
 * Custom hand-drawn morphing Canvas icons for the bottom dock.
 */
@Composable
fun MorphingDockIcon(
    type: DockIconType,
    selected: Boolean,
    tint: Color,
    modifier: Modifier = Modifier
) {
    val progress by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "dockMorph"
    )

    val bellTilt = if (type == DockIconType.BELL_WAVE) -10f * progress else 0f

    Canvas(
        modifier = modifier
            .size(22.dp)
            .rotate(bellTilt)
    ) {
        val w = size.width
        val h = size.height
        val strokeWidth = 1.9.dp.toPx()
        val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)

        when (type) {
            DockIconType.BELL_WAVE -> {
                // Minimalist bell dome
                val bellPath = Path().apply {
                    moveTo(w * 0.50f, h * 0.16f)
                    cubicTo(w * 0.30f, h * 0.16f, w * 0.24f, h * 0.32f, w * 0.24f, h * 0.52f)
                    lineTo(w * 0.24f, h * 0.66f)
                    lineTo(w * 0.16f, h * 0.76f)
                    lineTo(w * 0.84f, h * 0.76f)
                    lineTo(w * 0.76f, h * 0.66f)
                    lineTo(w * 0.76f, h * 0.52f)
                    cubicTo(w * 0.76f, h * 0.32f, w * 0.70f, h * 0.16f, w * 0.50f, h * 0.16f)
                }
                drawPath(bellPath, color = tint, style = stroke)
                // Clapper arc
                drawArc(
                    color = tint,
                    startAngle = 15f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(w * 0.40f, h * 0.73f),
                    size = Size(w * 0.20f, h * 0.14f),
                    style = stroke
                )
                // Soundwave arc + dot appear when selected
                if (progress > 0.05f) {
                    val alpha = progress.coerceIn(0f, 1f)
                    drawArc(
                        color = tint.copy(alpha = alpha),
                        startAngle = -55f,
                        sweepAngle = 70f * alpha,
                        useCenter = false,
                        topLeft = Offset(w * 0.58f, h * 0.08f),
                        size = Size(w * 0.34f, h * 0.34f),
                        style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawCircle(
                        color = tint.copy(alpha = alpha),
                        radius = 2.0.dp.toPx() * alpha,
                        center = Offset(w * 0.74f, h * 0.22f)
                    )
                }
            }

            DockIconType.PULSE_LOG -> {
                // Morphs between 2 calm horizontal lines (0f) and 3 dynamic signal/timeline bars (1f)
                val barWidth = 2.2.dp.toPx()
                // Left bar / top line
                val x1Start = w * 0.18f
                val x1End = w * 0.82f
                val mx1 = w * 0.26f
                val lx1 = x1Start + (mx1 - x1Start) * progress
                val rx1 = x1End + (mx1 - x1End) * progress
                val ty1 = h * 0.34f + (h * 0.42f - h * 0.34f) * progress
                val by1 = h * 0.34f + (h * 0.74f - h * 0.34f) * progress
                drawLine(
                    color = tint,
                    start = Offset(lx1, ty1),
                    end = Offset(rx1, by1),
                    strokeWidth = barWidth,
                    cap = StrokeCap.Round
                )

                // Middle bar (grows vertically when selected)
                val mx2 = w * 0.50f
                val halfH2 = (h * 0.30f) * progress
                if (progress > 0.08f) {
                    drawLine(
                        color = tint.copy(alpha = progress.coerceIn(0f, 1f)),
                        start = Offset(mx2, h * 0.50f - halfH2),
                        end = Offset(mx2, h * 0.50f + halfH2),
                        strokeWidth = barWidth,
                        cap = StrokeCap.Round
                    )
                }

                // Right bar / bottom line
                val x3Start = w * 0.18f
                val x3End = w * 0.66f
                val mx3 = w * 0.74f
                val lx3 = x3Start + (mx3 - x3Start) * progress
                val rx3 = x3End + (mx3 - x3End) * progress
                val ty3 = h * 0.66f + (h * 0.28f - h * 0.66f) * progress
                val by3 = h * 0.66f + (h * 0.74f - h * 0.66f) * progress
                drawLine(
                    color = tint,
                    start = Offset(lx3, ty3),
                    end = Offset(rx3, by3),
                    strokeWidth = barWidth,
                    cap = StrokeCap.Round
                )
            }

            DockIconType.SETTINGS_SLIDERS -> {
                // Two control sliders whose knobs slide across when selected
                val trackStroke = Stroke(width = 1.9.dp.toPx(), cap = StrokeCap.Round)
                val knobR = 2.6.dp.toPx()

                val yTop = h * 0.30f
                val yMid = h * 0.52f
                val yBot = h * 0.74f

                val topKnobX = w * (0.34f + 0.38f * progress)
                val botKnobX = w * (0.68f - 0.38f * progress)

                // Top track + sliding knob
                drawLine(tint, Offset(w * 0.16f, yTop), Offset(topKnobX - knobR, yTop), strokeWidth = 1.9.dp.toPx(), cap = StrokeCap.Round)
                drawLine(tint, Offset(topKnobX + knobR, yTop), Offset(w * 0.84f, yTop), strokeWidth = 1.9.dp.toPx(), cap = StrokeCap.Round)
                drawCircle(
                    color = tint,
                    radius = knobR,
                    center = Offset(topKnobX, yTop),
                    style = if (progress > 0.5f) Stroke(width = 2.1.dp.toPx()) else trackStroke
                )

                // Subtle middle accent line fades in when selected
                if (progress > 0.08f) {
                    val halfSpan = w * 0.34f * progress
                    drawLine(
                        color = tint.copy(alpha = 0.55f * progress),
                        start = Offset(w * 0.50f - halfSpan, yMid),
                        end = Offset(w * 0.50f + halfSpan, yMid),
                        strokeWidth = 1.6.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                // Bottom track + sliding knob
                drawLine(tint, Offset(w * 0.16f, yBot), Offset(botKnobX - knobR, yBot), strokeWidth = 1.9.dp.toPx(), cap = StrokeCap.Round)
                drawLine(tint, Offset(botKnobX + knobR, yBot), Offset(w * 0.84f, yBot), strokeWidth = 1.9.dp.toPx(), cap = StrokeCap.Round)
                drawCircle(
                    color = tint,
                    radius = knobR,
                    center = Offset(botKnobX, yBot),
                    style = if (progress > 0.5f) Stroke(width = 2.1.dp.toPx()) else trackStroke
                )
            }
        }
    }
}

/**
 * Floating 3D pill navigation dock.
 */
@Composable
fun FloatingNavDock(
    items: List<DockItem>,
    selectedRoute: String?,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val dockShape = RoundedCornerShape(32.dp)
    val dockBg = if (isDark) {
        MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.96f)
    } else {
        Color.White.copy(alpha = 0.96f)
    }
    val borderColor = if (isDark) {
        Color.White.copy(alpha = 0.12f)
    } else {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
    }
    val shadowColor = if (isDark) {
        Color.Black.copy(alpha = 0.7f)
    } else {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 20.dp,
                    shape = dockShape,
                    ambientColor = shadowColor,
                    spotColor = shadowColor
                )
                .clip(dockShape)
                .background(dockBg)
                .border(1.dp, borderColor, dockShape)
                .padding(horizontal = 6.dp, vertical = 6.dp)
        ) {
            val count = items.size.coerceAtLeast(1)
            val selectedIndex = items.indexOfFirst { it.route == selectedRoute }.coerceAtLeast(0)
            val tabWidth = maxWidth / count
            val indicatorOffset by animateDpAsState(
                targetValue = tabWidth * selectedIndex,
                animationSpec = spring(
                    dampingRatio = 0.72f,
                    stiffness = Spring.StiffnessMediumLow
                ),
                label = "dockIndicatorOffset"
            )

            // Sliding indicator pill
            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(tabWidth)
                    .height(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { item ->
                    val selected = item.route == selectedRoute
                    val itemTint by animateColorAsState(
                        targetValue = if (selected) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        label = "itemTint"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { onSelect(item.route) }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            MorphingDockIcon(
                                type = item.iconType,
                                selected = selected,
                                tint = itemTint
                            )
                            AnimatedVisibility(
                                visible = selected,
                                enter = fadeIn(tween(180)) + expandHorizontally(
                                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
                                ),
                                exit = fadeOut(tween(120)) + shrinkHorizontally(
                                    animationSpec = spring(stiffness = Spring.StiffnessMedium)
                                )
                            ) {
                                Row {
                                    Spacer(Modifier.width(7.dp))
                                    Text(
                                        text = item.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = itemTint
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
