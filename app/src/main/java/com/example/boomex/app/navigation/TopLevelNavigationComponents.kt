package com.example.boomex.app.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute


@Composable
fun BoomexBottomBar(
	currentDestination: NavDestination?,
	modifier: Modifier = Modifier,
	navigateToTopLevelDestination: (TopLevelDestination) -> Unit
){
	NavigationBar (
		modifier = modifier
			.fillMaxWidth(),
		containerColor = Color.Transparent,
		tonalElevation = 0.dp
	){
		TopLevelDestination.entries.forEach { destination ->
			val selected = currentDestination?.hasRoute(destination.route::class) ?: false
			NavigationBarItem(
				selected = selected,
				onClick = {
					navigateToTopLevelDestination(destination)
				},
				icon = {
					Icon(
						painter = painterResource(
							id = if (selected){
								destination.selectedIconId
							}else{
								destination.unselectedIconId
							}
						),
						contentDescription = stringResource(destination.iconTextId),
						tint = if (selected){
							MaterialTheme.colorScheme.primary
						}else{
							MaterialTheme.colorScheme.onSurface
						}
					)
				},
				label = {
					Text(
						text = stringResource(destination.titleTextId),
						color = if (selected){
							MaterialTheme.colorScheme.primary
						}else{
							MaterialTheme.colorScheme.onSurface
						},
						fontWeight = if (selected){
							FontWeight.Bold
						}else{
							FontWeight.Normal
						}
					)
				}
			)
		}
	}
}

@Composable
fun BoomexNavigationRail(
	currentDestination: NavDestination?,
	modifier: Modifier = Modifier,
	navigateToTopLevelDestination: (TopLevelDestination) -> Unit
){
	NavigationRail(
		modifier = modifier
			.fillMaxHeight(),
		containerColor = MaterialTheme.colorScheme.surfaceContainerLow
	) {
		Column(
			modifier = Modifier
				.verticalScroll(rememberScrollState())
				.fillMaxHeight(),
			horizontalAlignment = Alignment.CenterHorizontally,
			verticalArrangement = Arrangement.spacedBy(8.dp)
		) {
			TopLevelDestination.entries.forEach { destination ->
				val selected = currentDestination?.hasRoute(destination.route::class) ?: false
				NavigationRailItem(
					selected = selected,
					onClick = { navigateToTopLevelDestination(destination) },
					icon = {
						Icon(
							painter = if (selected) {
								painterResource(destination.selectedIconId)
							} else {
								painterResource(destination.unselectedIconId)
							},
							contentDescription = stringResource(
								id = destination.iconTextId
							),
							tint = if (selected) {
								MaterialTheme.colorScheme.primary
							} else {
								MaterialTheme.colorScheme.onSurface
							}
						)
					},
					label = {
						Text(
							text = stringResource(id = destination.titleTextId),
							color = if (selected) {
								MaterialTheme.colorScheme.primary
							} else {
								MaterialTheme.colorScheme.onSurface
							},
							fontWeight = if (selected) {
								FontWeight.Bold
							} else {
								FontWeight.Normal
							}
						)
					}
				)
			}
		}
	}
}

