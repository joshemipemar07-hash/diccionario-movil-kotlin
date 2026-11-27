package com.example.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

// Esquema de colores para el modo oscuro de la aplicación
private val DarkColorScheme = darkColorScheme(
    primary = PrimaryBlueDark,
    secondary = SecondaryTealDark,
    tertiary = TertiaryIndigo,
    background = BackgroundDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceLight
)

// Esquema de colores para el modo claro (predeterminado para lectura y exposición)
private val LightColorScheme = lightColorScheme(
    primary = PrimaryBlue,
    onPrimary = OnPrimaryWhite,
    primaryContainer = PrimaryContainerBlue,
    onPrimaryContainer = OnPrimaryContainerBlue,
    secondary = SecondaryTeal,
    onSecondary = OnSecondaryWhite,
    secondaryContainer = SecondaryContainerTeal,
    onSecondaryContainer = OnSecondaryContainerTeal,
    tertiary = TertiaryIndigo,
    background = BackgroundLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceDark,
    outline = OutlineGray
)

// Composable principal del tema que envuelve la interfaz en MaterialTheme
@Composable
fun AppTheme(
    // Detecta automáticamente si el sistema está en tema oscuro
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Desactivado por defecto para que prevalezca la paleta propia del proyecto y no la del fondo de pantalla
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        // Si se habilita dynamicColor en Android 12+, usa los colores dinámicos del sistema
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        // Aplica esquema oscuro o claro según el estado del sistema
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}