package com.example.boomex.feature.nowplayingqueue

import android.content.ContentUris
import android.provider.MediaStore
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.boomex.R
import com.example.boomex.core.domain.model.Song
import com.example.boomex.core.presentation.util.UiUtil
import sh.calvin.reorderable.ReorderableCollectionItemScope
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NowPlayingQueueScreen(
	viewModel: NowPlayingQueueViewModel = hiltViewModel(),
	onBackClicked: () -> Unit,
	onQueueCleared: () -> Unit
) {
	val queue by viewModel.nowPlayingSongs.collectAsState(emptyList())
	val currentSong by viewModel.currentSong.collectAsState()
	val totalDuration by viewModel.totalDuration

	val lazyListState = rememberLazyListState()
	val reorderableListState = rememberReorderableLazyListState(lazyListState) { from,to ->
		viewModel.onEvent(NowPlayingQueueEvent.Reorder(to.index,from.index))
	}

	val currentSongIndex by remember(currentSong) { mutableIntStateOf(queue.indexOf(currentSong)) }

	LaunchedEffect(currentSongIndex) {
		if (currentSongIndex >= 0) {
			lazyListState.scrollToItem(currentSongIndex)
		}
	}

	LaunchedEffect(queue) {
		if(queue.isEmpty()){
			onQueueCleared()
		}
	}

	Column (
		modifier = Modifier
			.background(MaterialTheme.colorScheme.surfaceContainerLowest)
			.fillMaxSize()
	){
		TopAppBar(
			title = {
				Column {
					Text(stringResource(R.string.now_playing_queue))
					Text(
						text = UiUtil.formatDuration(totalDuration),
						style = MaterialTheme.typography.bodySmall
					)
				}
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
			},
			actions = {
				IconButton(
					onClick = {
						viewModel.onEvent(NowPlayingQueueEvent.ClearQueue)
					}
				) {
					Icon(
						painter = painterResource(R.drawable.ic_cleaning_services),
						contentDescription = null
					)
				}
			},
			colors = TopAppBarDefaults.topAppBarColors(
				containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
			)
		)
		LazyColumn (
			state = lazyListState,
			contentPadding = PaddingValues(8.dp),
			verticalArrangement = Arrangement.spacedBy(2.dp)
		){
			itemsIndexed(queue, key = { _, s -> s.id }){ index, song ->
				ReorderableItem(reorderableListState, key = song.id) { isDraggable ->
					val elevation by animateDpAsState(if (isDraggable)4.dp else 0.dp)
					val hasPlayed = currentSongIndex > index
					QueueSongItem(
						song = song,
						isPlaying = song == currentSong,
						scope = this@ReorderableItem,
						modifier = Modifier
							.alpha(
								alpha = if (hasPlayed) 0.5f else 1f
							).shadow(elevation),
						onClick = {
							viewModel.onEvent(NowPlayingQueueEvent.Play(it))
						},
						onClearClicked = {
							viewModel.onEvent(NowPlayingQueueEvent.RemoveFromQueue(it))
						}
					)
				}
			}
		}
	}
}

@Composable
fun QueueSongItem(
	song: Song,
	isPlaying: Boolean,
	scope: ReorderableCollectionItemScope,
	modifier: Modifier = Modifier,
	onClick: (Song) -> Unit,
	onClearClicked: (Song) -> Unit
){
	Row (
		modifier = modifier
			.combinedClickable(
				onClick = {
					onClick(song)
				},
				onLongClick = {}
			)
			.padding(horizontal = 16.dp, vertical = 8.dp)
			.fillMaxWidth(),
		verticalAlignment = Alignment.CenterVertically,
	){
		IconButton(
			onClick = {},
			modifier = with( scope){
				Modifier.draggableHandle()
			}
		) {
			Icon(
				painter = painterResource(R.drawable.ic_drag_handle),
				contentDescription = null
			)
		}
		Spacer(Modifier.width(16.dp))
		AsyncImage(
			model = song.albumId.let {
				ContentUris.withAppendedId(
					MediaStore.Audio.Albums.EXTERNAL_CONTENT_URI,
					it
				)
			},
			contentDescription = null,
			modifier = Modifier
				.shadow(1.dp, RoundedCornerShape(16.dp))
				.size(50.dp)
				.clip(RoundedCornerShape(16.dp)),
			error = painterResource(R.drawable.default_music_art),
			contentScale = ContentScale.Crop
		)
		Spacer(Modifier.width(16.dp))
		Column (
			modifier = Modifier
				.weight(1f)
		){
			Text(
				text = song.title,
				color = if (isPlaying){
					MaterialTheme.colorScheme.primary
				}else{
					MaterialTheme.colorScheme.onSurface
				},
				style = MaterialTheme.typography.bodyLarge,
				maxLines = 1,
				overflow = TextOverflow.Ellipsis
			)
			Text(
				text = song.artist,
				style = MaterialTheme.typography.bodyMedium,
				color = if (isPlaying){
					MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
				}else{
					MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
				},
				maxLines = 1,
				overflow = TextOverflow.Ellipsis
			)
		}
		Spacer(Modifier.width(16.dp))
		Column {
			IconButton(
				onClick = {
					onClearClicked(song)
				}
			) {
				Icon(
					painter = painterResource(R.drawable.ic_clear),
					contentDescription = null,
				)
			}
		}
	}
}