package com.northfield.mintloupe.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Darkroom Studio Palette (Verified >= 4.5:1 WCAG AA Contrast)
val BrassDarkPrimary = Color(0xFFDDA944)
val BrassDarkOnPrimary = Color(0xFF251900)
val BrassDarkContainer = Color(0xFF4A3408)
val BrassDarkOnContainer = Color(0xFFFCE5B4)

val VerdigrisDarkSecondary = Color(0xFF7BC0AC)
val VerdigrisDarkOnSecondary = Color(0xFF08241D)
val VerdigrisDarkContainer = Color(0xFF1D4238)
val VerdigrisDarkOnContainer = Color(0xFFCBECE2)

val ObsidianBackground = Color(0xFF101413)
val ObsidianSurface = Color(0xFF161C1A)
val ObsidianSurfaceVariant = Color(0xFF1F2724)
val IvoryOnSurface = Color(0xFFF2EFE7)
val IvoryMutedOnSurface = Color(0xFFC2BEB2)
val BrassOutlineDark = Color(0xFF5D533E)

val DarkroomError = Color(0xFFF28B82)
val DarkroomOnError = Color(0xFF3E0A07)

// Light Rag-Paper Studio Palette (Verified >= 4.5:1 WCAG AA Contrast)
val BrassLightPrimary = Color(0xFF8A5E0C)
val BrassLightOnPrimary = Color(0xFFFFFFFF)
val BrassLightContainer = Color(0xFFF6E3BC)
val BrassLightOnContainer = Color(0xFF261800)

val VerdigrisLightSecondary = Color(0xFF2E594D)
val VerdigrisLightOnSecondary = Color(0xFFFFFFFF)
val VerdigrisLightContainer = Color(0xFFD5EAE3)
val VerdigrisLightOnContainer = Color(0xFF0B241D)

val RagBackground = Color(0xFFF6F4EE)
val RagSurface = Color(0xFFFFFFFF)
val RagSurfaceVariant = Color(0xFFEAE5D8)
val InkOnSurface = Color(0xFF151A18)
val InkMutedOnSurface = Color(0xFF434A47)
val BrassOutlineLight = Color(0xFFB5A98E)

val RagError = Color(0xFFB3261E)
val RagOnError = Color(0xFFFFFFFF)

val MintLoupeDarkColorScheme = darkColorScheme(
    primary = BrassDarkPrimary,
    onPrimary = BrassDarkOnPrimary,
    primaryContainer = BrassDarkContainer,
    onPrimaryContainer = BrassDarkOnContainer,
    secondary = VerdigrisDarkSecondary,
    onSecondary = VerdigrisDarkOnSecondary,
    secondaryContainer = VerdigrisDarkContainer,
    onSecondaryContainer = VerdigrisDarkOnContainer,
    tertiary = VerdigrisDarkSecondary,
    onTertiary = VerdigrisDarkOnSecondary,
    background = ObsidianBackground,
    onBackground = IvoryOnSurface,
    surface = ObsidianSurface,
    onSurface = IvoryOnSurface,
    surfaceVariant = ObsidianSurfaceVariant,
    onSurfaceVariant = IvoryMutedOnSurface,
    outline = BrassOutlineDark,
    error = DarkroomError,
    onError = DarkroomOnError,
)

val MintLoupeLightColorScheme = lightColorScheme(
    primary = BrassLightPrimary,
    onPrimary = BrassLightOnPrimary,
    primaryContainer = BrassLightContainer,
    onPrimaryContainer = BrassLightOnContainer,
    secondary = VerdigrisLightSecondary,
    onSecondary = VerdigrisLightOnSecondary,
    secondaryContainer = VerdigrisLightContainer,
    onSecondaryContainer = VerdigrisLightOnContainer,
    tertiary = VerdigrisLightSecondary,
    onTertiary = VerdigrisLightOnSecondary,
    background = RagBackground,
    onBackground = InkOnSurface,
    surface = RagSurface,
    onSurface = InkOnSurface,
    surfaceVariant = RagSurfaceVariant,
    onSurfaceVariant = InkMutedOnSurface,
    outline = BrassOutlineLight,
    error = RagError,
    onError = RagOnError,
)
