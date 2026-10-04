package com.kirillex.multilingo.presentation.main

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kirillex.multilingo.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onTimeout: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(2000)
        onTimeout()
    }

    val infiniteTransition = rememberInfiniteTransition(label = "splash")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF42A5F5), Color(0xFF1976D2))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Decorative background shapes (matching the launch screen style)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            // Top orange shape
            val orangePath = Path().apply {
                moveTo(0f, 0f)
                lineTo(width * 0.3f, 0f)
                quadraticTo(width * 0.2f, height * 0.15f, 0f, height * 0.2f)
                close()
            }
            drawPath(orangePath, BrandOrange)

            // Bottom orange shape
            val orangeBottomPath = Path().apply {
                moveTo(0f, height)
                lineTo(width * 0.5f, height)
                quadraticTo(width * 0.3f, height * 0.7f, 0f, height * 0.6f)
                close()
            }
            drawPath(orangeBottomPath, BrandOrange)
            
            // White wave detail
            val whitePath = Path().apply {
                moveTo(width, 0f)
                lineTo(width * 0.7f, 0f)
                quadraticTo(width * 0.8f, height * 0.1f, width, height * 0.15f)
                close()
            }
            drawPath(whitePath, Color.White.copy(alpha = 0.2f))
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.scale(scale)
        ) {
            Spacer(modifier = Modifier.height(24.dp))
            Row {
                Text(
                    text = "multi",
                    fontFamily = titleBarFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 45.sp,
                    color = BrandOrange
                )
                Text(
                    text = "lingo",
                    fontFamily = titleBarFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 45.sp,
                    color = Color.White
                )
            }
            Text(
                text = "& literal",
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 18.sp,
                fontFamily = titleBarFont
            )
        }
    }
}
