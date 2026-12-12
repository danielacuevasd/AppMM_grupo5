package com.example.appmm_grupo5.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import com.example.appmm_grupo5.model.AjustesAccesibilidad

// Los botones principales usan verde con texto blanco (alto contraste)
// y el dorado se usa como color secundario con texto verde.
private val EsquemaMarca = lightColorScheme(
    primary = VerdeMartini,
    onPrimary = Blanco,
    primaryContainer = DoradoClaro,
    onPrimaryContainer = VerdeMartini,
    secondary = DoradoMartini,
    onSecondary = VerdeMartini,
    secondaryContainer = DoradoClaro,
    onSecondaryContainer = TextoPrincipal,
    tertiary = VerdeClaro,
    onTertiary = TextoPrincipal,
    background = FondoClaro,
    onBackground = TextoPrincipal,
    surface = Blanco,
    onSurface = TextoPrincipal,
    surfaceVariant = SuperficieGris,
    onSurfaceVariant = TextoSecundario,
    error = ErrorRojo,
    onError = Blanco
)

// Paleta de alto contraste: texto negro sobre blanco (21:1), botones en verde muy oscuro
// (13,9:1 con texto blanco) y bordes negros para distinguir bien los campos.
private val EsquemaAltoContraste = lightColorScheme(
    primary = Color(0xFF00332B),
    onPrimary = Blanco,
    primaryContainer = Color(0xFFFFF3C4),
    onPrimaryContainer = Color(0xFF000000),
    secondary = Color(0xFF5A4A00),
    onSecondary = Blanco,
    secondaryContainer = Color(0xFFFFF3C4),
    onSecondaryContainer = Color(0xFF000000),
    tertiary = Color(0xFF005A2B),
    onTertiary = Blanco,
    background = Blanco,
    onBackground = Color(0xFF000000),
    surface = Blanco,
    onSurface = Color(0xFF000000),
    surfaceVariant = Color(0xFFE6E6E6),
    onSurfaceVariant = Color(0xFF000000),
    outline = Color(0xFF000000),
    outlineVariant = Color(0xFF404040),
    error = Color(0xFF8C0009),
    onError = Blanco
)

// Tema global de la aplicación: se aplica en MainActivity.
// Los ajustes de accesibilidad cambian la paleta y el tamaño de toda la letra de la app.
@Composable
fun AppMM_grupo5Theme(
    ajustes: AjustesAccesibilidad = AjustesAccesibilidad(),
    content: @Composable () -> Unit
) {
    val densidad = LocalDensity.current
    val densidadAjustada = Density(
        density = densidad.density,
        fontScale = ajustes.fontScaleFinal(densidad.fontScale)
    )

    CompositionLocalProvider(LocalDensity provides densidadAjustada) {
        MaterialTheme(
            colorScheme = if (ajustes.altoContraste) EsquemaAltoContraste else EsquemaMarca,
            typography = Typography,
            content = content
        )
    }
}