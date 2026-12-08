package com.example.caixadafeirinha.domain.model

import com.example.caixadafeirinha.domain.enumClass.ThemeMode

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val fontScale: Float = 1f,
    val privacyMode: Boolean = false
) {
    companion object {
        const val FONT_SCALE_MIN = 0.85f
        const val FONT_SCALE_MAX = 1.4f
    }
}