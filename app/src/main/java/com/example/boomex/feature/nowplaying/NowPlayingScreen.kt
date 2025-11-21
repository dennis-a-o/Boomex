
package com.example.boomex.feature.nowplaying

import android.app.Activity
import android.content.ContentUris
import android.provider.MediaStore
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.palette.graphics.Palette
import coil.compose.AsyncImage
import com.example.boomex.R
import com.example.boomex.core.domain.model.RepeatMode
import com.example.boomex.core.presentation.WindowSizeClass
import com.example.boomex.core.presentation.components.AddToPlaylistBottomSheet
import com.example.boomex.core.presentation.components.NewPlayListDialog
import com.example.boomex.core.presentation.util.UiUtil
import com.example.boomex.feature.nowplaying.components.NowPlayingTopAppBar
import com.example.boomex.feature.nowplaying.components.PlaybackEffectsDialog
import com.example.boomex.feature.nowplaying.components.SleepTimerDialog
import com.example.boomex.feature.songs.SongsEvent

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

	val view = LocalView.current

	LaunchedEffect(currentSongBitmap) {
		currentSongBitmap?.let { bitmap ->
			val palette = Palette.from(bitmap).generate()


			majorColor = palette.dominantSwatch?.rgb?.let { Color(it) }?: primaryColor
			val luminance = majorColor.luminance() > 0.5f
			minorColor = if (majorColor.luminance() > 0.2f) {
				palette.darkVibrantSwatch?.rgb?.let { Color(it) } ?: palette.darkMutedSwatch?.rgb?.let { Color(it) } ?: inverseColor
			}else{
				palette.lightMutedSwatch?.rgb?.let { Color(it) } ?: palette.mutedSwatch?.rgb?.let { Color(it) } ?: inverseColor
			}

			val window = (view.context as Activity).window
			WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = luminance
			WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = luminance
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
			.background(majorColor)
			.windowInsetsPadding(WindowInsets.navigationBars)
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
		Column (
			modifier = Modifier
				.fillMaxHeight()
				.padding(horizontal = 16.dp),
			horizontalAlignment = Alignment.CenterHorizontally
		){
			AsyncImage(
				model = currentSong?.albumId.let {
					ContentUris.withAppendedId(
						MediaStore.Audio.Albums.EXTERNAL_CONTENT_URI,
						it ?: -1
					)
				},
				contentDescription = null,
				modifier = Modifier
					.shadow(
						elevation = 4.dp,
						shape = RoundedCornerShape(
							topStart = 64.dp,
							bottomEnd = 64.dp
						)
					)
					.size(250.dp)
					.clip(RoundedCornerShape(topStart = 64.dp, bottomEnd = 64.dp)),
				error = painterResource(R.drawable.default_music_art),
				contentScale = ContentScale.Crop
			)
			Spacer(Modifier.height(32.dp))
			Text(
				text = "${currentSong?.title}",
				style = MaterialTheme.typography.titleLarge,
				color = minorColor,
				fontWeight = FontWeight.Bold,
				textAlign = TextAlign.Center,
				maxLines = 2,
				overflow = TextOverflow.Ellipsis
			)
			Spacer(Modifier.height(16.dp))
			Text(
				text = "${currentSong?.artist}",
				style = MaterialTheme.typography.bodyLarge,
				color = minorColor,
				textAlign = TextAlign.Center,
				maxLines = 1,
				overflow = TextOverflow.Ellipsis
			)
			Spacer(Modifier.height(32.dp))
			Slider(
				value = (currentPosition.toFloat() / (currentSong?.duration ?: 1)),
				onValueChange = {
					val seek = (it * (currentSong?.duration ?: 1)).toLong()
					viewModel.onEvent(NowPlayingEvent.Seek(seek))
				},
				modifier = Modifier
					.fillMaxWidth(),
				thumb = {
					Box(
						modifier = Modifier
							.size(16.dp)
							.clip(CircleShape)
							.background(minorColor)
					) { }
				},
				track = {
					SliderDefaults.Track(
						enabled = true,
						sliderState = it,
						modifier = Modifier
							.height(4.dp),
						colors = SliderDefaults.colors(
							activeTrackColor = minorColor,
							inactiveTrackColor = minorColor.copy(alpha = 0.5f)
						),
						thumbTrackGapSize = 0.dp,
					)
				}
			)
			Row (
				modifier = Modifier
					.padding(horizontal = 8.dp)
					.fillMaxWidth(),
				horizontalArrangement = Arrangement.SpaceBetween
			){
				Text(
					text = UiUtil.formatDuration(currentPosition),
					style = MaterialTheme.typography.bodyMedium,
					color = minorColor,
					maxLines = 1,
					overflow = TextOverflow.Ellipsis
				)
				Text(
					text = UiUtil.formatDuration(currentSong?.duration ?: 0 ),
					style = MaterialTheme.typography.bodyMedium,
					color = minorColor,
					maxLines = 1,
					overflow = TextOverflow.Ellipsis
				)
			}
			Spacer(Modifier.height(32.dp))
			Row (
				modifier = Modifier
					.fillMaxWidth(),
				horizontalArrangement = Arrangement.Center,
				verticalAlignment = Alignment.CenterVertically
			){
				IconButton(
					onClick = {
						viewModel.onEvent(NowPlayingEvent.Shuffle)
					}
				) {
					Icon(
						painter = painterResource(R.drawable.ic_shuffle),
						contentDescription = null,
						tint = if(isShuffle){
							minorColor
						}else{
							minorColor.copy(0.3f)
						}
					)
				}
				Spacer(Modifier.width(32.dp))
				IconButton(
					onClick = {
						viewModel.onEvent(NowPlayingEvent.Previous)
					}
				) {
					Icon(
						painter = painterResource(R.drawable.ic_skip_previous),
						contentDescription = null,
						tint = minorColor
					)
				}
				Spacer(Modifier.width(8.dp))
				IconButton(
					onClick = {
						viewModel.onEvent(NowPlayingEvent.PlayPause)
					},
					modifier = Modifier
						.size(60.dp)
				) {
					Icon(
						painter = painterResource(
							id = if (isPlaying){
								R.drawable.ic_pause
							}else{
								R.drawable.ic_play
							}
						),
						contentDescription = null,
						tint = minorColor,
						modifier = Modifier
							.size(60.dp)
					)
				}
				Spacer(Modifier.width(8.dp))
				IconButton(
					onClick = {
						viewModel.onEvent(NowPlayingEvent.Next)
					}
				) {
					Icon(
						painter = painterResource(R.drawable.ic_skip_next),
						contentDescription = null,
						tint = minorColor
					)
				}
				Spacer(Modifier.width(32.dp))
				IconButton(
					onClick = {
						viewModel.onEvent(NowPlayingEvent.RepeatModeChange)
					}
				) {
					Icon(
						painter = painterResource(
							id = when(repeatMode) {
								RepeatMode.ONE -> R.drawable.ic_repeat_one
								else -> R.drawable.ic_repeat
							}
						),
						contentDescription = null,
						tint = when (repeatMode) {
							RepeatMode.OFF -> minorColor.copy(0.3f)
							else -> minorColor
						}
					)
				}
			}
			Spacer(Modifier.weight(1f))
			Row (
				modifier = Modifier
					.fillMaxWidth()
					.padding(vertical = 16.dp),
				horizontalArrangement = Arrangement.SpaceBetween
			){
				IconButton(
					onClick = {
						currentSong?.let {
							viewModel.onEvent(NowPlayingEvent.FavoriteChange(it))
						}
					}
				) {
					Icon(
						painter = painterResource(
							id = if (isFavorite){
								R.drawable.ic_favorite
							}else{
								R.drawable.ic_favorite_border
							}
						),
						contentDescription = stringResource(R.string.add_to_favorites),
						tint = minorColor
					)
				}
				Row {
					IconButton(
						onClick = onNowPlayingQueueClicked
					) {
						Icon(
							painter = painterResource(R.drawable.ic_queue_music),
							contentDescription = stringResource(R.string.now_playing_queue),
							tint = minorColor
						)
					}
					IconButton(
						onClick = {
							openSleepTimerDialog = true
						}
					) {
						Icon(
							painter = painterResource(R.drawable.ic_timer),
							contentDescription = stringResource(R.string.sleep_timer),
							tint = minorColor
						)
					}
					IconButton(
						onClick = onEqualizerClicked
					) {
						Icon(
							painter = painterResource(R.drawable.ic_tune),
							contentDescription = stringResource(R.string.equalizer),
							tint = minorColor
						)
					}
				}
			}
		}
	}
}