package com.teknohole.serakarsa.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.teknohole.serakarsa.core.designsystem.R


val plusJakartaSansFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans_medium, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans_semibold, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans_bold, FontWeight.Bold),
    Font(R.font.plus_jakarta_sans_extrabold, FontWeight.ExtraBold),
)

val baseline = Typography()

val AppTypography = Typography(
    displayLarge = baseline.displayLarge.copy(fontFamily = plusJakartaSansFamily),
    displayMedium = baseline.displayMedium.copy(fontFamily = plusJakartaSansFamily),
    displaySmall = baseline.displaySmall.copy(fontFamily = plusJakartaSansFamily),
    headlineLarge = baseline.headlineLarge.copy(fontFamily = plusJakartaSansFamily),
    headlineMedium = baseline.headlineMedium.copy(fontFamily = plusJakartaSansFamily),
    headlineSmall = baseline.headlineSmall.copy(fontFamily = plusJakartaSansFamily),
    titleLarge = baseline.titleLarge.copy(fontFamily = plusJakartaSansFamily),
    titleMedium = baseline.titleMedium.copy(fontFamily = plusJakartaSansFamily),
    titleSmall = baseline.titleSmall.copy(fontFamily = plusJakartaSansFamily),
    bodyLarge = baseline.bodyLarge.copy(fontFamily = plusJakartaSansFamily),
    bodyMedium = baseline.bodyMedium.copy(fontFamily = plusJakartaSansFamily),
    bodySmall = baseline.bodySmall.copy(fontFamily = plusJakartaSansFamily),
    labelLarge = baseline.labelLarge.copy(fontFamily = plusJakartaSansFamily),
    labelMedium = baseline.labelMedium.copy(fontFamily = plusJakartaSansFamily),
    labelSmall = baseline.labelSmall.copy(fontFamily = plusJakartaSansFamily),
)
