package org.exodus.connect.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val Navy = Color(0xFF181818)      // charcoal 900
val Cream = Color(0xFFFAF9EF)
val Ink = Color(0xFF181818)
val InkSoft = Color(0xFF33363A)
val LiveRed = Color(0xFFB8681B)
val Green = Color(0xFF2E5A44)
val Rust = Color(0xFFB8681B)
val Blue = Color(0xFF181818)      // Add to Calendar button: black
val Ochre = Color(0xFFD9822B)     // ochre 500: Happening Now heading
val CreamBar = Color(0xFFFAF9EF)
val Teal = Color(0xFF2E5A44)

@Composable
fun ConnectTheme(content: @Composable () -> Unit) {
    val base = Typography()
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Navy, onPrimary = Color.White,
            secondary = Rust, background = Cream, onBackground = Ink,
            surface = Color.White, onSurface = Ink, error = LiveRed
        ),
        typography = base.copy(
            // Larger than Material defaults for easy reading.
            headlineSmall = base.headlineSmall.copy(fontSize = 26.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold),
            titleLarge = base.titleLarge.copy(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold),
            titleMedium = base.titleMedium.copy(fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.Bold),
            bodyLarge = base.bodyLarge.copy(fontSize = 18.sp, lineHeight = 26.sp),
            bodyMedium = base.bodyMedium.copy(fontSize = 16.sp, lineHeight = 22.sp),
            labelLarge = base.labelLarge.copy(fontSize = 17.sp, fontWeight = FontWeight.Bold)
        ),
        shapes = Shapes(
            small = RoundedCornerShape(12.dp),
            medium = RoundedCornerShape(16.dp),
            large = RoundedCornerShape(20.dp)
        ),
        content = content
    )
}
