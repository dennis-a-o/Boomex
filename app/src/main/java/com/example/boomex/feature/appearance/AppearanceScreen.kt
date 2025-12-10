package com.example.boomex.feature.appearance

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.boomex.R
import com.example.boomex.core.domain.model.ThemeAccentColor
import com.example.boomex.core.domain.model.ThemeMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppearanceScreen(
	viewModel: AppearanceViewModel = hiltViewModel(),
	onBackClicked: () -> Unit
) {
	val state by viewModel.state.collectAsState()

	Column (
		modifier = Modifier
			.fillMaxSize()
			.windowInsetsPadding(WindowInsets.navigationBars)
	) {
		TopAppBar(
			title = {
				Text(stringResource(R.string.appearance))
			},
			navigationIcon = {
				IconButton(
					onClick = onBackClicked
				) {
					Icon(
						painter = painterResource(R.drawable.ic_arrow_back),
						contentDescription = null
					)
				}
			}
		)
		Column (
			modifier = Modifier
				.fillMaxSize()
				.padding(horizontal = 16.dp)
				.verticalScroll(rememberScrollState()),
		){
			Spacer(Modifier.height(16.dp))
			Text(
				text = stringResource(R.string.theme_mode),
				style = MaterialTheme.typography.titleMedium
			)
			Spacer(Modifier.height(16.dp))
			Row (
				modifier = Modifier
					.fillMaxWidth(),
				horizontalArrangement = Arrangement.SpaceBetween
			){
				ThemeMode.entries.forEach { themeMode ->
					ThemeModeItem(
						themeMode = themeMode,
						iconResourceId = when(themeMode) {
							ThemeMode.SYSTEM_DEFAULT -> R.drawable.ic_mode_standby
							ThemeMode.DARK -> R.drawable.ic_dark_mode
							ThemeMode.LIGHT -> R.drawable.ic_light_mode
						},
						selected = themeMode == state.themeMode,
						onClick = {
							viewModel.updateThemeMode(themeMode)
						}
					)
				}
			}
			Spacer(Modifier.height(32.dp))
			Text(
				text = stringResource(R.string.accent_color),
				style = MaterialTheme.typography.titleMedium
			)
			Spacer(Modifier.height(16.dp))
			Row (
				modifier = Modifier
					.fillMaxWidth()
					.horizontalScroll(rememberScrollState()),
				horizontalArrangement = Arrangement.SpaceBetween
			){
				ThemeAccentColor.entries.forEach { themeAccentColor ->
					IconButton(
						onClick = {
							viewModel.updateThemeAccentColor(themeAccentColor)
						},
						colors = IconButtonDefaults.iconButtonColors(
							containerColor = Color(themeAccentColor.value)
						)
					) {
						if (themeAccentColor == state.themeAccentColor) {
							Icon(
								painter = painterResource(R.drawable.ic_check),
								contentDescription = null,
								tint = MaterialTheme.colorScheme.surfaceContainerLowest
							)
						}
					}
				}
			}
		}
	}
}


@Composable
fun ThemeModeItem(
	themeMode: ThemeMode,
	iconResourceId: Int,
	selected: Boolean,
	modifier: Modifier = Modifier,
	onClick: (ThemeMode) -> Unit
){
	Column (
		modifier = modifier,
		horizontalAlignment = Alignment.CenterHorizontally
	){
		Box(
			modifier = Modifier
				.clip(RoundedCornerShape(16.dp))
				.border(
					width = 1.dp,
					color = MaterialTheme.colorScheme.surfaceContainerHigh,
					shape = RoundedCornerShape(16.dp)
				)
				.background(
					color = if (selected){
						MaterialTheme.colorScheme.surfaceContainer
					}else{
						Color.Transparent
					},
					shape = RoundedCornerShape(16.dp)
				)
				.defaultMinSize(minWidth = 80.dp, minHeight = 80.dp)
				.clickable{
					onClick(themeMode)
				},
			contentAlignment = Alignment.Center
		){
			Icon(
				painter = painterResource(iconResourceId),
				contentDescription = null,
				tint = if (selected){
					MaterialTheme.colorScheme.primary
				}else{
					MaterialTheme.colorScheme.outline
				}
			)
		}
		Spacer(Modifier.height(8.dp))
		Text(
			text = themeMode.value,
			style = MaterialTheme.typography.bodyMedium,
			color = if (selected){
				MaterialTheme.colorScheme.primary
			}else{
				MaterialTheme.colorScheme.outline
			},
		)
	}
}