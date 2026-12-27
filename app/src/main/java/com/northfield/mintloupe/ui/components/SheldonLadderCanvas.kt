package com.northfield.mintloupe.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.northfield.mintloupe.domain.NumismaticEngine
import kotlin.math.roundToInt

@Composable
fun SheldonLadderCanvas(
    score: Int,
    onScoreChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val primaryBrass = MaterialTheme.colorScheme.primary
    val secondaryVerdigris = MaterialTheme.colorScheme.secondary
    val trackBg = MaterialTheme.colorScheme.surfaceVariant
    val onTrack = MaterialTheme.colorScheme.onSurfaceVariant
    val haptics = LocalHapticFeedback.current
    var lastHapticScore by remember { mutableIntStateOf(score) }

    fun updateFromX(x: Float, width: Float) {
        val pad = 24f
        val usable = (width - pad * 2f).coerceAtLeast(1f)
        val fraction = ((x - pad) / usable).coerceIn(0f, 1f)
        val raw = (1 + fraction * 69f).roundToInt().coerceIn(1, 70)
        // Snap gently when within 1 point of major Sheldon detent stop
        val snapped = NumismaticEngine.sheldonDetentStops.firstOrNull { kotlin.math.abs(it - raw) <= 1 } ?: raw
        if (snapped != lastHapticScore) {
            lastHapticScore = snapped
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        onScoreChange(snapped)
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(68.dp)
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    updateFromX(offset.x, size.width.toFloat())
                }
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    updateFromX(change.position.x, size.width.toFloat())
                }
            },
    ) {
        val pad = 24f
        val usable = (size.width - pad * 2f).coerceAtLeast(1f)
        val railY = size.height * 0.56f

        // Base ruler track
        drawRoundRect(
            color = trackBg,
            topLeft = Offset(pad, railY - 6f),
            size = Size(usable, 12f),
            cornerRadius = CornerRadius(6f, 6f),
        )

        val activeFraction = ((score - 1) / 69f).coerceIn(0f, 1f)
        val activeX = pad + activeFraction * usable

        // Active brass progression fill
        drawRoundRect(
            color = primaryBrass,
            topLeft = Offset(pad, railY - 6f),
            size = Size((activeX - pad).coerceAtLeast(4f), 12f),
            cornerRadius = CornerRadius(6f, 6f),
        )

        // Stepped numismatic detent notches
        NumismaticEngine.sheldonDetentStops.forEach { stop ->
            val f = (stop - 1) / 69f
            val x = pad + f * usable
            val reached = stop <= score
            val tickTop = if (stop in listOf(1, 20, 40, 50, 60, 65, 70)) railY - 22f else railY - 14f
            drawLine(
                color = if (reached) primaryBrass else onTrack.copy(alpha = 0.5f),
                start = Offset(x, tickTop),
                end = Offset(x, railY - 8f),
                strokeWidth = if (stop in listOf(1, 40, 60, 70)) 3.5f else 2f,
                cap = StrokeCap.Round,
            )
        }

        // Tactile stepped brass thumb
        drawCircle(
            color = secondaryVerdigris,
            radius = 16f,
            center = Offset(activeX, railY),
        )
        drawCircle(
            color = primaryBrass,
            radius = 11f,
            center = Offset(activeX, railY),
        )
    }
}
