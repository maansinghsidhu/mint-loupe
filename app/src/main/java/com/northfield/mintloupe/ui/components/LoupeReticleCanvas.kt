package com.northfield.mintloupe.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import com.northfield.mintloupe.domain.OpticalFilterMode
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun LoupeReticleCanvas(
    rakingAngleDeg: Int,
    edgeContrastGain: Float,
    zoomLevel: Float,
    filterMode: OpticalFilterMode,
    showCalibrationCoin: Boolean,
    onRakingAngleChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val primaryBrass = MaterialTheme.colorScheme.primary
    val secondaryVerdigris = MaterialTheme.colorScheme.secondary
    val haptics = LocalHapticFeedback.current
    var lastDetentBucket by remember { mutableIntStateOf(rakingAngleDeg / 15) }

    fun updateAngleFromPoint(point: Offset, size: Size) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val dx = point.x - center.x
        val dy = point.y - center.y
        val rawDeg = ((atan2(dy.toDouble(), dx.toDouble()) * 180.0 / PI) + 360.0) % 360.0
        val rounded = rawDeg.roundToInt() % 360
        val bucket = rounded / 15
        if (bucket != lastDetentBucket) {
            lastDetentBucket = bucket
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        onRakingAngleChange(rounded)
    }

    Box(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        updateAngleFromPoint(
                            offset,
                            Size(size.width.toFloat(), size.height.toFloat()),
                        )
                    }
                }
                .pointerInput(Unit) {
                    detectDragGestures { change, _ ->
                        change.consume()
                        updateAngleFromPoint(
                            change.position,
                            Size(size.width.toFloat(), size.height.toFloat()),
                        )
                    }
                },
        ) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val minDim = size.minDimension
            val outerRingRadius = minDim * 0.44f
            val innerLensRadius = minDim * 0.34f
            val angleRad = (rakingAngleDeg * PI / 180.0).toFloat()

            // Optical filter tint across the lens field
            val tintOverlay = when (filterMode) {
                OpticalFilterMode.NATURAL -> Color.Transparent
                OpticalFilterMode.RAKING_CONTRAST -> primaryBrass.copy(alpha = 0.08f + edgeContrastGain * 0.14f)
                OpticalFilterMode.NEGATIVE_INVERT -> Color(0xFF1D4238).copy(alpha = 0.38f)
                OpticalFilterMode.EDGE_RELIEF -> secondaryVerdigris.copy(alpha = 0.18f + edgeContrastGain * 0.15f)
            }
            if (tintOverlay != Color.Transparent) {
                drawCircle(
                    color = tintOverlay,
                    radius = innerLensRadius,
                    center = center,
                )
            }

            // Calibration silver coin relief when live camera feed is inactive
            if (showCalibrationCoin) {
                val coinRadius = (innerLensRadius * (0.58f + (zoomLevel - 1f) * 0.04f))
                    .coerceAtMost(innerLensRadius * 0.92f)
                val lightX = center.x + cos(angleRad) * coinRadius * 0.55f
                val lightY = center.y + sin(angleRad) * coinRadius * 0.55f
                val coinBrush = when (filterMode) {
                    OpticalFilterMode.NEGATIVE_INVERT -> Brush.radialGradient(
                        colors = listOf(Color(0xFF283431), Color(0xFF7CA498), Color(0xFF141A18)),
                        center = Offset(lightX, lightY),
                        radius = coinRadius * 1.35f,
                    )
                    OpticalFilterMode.EDGE_RELIEF -> Brush.radialGradient(
                        colors = listOf(Color(0xFFF6E3BC), Color(0xFF3D6B5E), Color(0xFF101413)),
                        center = Offset(lightX, lightY),
                        radius = coinRadius * 1.25f,
                    )
                    else -> Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFEBE5D5),
                            Color(0xFFB3AA93),
                            Color(0xFF6B6556),
                        ),
                        center = Offset(lightX, lightY),
                        radius = coinRadius * 1.35f,
                    )
                }
                drawCircle(brush = coinBrush, radius = coinRadius, center = center)

                // Reeded rim & die relief rings
                drawCircle(
                    color = primaryBrass.copy(alpha = 0.65f),
                    radius = coinRadius * 0.91f,
                    center = center,
                    style = Stroke(
                        width = 2.5f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 4f), 0f),
                    ),
                )
                drawCircle(
                    color = Color.Black.copy(alpha = 0.25f + edgeContrastGain * 0.2f),
                    radius = coinRadius * 0.66f,
                    center = center,
                    style = Stroke(width = 2f),
                )
                // Mint mark inspection target zone (6 o'clock above rim)
                val mmCenter = Offset(center.x, center.y + coinRadius * 0.56f)
                drawCircle(
                    color = primaryBrass.copy(alpha = 0.85f),
                    radius = coinRadius * 0.16f,
                    center = mmCenter,
                    style = Stroke(width = 2.2f),
                )
            }

            // Directional raking-light beam cone
            val beamOrigin = Offset(
                center.x + cos(angleRad) * outerRingRadius,
                center.y + sin(angleRad) * outerRingRadius,
            )
            drawLine(
                brush = Brush.linearGradient(
                    colors = listOf(primaryBrass.copy(alpha = 0.85f), Color.Transparent),
                    start = beamOrigin,
                    end = center,
                ),
                start = beamOrigin,
                end = center,
                strokeWidth = 6f + edgeContrastGain * 8f,
                cap = StrokeCap.Round,
            )

            // Outer brass bezel ring & degree calibration ticks
            drawCircle(
                color = primaryBrass.copy(alpha = 0.35f),
                radius = outerRingRadius,
                center = center,
                style = Stroke(width = 3f),
            )
            for (deg in 0 until 360 step 15) {
                val rad = (deg * PI / 180.0).toFloat()
                val isMajor = deg % 45 == 0
                val tickInner = outerRingRadius - if (isMajor) 16f else 9f
                val tickOuter = outerRingRadius + if (isMajor) 6f else 2f
                drawLine(
                    color = if (isMajor) primaryBrass else primaryBrass.copy(alpha = 0.45f),
                    start = Offset(center.x + cos(rad) * tickInner, center.y + sin(rad) * tickInner),
                    end = Offset(center.x + cos(rad) * tickOuter, center.y + sin(rad) * tickOuter),
                    strokeWidth = if (isMajor) 3f else 1.5f,
                )
            }

            // Inner lens optical reticle & millimeter crosshairs
            drawCircle(
                color = secondaryVerdigris.copy(alpha = 0.75f),
                radius = innerLensRadius,
                center = center,
                style = Stroke(width = 2f),
            )
            val gap = innerLensRadius * 0.22f
            drawLine(
                color = secondaryVerdigris.copy(alpha = 0.55f),
                start = Offset(center.x - innerLensRadius, center.y),
                end = Offset(center.x - gap, center.y),
                strokeWidth = 1.5f,
            )
            drawLine(
                color = secondaryVerdigris.copy(alpha = 0.55f),
                start = Offset(center.x + gap, center.y),
                end = Offset(center.x + innerLensRadius, center.y),
                strokeWidth = 1.5f,
            )
            drawLine(
                color = secondaryVerdigris.copy(alpha = 0.55f),
                start = Offset(center.x, center.y - innerLensRadius),
                end = Offset(center.x, center.y - gap),
                strokeWidth = 1.5f,
            )
            drawLine(
                color = secondaryVerdigris.copy(alpha = 0.55f),
                start = Offset(center.x, center.y + gap),
                end = Offset(center.x, center.y + innerLensRadius),
                strokeWidth = 1.5f,
            )

            // Raking-light azimuth thumb knob on outer ring
            drawCircle(
                color = Color(0xFF101413),
                radius = 15f,
                center = beamOrigin,
            )
            drawCircle(
                color = primaryBrass,
                radius = 11f,
                center = beamOrigin,
            )
        }
    }
}
