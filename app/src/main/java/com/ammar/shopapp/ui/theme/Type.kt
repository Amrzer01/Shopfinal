package com.ammar.shopapp.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.ammar.shopapp.R

// 1. Define the Cairo Font Family
val CairoFontFamily = FontFamily(
    Font(R.font.cairo_light, FontWeight.Normal), // Maps your file to Normal weight
    Font(R.font.cairo_light, FontWeight.Bold)   // Maps your file to Bold (since you only have one file)
)

// 2. Define the Typography using Cairo
val Typography = Typography(
    bodyLarge = TextStyle(
        fontFamily = CairoFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    ),
    titleLarge = TextStyle(
        fontFamily = CairoFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.sp
    ),
    labelSmall = TextStyle(
        fontFamily = CairoFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    )
    // You can override other styles (displayLarge, headlineMedium, etc.) here similarly
)