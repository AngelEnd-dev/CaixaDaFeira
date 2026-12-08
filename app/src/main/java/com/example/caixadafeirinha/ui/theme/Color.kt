package com.example.caixadafeirinha.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val PurpleBgTop = Color(0xFF17131F)
val PurpleBg = Color(0xFF0F0D14)
val PurpleCard = Color(0xFF1F1B29)
val PurpleCardHigh = Color(0xFF2B2639)
val PurpleBorder = Color(0xFF332D44)

val TextSecondary = Color(0xFFB9B4C6)

val PurplePrimary = Color(0xFF4A148C)
val PurpleSecondary = Color(0xFF7B2CBF)
val PurpleAccent = Color(0xFF9B5DE5)
val Lilac = Color(0xFFD9C2FA)

val DarkGold = Color(0xFFFFC94D)
val DarkGreen = Color(0xFF4ADE80)
val DarkRed = Color(0xFFFF6B6B)

val LightBgTop = Color(0xFFFFFFFF)
val LightBg = Color(0xFFF4F0FA)
val LightCard = Color(0xFFFFFFFF)
val LightCardHigh = Color(0xFFEDE7F6)
val LightBorder = Color(0xFFD6CCE6)
val LightText = Color(0xFF1B1626)
val LightTextSecondary = Color(0xFF5E5870)
val LightPrimary = Color(0xFF6D35C9)
val LightError = Color(0xFFC62828)
val LightGold = Color(0xFFB7791F)
val LightGreen = Color(0xFF1E7B4B)

val SunBg = Color(0xFFFFFFFF)
val SunCardHigh = Color(0xFFEFEFEF)
val SunBorder = Color(0xFF3A3A3A)
val SunText = Color(0xFF000000)
val SunTextSecondary = Color(0xFF222222)
val SunPrimary = Color(0xFF4A148C)
val SunError = Color(0xFFB00020)
val SunGold = Color(0xFF8A5A00)
val SunGreen = Color(0xFF0B5D2E)

val Green: Color
    @Composable get() = LocalAppColors.current.success
val Red: Color
    @Composable get() = LocalAppColors.current.danger
val Gold: Color
    @Composable get() = LocalAppColors.current.gold