package com.example.todoapplication.ui.main

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp
import com.example.todoapplication.theme.PastelPink

@Composable
fun AbstractBackground(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        // Top-left soft pink brush stroke
        drawPinkBrushStroke(
            center = Offset(-50.dp.toPx(), -20.dp.toPx()),
            radiusX = 180.dp.toPx(),
            radiusY = 150.dp.toPx()
        )

        // Bottom-right soft pink brush stroke
        drawPinkBrushStroke(
            center = Offset(width + 40.dp.toPx(), height - 80.dp.toPx()),
            radiusX = 200.dp.toPx(),
            radiusY = 170.dp.toPx()
        )

        // Bottom-right mustard yellow accent circle
        drawCircle(
            color = Color(0xFFC59F3F).copy(alpha = 0.85f),
            radius = 70.dp.toPx(),
            center = Offset(width - 20.dp.toPx(), height - 60.dp.toPx())
        )

        // Scattered black dots at the bottom
        val dots = listOf(
            Offset(width * 0.25f, height - 80.dp.toPx()),
            Offset(width * 0.3f, height - 120.dp.toPx()),
            Offset(width * 0.45f, height - 160.dp.toPx()),
            Offset(width * 0.5f, height - 90.dp.toPx()),
            Offset(width * 0.55f, height - 140.dp.toPx()),
            Offset(width * 0.65f, height - 70.dp.toPx()),
            Offset(width * 0.72f, height - 110.dp.toPx()),
            Offset(width * 0.85f, height - 150.dp.toPx()),
            Offset(width * 0.38f, height - 60.dp.toPx()),
            Offset(width * 0.62f, height - 50.dp.toPx())
        )

        dots.forEach { dot ->
            drawCircle(
                color = Color(0xFF202020),
                radius = 3.dp.toPx(),
                center = dot
            )
        }
    }
}

private fun DrawScope.drawPinkBrushStroke(
    center: Offset,
    radiusX: Float,
    radiusY: Float
) {
    // Draws a soft brush-stroke-like shape using overlapping ovals/circles with transparency
    drawOval(
        color = PastelPink.copy(alpha = 0.4f),
        topLeft = Offset(center.x - radiusX, center.y - radiusY),
        size = Size(radiusX * 2, radiusY * 2)
    )
    
    // Additional offset oval to make it look "brushed"
    drawOval(
        color = PastelPink.copy(alpha = 0.3f),
        topLeft = Offset(center.x - radiusX * 0.8f, center.y - radiusY * 0.9f),
        size = Size(radiusX * 1.6f, radiusY * 1.8f)
    )
}
