package com.piboh.chessbot.overlay

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.piboh.chessbot.R
import com.piboh.chessbot.core.AppGraph
import com.piboh.chessbot.core.SessionBus
import com.piboh.chessbot.data.Settings
import com.piboh.chessbot.ui.Accent
import com.piboh.chessbot.ui.Mint
import com.piboh.chessbot.ui.TextSecondary
import com.piboh.chessbot.ui.TextTertiary
import com.piboh.chessbot.ui.liquidGlass

/** Gemini-style compact bar: evaluation, engine thoughts and whose move it is. Drag it anywhere. */
@Composable
fun OverlayBar(onStop: () -> Unit, onDrag: (Float, Float) -> Unit, onDragEnd: () -> Unit) {
    val thought by SessionBus.thought.collectAsState()
    val ourTurn by SessionBus.ourTurn.collectAsState()
    val board by SessionBus.board.collectAsState()
    val settings by AppGraph.settings.settings.collectAsState(initial = Settings())

    val status = when {
        thought.thinking -> stringResource(R.string.overlay_thinking)
        // Without a recognised board "waiting for the opponent" was a lie, and it is the first
        // thing a new user sees.
        board == null -> stringResource(R.string.overlay_searching)
        ourTurn -> stringResource(R.string.overlay_turn_you)
        else -> stringResource(R.string.overlay_turn_waiting)
    }

    Row(
        modifier = Modifier
            .widthIn(min = 220.dp, max = 340.dp)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = onDragEnd,
                    onDragCancel = onDragEnd,
                ) { change, amount ->
                    change.consume()
                    onDrag(amount.x, amount.y)
                }
            }
            .liquidGlass(30.dp)
            .padding(start = 10.dp, end = 4.dp, top = 10.dp, bottom = 10.dp)
            .animateContentSize(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            Icons.Filled.Menu,
            contentDescription = null,
            tint = TextTertiary,
            modifier = Modifier.size(16.dp),
        )
        Spacer(Modifier.width(8.dp))

        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(Accent, Mint))),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = if (settings.showThoughts) thought.evalLabel else "♞",
                color = Color(0xFF0B0B10),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
            )
        }

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Pulse(active = thought.thinking)
                Text(status, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                if (settings.showThoughts && thought.depth > 0) {
                    Text(
                        stringResource(R.string.overlay_depth, thought.depth),
                        color = TextSecondary,
                        fontSize = 12.sp,
                    )
                }
            }
            if (settings.showThoughts && thought.pv.isNotBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = thought.pv,
                    color = TextSecondary,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        IconButton(onClick = onStop) {
            Icon(Icons.Filled.Close, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun Pulse(active: Boolean) {
    val transition = rememberInfiniteTransition(label = "pulse")
    val alpha by transition.animateFloat(
        initialValue = if (active) 0.25f else 0.8f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "pulseAlpha",
    )
    Box(
        Modifier
            .size(7.dp)
            .clip(CircleShape)
            .background(if (active) Mint.copy(alpha = alpha) else TextSecondary),
    )
}
