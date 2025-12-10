package com.example.boomex.core.presentation.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.example.boomex.core.domain.model.ThemeAccentColor

data class AppColorPalette(
	val light: ColorScheme,
	val dark: ColorScheme
)

val Default = AppColorPalette(
	dark = darkColorScheme(
		primary = Purple80,
		secondary = PurpleGrey80,
		tertiary = Pink80
	),
	light = lightColorScheme(
		primary = Purple40,
		secondary = PurpleGrey40,
		tertiary = Pink40
	)
)

@Composable
fun BoomexTheme(
	darkTheme: Boolean = isSystemInDarkTheme(),
	// Dynamic color is available on Android 12+
	themeAccentColor: ThemeAccentColor = ThemeAccentColor.DEFAULT,
	dynamicColor: Boolean = true,
	content: @Composable () -> Unit
) {
	val colorScheme = when {
		dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
			val context = LocalContext.current
			if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
		}

		else ->{
			val palette = when(themeAccentColor) {
				ThemeAccentColor.DEFAULT -> Default
				ThemeAccentColor.PURPLE -> Purple
				ThemeAccentColor.BLUE -> Blue
				ThemeAccentColor.GREEN -> Green
				ThemeAccentColor.PINK -> Pink
				ThemeAccentColor.ORANGE -> Orange
			}
			if(darkTheme)
				palette.dark
			else
				palette.light
		}
	}

	MaterialTheme(
		colorScheme = colorScheme,
		typography = Typography,
		content = content
	)
}