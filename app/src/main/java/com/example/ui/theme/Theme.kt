package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class DemographicPalette(
  val maleAccent: Color,
  val maleOnAccent: Color,
  val maleContainer: Color,
  val maleOnContainer: Color,
  val maleTrack: Color,
  val maleBorder: Color,
  val femaleAccent: Color,
  val femaleOnAccent: Color,
  val femaleContainer: Color,
  val femaleOnContainer: Color,
  val femaleTrack: Color,
  val femaleBorder: Color,
)

private val LightDemographicPalette = DemographicPalette(
  maleAccent = MaleAccentLight,
  maleOnAccent = MaleOnAccentLight,
  maleContainer = MaleContainerLight,
  maleOnContainer = MaleOnContainerLight,
  maleTrack = MaleTrackLight,
  maleBorder = MaleBorderLight,
  femaleAccent = FemaleAccentLight,
  femaleOnAccent = FemaleOnAccentLight,
  femaleContainer = FemaleContainerLight,
  femaleOnContainer = FemaleOnContainerLight,
  femaleTrack = FemaleTrackLight,
  femaleBorder = FemaleBorderLight,
)

private val DarkDemographicPalette = DemographicPalette(
  maleAccent = MaleAccentDark,
  maleOnAccent = MaleOnAccentDark,
  maleContainer = MaleContainerDark,
  maleOnContainer = MaleOnContainerDark,
  maleTrack = MaleTrackDark,
  maleBorder = MaleBorderDark,
  femaleAccent = FemaleAccentDark,
  femaleOnAccent = FemaleOnAccentDark,
  femaleContainer = FemaleContainerDark,
  femaleOnContainer = FemaleOnContainerDark,
  femaleTrack = FemaleTrackDark,
  femaleBorder = FemaleBorderDark,
)

val LocalDemographicPalette = staticCompositionLocalOf { LightDemographicPalette }

private val LightColorScheme = lightColorScheme(
  primary = TealPrimaryLight,
  onPrimary = TealOnPrimaryLight,
  primaryContainer = TealPrimaryContainerLight,
  onPrimaryContainer = TealOnPrimaryContainerLight,
  secondary = MaleAccentLight,
  onSecondary = MaleOnAccentLight,
  secondaryContainer = MaleContainerLight,
  onSecondaryContainer = MaleOnContainerLight,
  tertiary = FemaleAccentLight,
  onTertiary = FemaleOnAccentLight,
  tertiaryContainer = FemaleContainerLight,
  onTertiaryContainer = FemaleOnContainerLight,
  background = CanvasLight,
  onBackground = InkLight,
  surface = SurfaceLight,
  onSurface = InkLight,
  surfaceVariant = SurfaceVariantLight,
  onSurfaceVariant = InkMutedLight,
  surfaceContainerLowest = SurfaceContainerLowestLight,
  surfaceContainerLow = SurfaceContainerLowLight,
  surfaceContainer = SurfaceContainerLight,
  surfaceContainerHigh = SurfaceContainerHighLight,
  surfaceContainerHighest = SurfaceContainerHighestLight,
  outline = OutlineLight,
  outlineVariant = OutlineVariantLight,
  error = ErrorLight,
  onError = OnErrorLight,
  errorContainer = ErrorContainerLight,
  onErrorContainer = OnErrorContainerLight,
)

private val DarkColorScheme = darkColorScheme(
  primary = TealPrimaryDark,
  onPrimary = TealOnPrimaryDark,
  primaryContainer = TealPrimaryContainerDark,
  onPrimaryContainer = TealOnPrimaryContainerDark,
  secondary = MaleAccentDark,
  onSecondary = MaleOnAccentDark,
  secondaryContainer = MaleContainerDark,
  onSecondaryContainer = MaleOnContainerDark,
  tertiary = FemaleAccentDark,
  onTertiary = FemaleOnAccentDark,
  tertiaryContainer = FemaleContainerDark,
  onTertiaryContainer = FemaleOnContainerDark,
  background = CanvasDark,
  onBackground = InkDark,
  surface = SurfaceDark,
  onSurface = InkDark,
  surfaceVariant = SurfaceVariantDark,
  onSurfaceVariant = InkMutedDark,
  surfaceContainerLowest = SurfaceContainerLowestDark,
  surfaceContainerLow = SurfaceContainerLowDark,
  surfaceContainer = SurfaceContainerDark,
  surfaceContainerHigh = SurfaceContainerHighDark,
  surfaceContainerHighest = SurfaceContainerHighestDark,
  outline = OutlineDark,
  outlineVariant = OutlineVariantDark,
  error = ErrorDark,
  onError = OnErrorDark,
  errorContainer = ErrorContainerDark,
  onErrorContainer = OnErrorContainerDark,
)

val DemoTallyShapes = Shapes(
  extraSmall = RoundedCornerShape(6.dp),
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(22.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun DemoTallyTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  val demographicPalette = if (darkTheme) DarkDemographicPalette else LightDemographicPalette

  CompositionLocalProvider(LocalDemographicPalette provides demographicPalette) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = Typography,
      shapes = DemoTallyShapes,
      content = content,
    )
  }
}

object DemoTallyThemeExtras {
  val palette: DemographicPalette
    @Composable get() = LocalDemographicPalette.current
}
