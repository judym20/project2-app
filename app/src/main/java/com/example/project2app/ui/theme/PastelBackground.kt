package com.example.project2app.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

@Composable
fun PastelBackground(content: @Composable () -> Unit) {

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFFBF7))  // soft ivory base
            .drawBehind {

                val w = size.width
                val h = size.height

                // Mint
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xAAE4FFE9), // mint
                            Color.Transparent
                        ),
                        center = Offset(w * 0.2f, h * 0.7f),
                        radius = h * 0.9f
                    ),
                    size = size
                )

                // Pink glow
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xAAFFD8F5), // pink
                            Color.Transparent
                        ),
                        center = Offset(w * 0.8f, h * 0.3f),
                        radius = h * 0.8f
                    ),
                    size = size
                )

                // Indigo glow
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0x88C7D2FF), // soft indigo
                            Color.Transparent
                        ),
                        center = Offset(w * 0.8f, h * 0.95f),
                        radius = h * 1.0f
                    ),
                    size = size
                )

                // Lavender highlight
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0x66F4F1FF),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.5f, h * 0.05f),
                        radius = h * 0.5f
                    ),
                    size = size
                )
            }
    ) {
        content()
    }
}