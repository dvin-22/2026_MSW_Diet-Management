package com.example.diet_management.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** 차트 전용 탄수화물·단백질·지방 색상 세트. */
data class MacroColors(
    val carb: Color,
    val protein: Color,
    val fat: Color,
)

val LightMacroColors = MacroColors(
    carb = Color(0xFFE8604A),
    protein = Color(0xFF2E8B7A),
    fat = Color(0xFFB87500),
)

val DarkMacroColors = MacroColors(
    carb = Color(0xFFFF9A85),
    protein = Color(0xFF6FD3BF),
    fat = Color(0xFFF5C065),
)

val LocalMacroColors = staticCompositionLocalOf { LightMacroColors }

/** 테마에서 쉽게 차트 색상을 가져다 쓸 수 있게 하는 확장 속성. */
val MaterialTheme.macroColors: MacroColors
    @Composable
    @ReadOnlyComposable
    get() = LocalMacroColors.current
