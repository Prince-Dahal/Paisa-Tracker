package com.example.paisatracker.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.paisatracker.ui.theme.ForestPrimary
import com.example.paisatracker.ui.theme.ForestPrimaryDark
import com.example.paisatracker.ui.theme.ForestPrimaryLight
import com.example.paisatracker.ui.theme.SurfaceGlass
import com.example.paisatracker.ui.theme.SurfaceGlassBorder

/**
 * Click feedback with scale micro-interaction.
 */
@Composable
fun Modifier.bounceClick(
    enabled: Boolean = true,
    onClick: () -> Unit = {}
): Modifier {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.96f else 1f,
        animationSpec = tween(durationMillis = 120),
        label = "bounceClickScale"
    )

    return this
        .scale(scale)
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = enabled,
            onClick = onClick
        )
}

/**
 * Premium Glassmorphic Card Container.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    backgroundColor: Color = SurfaceGlass,
    borderColor: Color = SurfaceGlassBorder,
    borderWidth: Dp = 1.dp,
    elevation: Dp = 6.dp,
    shadowColor: Color = Color(0x0F0F5A47),
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val clickableModifier = if (onClick != null) {
        Modifier.bounceClick(onClick = onClick)
    } else Modifier

    Box(
        modifier = modifier
            .then(clickableModifier)
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = shadowColor,
                spotColor = shadowColor
            )
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        backgroundColor,
                        backgroundColor.copy(alpha = (backgroundColor.alpha * 0.92f).coerceIn(0f, 1f))
                    )
                )
            )
            .border(
                width = borderWidth,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        borderColor,
                        borderColor.copy(alpha = 0.2f)
                    )
                ),
                shape = shape
            ),
        content = content
    )
}

/**
 * 3D Premium Hero Financial Gradient Card with soft inner sheen.
 */
@Composable
fun Hero3DCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(28.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val clickableModifier = if (onClick != null) {
        Modifier.bounceClick(onClick = onClick)
    } else Modifier

    val gradientBrush = Brush.linearGradient(
        colors = listOf(
            ForestPrimaryLight,
            ForestPrimary,
            ForestPrimaryDark
        )
    )

    Box(
        modifier = modifier
            .then(clickableModifier)
            .shadow(
                elevation = 16.dp,
                shape = shape,
                ambientColor = ForestPrimary.copy(alpha = 0.35f),
                spotColor = ForestPrimaryDark.copy(alpha = 0.45f)
            )
            .clip(shape)
            .background(brush = gradientBrush)
            .drawBehind {
                // Subtle 3D glossy highlight on top
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.18f),
                            Color.Transparent
                        ),
                        endY = size.height * 0.35f
                    )
                )
            }
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.35f),
                        Color.White.copy(alpha = 0.05f)
                    )
                ),
                shape = shape
            ),
        content = content
    )
}
