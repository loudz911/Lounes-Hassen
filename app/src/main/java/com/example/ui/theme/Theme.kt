package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.example.model.AttendanceCode

@Immutable
data class PointageExtendedColors(
  val muted: Color,
  val line: Color,
  val warn: Color,
  val codeT: Color,
  val codeTOn: Color,
  val codeDM: Color,
  val codeDMOn: Color,
  val codeJD: Color,
  val codeJDOn: Color,
  val codeNT: Color,
  val codeNTOn: Color,
) {
  fun containerFor(code: AttendanceCode): Color =
    when (code) {
      AttendanceCode.T -> codeT
      AttendanceCode.DM -> codeDM
      AttendanceCode.JD -> codeJD
      AttendanceCode.NT -> codeNT
    }

  fun onContainerFor(code: AttendanceCode): Color =
    when (code) {
      AttendanceCode.T -> codeTOn
      AttendanceCode.DM -> codeDMOn
      AttendanceCode.JD -> codeJDOn
      AttendanceCode.NT -> codeNTOn
    }
}

private val LightPointageColors =
  PointageExtendedColors(
    muted = LightMuted,
    line = LightLine,
    warn = LightWarn,
    codeT = LightCodeT,
    codeTOn = LightCodeTOn,
    codeDM = LightCodeDM,
    codeDMOn = LightCodeDMOn,
    codeJD = LightCodeJD,
    codeJDOn = LightCodeJDOn,
    codeNT = LightCodeNT,
    codeNTOn = LightCodeNTOn,
  )

private val DarkPointageColors =
  PointageExtendedColors(
    muted = DarkMuted,
    line = DarkLine,
    warn = DarkWarn,
    codeT = DarkCodeT,
    codeTOn = DarkCodeTOn,
    codeDM = DarkCodeDM,
    codeDMOn = DarkCodeDMOn,
    codeJD = DarkCodeJD,
    codeJDOn = DarkCodeJDOn,
    codeNT = DarkCodeNT,
    codeNTOn = DarkCodeNTOn,
  )

val LocalPointageColors = staticCompositionLocalOf { LightPointageColors }

private val LightColorScheme =
  lightColorScheme(
    primary = LightAccent,
    onPrimary = LightAccentOn,
    background = LightBg,
    onBackground = LightInk,
    surface = LightSurface,
    onSurface = LightInk,
    surfaceVariant = LightBg,
    onSurfaceVariant = LightMuted,
    outline = LightLine,
    error = LightWarn,
    onError = Color.White,
  )

private val DarkColorScheme =
  darkColorScheme(
    primary = DarkAccent,
    onPrimary = DarkAccentOn,
    background = DarkBg,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkBg,
    onSurfaceVariant = DarkMuted,
    outline = DarkLine,
    error = DarkWarn,
    onError = Color(0xFF3A0806),
  )

object PointageTheme {
  val extendedColors: PointageExtendedColors
    @Composable get() = LocalPointageColors.current
}

@Composable
fun PointageTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  val extendedColors = if (darkTheme) DarkPointageColors else LightPointageColors

  CompositionLocalProvider(LocalPointageColors provides extendedColors) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = PointageTypography,
      content = content,
    )
  }
}
