package com.one066.smsnotify.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

object AuroraPalette {
    val LimeStart = Color(0xFFA8E063)
    val LeafEnd = Color(0xFF56AB2F)
    val MintGlow = Color(0xFFD9F99D)
    val Coral = Color(0xFFE11D48)
    val CoralBright = Color(0xFFFB7185)
}

private val AppShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun SmsNotifyTheme(
    preset: AppThemePreset = AppThemePreset.FRESH,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = preset.primaryDark,
            onPrimary = Color(0xFF0A140B),
            primaryContainer = preset.containerDark,
            onPrimaryContainer = Color(0xFFF1F5F9),
            secondary = preset.primaryDark,
            onSecondary = Color(0xFF0A140B),
            secondaryContainer = preset.containerDark.copy(alpha = 0.75f),
            onSecondaryContainer = Color(0xFFF1F5F9),
            error = AuroraPalette.CoralBright,
            onError = Color(0xFF4C0519),
            errorContainer = Color(0xFF881337),
            onErrorContainer = Color(0xFFFFE4E6),
            background = Color(0xFF0B0F13),
            onBackground = Color(0xFFF1F5F9),
            surface = Color(0xFF0B0F13),
            onSurface = Color(0xFFF1F5F9),
            onSurfaceVariant = Color(0xFF94A3B8),
            surfaceContainerLow = Color(0xFF131920),
            surfaceContainer = Color(0xFF182029),
            surfaceContainerHigh = Color(0xFF222C38),
            outline = Color(0xFF334155),
            outlineVariant = Color(0xFF1E293B)
        )
    } else {
        lightColorScheme(
            primary = preset.primaryLight,
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = preset.containerLight,
            onPrimaryContainer = Color(0xFF0F172A),
            secondary = preset.primaryLight,
            onSecondary = Color(0xFFFFFFFF),
            secondaryContainer = preset.containerLight.copy(alpha = 0.8f),
            onSecondaryContainer = Color(0xFF0F172A),
            error = AuroraPalette.Coral,
            onError = Color(0xFFFFFFFF),
            errorContainer = Color(0xFFFFE4E6),
            onErrorContainer = Color(0xFF4C0519),
            background = Color(0xFFF6F8FA),
            onBackground = Color(0xFF0F172A),
            surface = Color(0xFFF6F8FA),
            onSurface = Color(0xFF0F172A),
            onSurfaceVariant = Color(0xFF64748B),
            surfaceContainerLow = Color(0xFFFFFFFF),
            surfaceContainer = Color(0xFFF1F5F9),
            surfaceContainerHigh = Color(0xFFE7ECF3),
            outline = Color(0xFFCBD5E1),
            outlineVariant = Color(0xFFE2E8F0)
        )
    }

    CompositionLocalProvider(LocalAppThemePreset provides preset) {
        MaterialTheme(
            colorScheme = colorScheme,
            shapes = AppShapes,
            content = content
        )
    }
}
