package com.teknohole.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.teknohole.designsystem.R


val plusJakartaSansFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans_medium, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans_semibold, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans_bold, FontWeight.Bold),
    Font(R.font.plus_jakarta_sans_extrabold, FontWeight.ExtraBold),
)


// Default Material 3 typography values
val baseline = Typography()


val AppTypography = Typography(
    // mapped to metric-display (nearest fit) or custom usage
    displayLarge = TextStyle(
        fontFamily = plusJakartaSansFamily,
        fontSize = 28.sp,
        fontWeight = FontWeight.Bold, // 700
        lineHeight = 34.sp,
        letterSpacing = (-0.02).sp
    ),
    displayMedium = baseline.displayMedium.copy(fontFamily = plusJakartaSansFamily),
    displaySmall = baseline.displaySmall.copy(fontFamily = plusJakartaSansFamily),

    // mapped to headline-xl
    headlineLarge = TextStyle(
        fontFamily = plusJakartaSansFamily,
        fontSize = 32.sp,
        fontWeight = FontWeight.Bold, // 700
        lineHeight = 40.sp,
        letterSpacing = (-0.02).sp
    ),
    // mapped to headline-lg
    headlineMedium = TextStyle(
        fontFamily = plusJakartaSansFamily,
        fontSize = 24.sp,
        fontWeight = FontWeight.Bold, // 700
        lineHeight = 32.sp,
        letterSpacing = (-0.015).sp
    ),
    // mapped to headline-md
    headlineSmall = TextStyle(
        fontFamily = plusJakartaSansFamily,
        fontSize = 20.sp,
        fontWeight = FontWeight.SemiBold, // 600
        lineHeight = 28.sp,
        letterSpacing = (-0.01).sp
    ),

    // mapped to headline-sm (closest to titleLarge in M3)
    titleLarge = TextStyle(
        fontFamily = plusJakartaSansFamily,
        fontSize = 16.sp,
        fontWeight = FontWeight.SemiBold, // 600
        lineHeight = 24.sp
    ),
    titleMedium = baseline.titleMedium.copy(fontFamily = plusJakartaSansFamily),
    titleSmall = baseline.titleSmall.copy(fontFamily = plusJakartaSansFamily),

    // mapped to body-lg
    bodyLarge = TextStyle(
        fontFamily = plusJakartaSansFamily,
        fontSize = 16.sp,
        fontWeight = FontWeight.Normal, // 400
        lineHeight = 24.sp
    ),
    // mapped to body-md
    bodyMedium = TextStyle(
        fontFamily = plusJakartaSansFamily,
        fontSize = 14.sp,
        fontWeight = FontWeight.Normal, // 400
        lineHeight = 20.sp
    ),
    // mapped to body-sm
    bodySmall = TextStyle(
        fontFamily = plusJakartaSansFamily,
        fontSize = 12.sp,
        fontWeight = FontWeight.Normal, // 400
        lineHeight = 16.sp
    ),

    // mapped to label-lg
    labelLarge = TextStyle(
        fontFamily = plusJakartaSansFamily,
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold, // 600
        lineHeight = 20.sp,
        letterSpacing = 0.01.sp
    ),
    // mapped to label-md
    labelMedium = TextStyle(
        fontFamily = plusJakartaSansFamily,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold, // 600
        lineHeight = 16.sp,
        letterSpacing = 0.02.sp
    ),
    // mapped to label-sm
    labelSmall = TextStyle(
        fontFamily = plusJakartaSansFamily,
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold, // 700
        lineHeight = 12.sp,
        letterSpacing = 0.04.sp
    )
)