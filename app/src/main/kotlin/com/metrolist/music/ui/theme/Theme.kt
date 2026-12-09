/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.music.ui.theme

import android.graphics.Bitmap
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.SaverScope
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.palette.graphics.Palette
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamiccolor.ColorSpec
import com.materialkolor.rememberDynamicColorScheme
import com.materialkolor.score.Score

val DefaultThemeColor = Color(0xFFED5564)
val SpotifyThemeColor = Color(0xFF1ED760)
val EchoAccentColor = Color(0xFF00AAB5)

private val SpotifyDarkColorScheme =
    darkColorScheme(
        primary = SpotifyThemeColor,
        onPrimary = Color(0xFF000000),
        primaryContainer = Color(0xFF164D2B),
        onPrimaryContainer = Color(0xFFB7F7C9),
        secondary = SpotifyThemeColor,
        onSecondary = Color(0xFF000000),
        secondaryContainer = Color(0xFF1D3828),
        onSecondaryContainer = Color(0xFFD0F5DB),
        background = Color(0xFF121212),
        onBackground = Color(0xFFFFFFFF),
        surface = Color(0xFF121212),
        onSurface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFF282828),
        onSurfaceVariant = Color(0xFFB3B3B3),
        surfaceContainerLowest = Color(0xFF101010),
        surfaceContainerLow = Color(0xFF181818),
        surfaceContainer = Color(0xFF1F1F1F),
        surfaceContainerHigh = Color(0xFF282828),
        surfaceContainerHighest = Color(0xFF333333),
        outline = Color(0xFF6A6A6A),
    )

private val SpotifyLightColorScheme =
    lightColorScheme(
        primary = Color(0xFF148A3D),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFD0F5DB),
        onPrimaryContainer = Color(0xFF00210B),
        secondary = Color(0xFF386A46),
        onSecondary = Color(0xFFFFFFFF),
        background = Color(0xFFF7F7F7),
        onBackground = Color(0xFF191C19),
        surface = Color(0xFFF7F7F7),
        onSurface = Color(0xFF191C19),
        surfaceVariant = Color(0xFFE7E7E7),
        onSurfaceVariant = Color(0xFF444746),
        surfaceContainer = Color(0xFFF0F0F0),
        surfaceContainerHigh = Color(0xFFE9E9E9),
        surfaceContainerHighest = Color(0xFFE2E2E2),
    )

@Composable
fun MetrolistTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    pureBlack: Boolean = false,
    themeColor: Color = SpotifyThemeColor,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    // The dynamic palette uses Android wallpaper colors on Android 12 and later.
    val useSystemDynamicColor = themeColor == DefaultThemeColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    val baseColorScheme =
        when {
            themeColor == SpotifyThemeColor ->
                if (darkTheme) SpotifyDarkColorScheme else SpotifyLightColorScheme
            useSystemDynamicColor ->
                if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            else ->
                rememberDynamicColorScheme(
                    seedColor = themeColor,
                    isDark = darkTheme,
                    specVersion = ColorSpec.SpecVersion.SPEC_2025,
                    style = PaletteStyle.TonalSpot,
                )
    }

    // Apply pureBlack modification if needed, similar to original logic
    val colorScheme = remember(baseColorScheme, pureBlack, darkTheme) {
        if (darkTheme && pureBlack) {
            baseColorScheme.pureBlack(true)
        } else {
            baseColorScheme
        }
    }

    // Use standard MaterialTheme instead of MaterialExpressiveTheme
    MaterialTheme(
        colorScheme = colorScheme,
        content = content,
    )
}

fun Bitmap.extractThemeColor(): Color = Color(
    Palette.from(this)
        .maximumColorCount(8)
        .generate()
        .rankedColors(1, SpotifyThemeColor.toArgb())
        .first()
)

internal fun Palette.rankedColors(
    desiredColorCount: Int,
    fallbackColor: Int,
): List<Int> = Score.score(
    swatches.associate { it.rgb to it.population },
    desiredColorCount,
    fallbackColor,
    true,
)

fun ColorScheme.pureBlack(apply: Boolean) =
    if (apply) copy(
        surface = Color.Black,
        background = Color.Black
    ) else this

val ColorSaver = object : Saver<Color, Int> {
    override fun restore(value: Int): Color = Color(value)
    override fun SaverScope.save(value: Color): Int = value.toArgb()
}
