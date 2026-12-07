package com.example.catatankuliah.catatankuliah.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val GreenBlackColorScheme = darkColorScheme(
    primary = HijauPrimer,
    onPrimary = HijauTeksGelap,
    primaryContainer = HijauContainerGelap,
    onPrimaryContainer = HijauMintSekunder,
    secondary = HijauMintSekunder,
    onSecondary = HijauTeksGelap,
    secondaryContainer = HitamKartuAlt,
    onSecondaryContainer = PutihKehijauanTeks,
    tertiary = HijauTersier,
    background = HitamPekatBg,
    onBackground = PutihKehijauanTeks,
    surface = HitamKartuSurface,
    onSurface = PutihKehijauanTeks,
    surfaceVariant = HitamKartuAlt,
    onSurfaceVariant = AbuKehijauanTeks,
    outline = GarisHijauRedup,
    error = MerahHapus
)

@Composable
fun CatatanKuliahTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = GreenBlackColorScheme,
        typography = Typography,
        content = content
    )
}
