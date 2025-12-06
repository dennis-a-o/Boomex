package com.example.boomex.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.boomex.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
	onBackClicked: () -> Unit,
	onAppearanceClicked: () -> Unit,
	onAboutClicked: () -> Unit
) {

	Column (
		modifier = Modifier
			.fillMaxSize()
			.windowInsetsPadding(WindowInsets.navigationBars)
	) {
		TopAppBar(
			title = {
				Text(stringResource(R.string.settings))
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
				.verticalScroll(rememberScrollState())
		){
			Spacer(Modifier.height(16.dp))
			SettingsItem(
				name = stringResource(R.string.appearance),
				description = stringResource(R.string.theme_color),
				resourceIconId = R.drawable.ic_color_lens,
				onClick = onAppearanceClicked
			)
			Spacer(Modifier.height(8.dp))
			SettingsItem(
				name = stringResource(R.string.about),
				description = stringResource(R.string.info),
				resourceIconId = R.drawable.ic_info,
				onClick = onAboutClicked
			)
		}
	}
}

@Composable
fun SettingsItem(
	name: String,
	description: String,
	resourceIconId: Int,
	modifier: Modifier = Modifier,
	onClick: () -> Unit
){
	Row (
		modifier = modifier
			.shadow(
				elevation = 1.dp,
				shape = RoundedCornerShape(16.dp)
			)
			.background(
				color = MaterialTheme.colorScheme.surfaceContainerLowest,
				shape = RoundedCornerShape(16.dp)
			)
			.clickable{
				onClick()
			}
			.padding(16.dp)
			.fillMaxWidth(),
		horizontalArrangement = Arrangement.SpaceBetween,
		verticalAlignment = Alignment.CenterVertically
	){
		Row(
			verticalAlignment = Alignment.CenterVertically
		) {
			Icon(
				painter = painterResource(resourceIconId),
				contentDescription = null,
				modifier = Modifier
					.size(24.dp),
				tint = MaterialTheme.colorScheme.outline
			)
			Spacer(Modifier.width(16.dp))
			Column {
				Text(
					text = name,
					style = MaterialTheme.typography.titleMedium
				)
				Text(
					text = description,
					style = MaterialTheme.typography.bodyMedium,
					color = MaterialTheme.colorScheme.outline
				)
			}
		}
		Icon(
			painter = painterResource(R.drawable.ic_keyboard_arrow_right),
			contentDescription = null,
			tint = MaterialTheme.colorScheme.outline
		)
	}
}