package com.teknohole.serakarsa.core.designsystem.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp), // sm: 0.25rem
    small = RoundedCornerShape(8.dp),      // DEFAULT: 0.5rem
    medium = RoundedCornerShape(Dimensions.buttonRadius),    // md: 0.75rem
    large = RoundedCornerShape(Dimensions.cardRadius),     // lg: 1rem
    extraLarge = RoundedCornerShape(24.dp), // xl: 1.5rem
)