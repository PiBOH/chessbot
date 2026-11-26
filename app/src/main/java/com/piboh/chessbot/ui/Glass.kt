package com.piboh.chessbot.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Liquid glass in the spirit of the PiBOH liquid glass reference: a neutral translucent pane with a
 * diffuse backdrop sheen, a bright bevel rim, a cool/warm chromatic fringe on the edge and a lift
 * shadow. Nothing is tinted blue: the pane only lets the surface behind it through.
 */
fun Modifier.liquidGlass(corner: Dp = 26.dp): Modifier {
    val shape = RoundedCornerShape(corner)
    return this
        .shadow(
            elevation = 18.dp,
            shape = shape,
            clip = false,
            ambientColor = Color.Black.copy(alpha = 0.35f),
            spotColor = Color.Black.copy(alpha = 0.45f),
        )
        .clip(shape)
        .drawWithCache {
            val width = size.width
            val height = size.height
            val reach = maxOf(width, height)
            val base = Brush.verticalGradient(
                listOf(
                    Color.White.copy(alpha = 0.11f),
                    Color.White.copy(alpha = 0.05f),
                    Color.White.copy(alpha = 0.02f),
                ),
            )
            val specular = Brush.radialGradient(
                colors = listOf(Color.White.copy(alpha = 0.20f), Color.Transparent),
                center = Offset(width * 0.18f, height * 0.02f),
                radius = reach * 0.60f,
            )
            val caustic = Brush.radialGradient(
                colors = listOf(Color.White.copy(alpha = 0.09f), Color.Transparent),
                center = Offset(width * 0.82f, height),
                radius = reach * 0.50f,
            )
            val rim = Brush.verticalGradient(
                listOf(
                    Color.White.copy(alpha = 0.58f),
                    Color.White.copy(alpha = 0.12f),
                    Color.White.copy(alpha = 0.05f),
                ),
            )
            // Two opposed fringes stand in for the refraction of the pane's edge.
            val fringe = Brush.linearGradient(
                colors = listOf(
                    Color(0xFF8FE6FF).copy(alpha = 0.28f),
                    Color.Transparent,
                    Color(0xFFFF9BD8).copy(alpha = 0.22f),
                ),
            )
            val radius = corner.toPx()
            val hairline = 1.dp.toPx()
            onDrawBehind {
                drawRect(base)
                drawRect(specular)
                drawRect(caustic)
                drawRoundRect(
                    brush = fringe,
                    cornerRadius = CornerRadius(radius),
                    style = Stroke(width = hairline * 1.8f),
                )
                drawRoundRect(
                    brush = rim,
                    topLeft = Offset(hairline, hairline),
                    size = Size(
                        (width - hairline * 2f).coerceAtLeast(0f),
                        (height - hairline * 2f).coerceAtLeast(0f),
                    ),
                    cornerRadius = CornerRadius((radius - hairline).coerceAtLeast(0f)),
                    style = Stroke(width = hairline),
                )
            }
        }
}

@Composable
fun GlassGroup(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = modifier.fillMaxWidth().liquidGlass(24.dp).padding(vertical = 4.dp),
        content = content,
    )
}
