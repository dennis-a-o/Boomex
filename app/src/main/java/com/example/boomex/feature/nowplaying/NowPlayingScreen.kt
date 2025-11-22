
package com.example.boomex.feature.nowplaying

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.palette.graphics.Palette
import com.example.boomex.core.presentation.WindowSizeClass
import com.example.boomex.core.presentation.components.AddToPlaylistBottomSheet
import com.example.boomex.core.presentation.components.NewPlayListDialog
import com.example.boomex.feature.nowplaying.components.NowPlayingCompact
import com.example.boomex.feature.nowplaying.components.NowPlayingExpanded
import com.example.boomex.feature.nowplaying.components.NowPlayingTopAppBar
import com.example.boomex.feature.nowplaying.components.PlaybackEffectsDialog
import com.example.boomex.feature.nowplaying.components.SleepTimerDialog


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NowPlayingScreen(
	windowSizeClass: WindowSizeClass,
	viewModel: NowPlayingViewModel = hiltViewModel(),
	onBackClicked: () -> Unit,
	onNowPlayingQueueClicked: () -> Unit,
	onEditTagClicked: (Long) -> Unit,
	onEqualizerClicked: () -> Unit,
) {
	val isPlaying by viewModel.isPlaying.collectAsState()
	val currentSong by viewModel.currentSong.collectAsState(null)
	val currentPosition by viewModel.currentPosition.collectAsState()
	val isShuffle by viewModel.isShuffle.collectAsState()
	val repeatMode by viewModel.repeatMode.collectAsState()
	val currentSongBitmap by viewModel.currentSongBitmap.collectAsState()
	val playlists by viewModel.playlists.collectAsState()
	val isFavorite by viewModel.isFavorite
	val sleepTimerState by viewModel.sleepTimerState.collectAsState()
	val playbackEffects by viewModel.playbackEffects.collectAsState()

	val primaryColor = MaterialTheme.colorScheme.primary
	val inverseColor = MaterialTheme.colorScheme.inversePrimary

	var majorColor by remember { mutableStateOf(primaryColor) }
	var minorColor by remember { mutableStateOf(inverseColor) }

	LaunchedEffect(currentSongBitmap) {
		currentSongBitmap?.let { bitmap ->
			val palette = Palette.from(bitmap).generate()

			majorColor = palette.dominantSwatch?.rgb?.let { Color(it) }?: primaryColor
			minorColor = if (majorColor.luminance() > 0.2f) {
				palette.darkVibrantSwatch?.rgb?.let { Color(it) } ?: palette.darkMutedSwatch?.rgb?.let { Color(it) } ?: inverseColor
			}else{
				palette.lightMutedSwatch?.rgb?.let { Color(it) } ?: palette.mutedSwatch?.rgb?.let { Color(it) } ?: inverseColor
			}
		}
	}

	var openAddToPlaylistBottomSheet by remember { mutableStateOf(false) }
	var openNewPlaylistDialog by remember { mutableStateOf(false) }
	var openSleepTimerDialog by remember { mutableStateOf(false) }
	var openPlaybackEffectsDialog by remember { mutableStateOf(false) }

	if (openAddToPlaylistBottomSheet){
		AddToPlaylistBottomSheet(
			playLists = playlists,
			onSelect = { playlist ->
				currentSong?.let {
					viewModel.onEvent(NowPlayingEvent.AddToPlaylist(it,playlist))
				}
			},
			onNewPlayList = {
				openNewPlaylistDialog = true
			},
			onDismiss = {
				openAddToPlaylistBottomSheet = false
			}
		)
	}

	if (openNewPlaylistDialog) {
		NewPlayListDialog(
			onCreate = { newPlaylistName ->
				viewModel.onEvent(NowPlayingEvent.AddNewPlaylist(newPlaylistName))
			},
			onDismiss = {
				openNewPlaylistDialog = false
			}
		)
	}

	if (openSleepTimerDialog){
		SleepTimerDialog(
			state = sleepTimerState,
			onDurationChange = {
				viewModel.onEvent(NowPlayingEvent.SleepTimerDurationChange(it))
			},
			onStart = {
				viewModel.onEvent(NowPlayingEvent.StartSleepTimer)
			},
			onStop = {
				viewModel.onEvent(NowPlayingEvent.StopSleepTimer)
			},
			onDismiss = {
				openSleepTimerDialog = false
			}
		)
	}

	if (openPlaybackEffectsDialog){
		PlaybackEffectsDialog(
			playbackEffects = playbackEffects,
			onEvent = {
				viewModel.onEvent(it)
			},
			onDismiss = {
				openPlaybackEffectsDialog = false
			}
		)
	}

	Column (
		modifier = Modifier
			.fillMaxSize()
	){
		NowPlayingTopAppBar(
			song = currentSong,
			majorColor = majorColor,
			minorColor = minorColor,
			onBackClicked = onBackClicked,
			onAddToPlaylistClicked = {
				openAddToPlaylistBottomSheet = true
			},
			onPlaybackSpeedClicked = {
				openPlaybackEffectsDialog = true
			},
			onEditTagClicked = {
				currentSong?.let {
					onEditTagClicked(it.id)
				}
			}
		)
		when(windowSizeClass) {
			WindowSizeClass.Compact -> {
				NowPlayingCompact(
					isPlaying = isPlaying,
					isShuffle = isShuffle,
					repeatMode = repeatMode,
					currentPosition = currentPosition,
					isFavorite = isFavorite,
					song = currentSong,
					containerColor = majorColor,
					contentColor = minorColor,
					onEvent = { event ->
						viewModel.onEvent(event)
					},
					onEqualizerClicked = onEqualizerClicked,
					onTimerClicked = {
						openSleepTimerDialog = true
					},
					onPlaylistQueueClicked = onNowPlayingQueueClicked
				)
			}
			else -> {
				NowPlayingExpanded(
					isPlaying = isPlaying,
					isShuffle = isShuffle,
					repeatMode = repeatMode,
					currentPosition = currentPosition,
					isFavorite = isFavorite,
					song = currentSong,
					containerColor = majorColor,
					contentColor = minorColor,
					onEvent = { event ->
						viewModel.onEvent(event)
					},
					onEqualizerClicked = onEqualizerClicked,
					onTimerClicked = {
						openSleepTimerDialog = true
					},
					onPlaylistQueueClicked = onNowPlayingQueueClicked
				)
			}
		}
	}
}