package com.example.boomex.feature.nowplaying.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.boomex.R
import com.example.boomex.core.domain.model.Song
import com.example.boomex.feature.nowplaying.NowPlayingEvent

@Composable
fun NowPlayingFooter(
	isFavorite: Boolean,
	song: Song?,
	contentColor: Color,
	modifier: Modifier = Modifier,
	onEvent: (NowPlayingEvent) -> Unit,
	onPlaylistQueueClicked: () -> Unit,
	onTimerClicked: () -> Unit,
	onEqualizerClicked: () -> Unit,
) {
	Row (
		modifier = modifier
			.fillMaxWidth()
			.padding(vertical = 16.dp),
		horizontalArrangement = Arrangement.SpaceBetween
	){
		IconButton(
			onClick = {
				song?.let {
					onEvent(NowPlayingEvent.FavoriteChange(it))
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
				tint = contentColor
			)
		}
		Row {
			IconButton(
				onClick = onPlaylistQueueClicked
			) {
				Icon(
					painter = painterResource(R.drawable.ic_queue_music),
					contentDescription = stringResource(R.string.now_playing_queue),
					tint = contentColor
				)
			}
			IconButton(
				onClick = onTimerClicked

			) {
				Icon(
					painter = painterResource(R.drawable.ic_timer),
					contentDescription = stringResource(R.string.sleep_timer),
					tint = contentColor
				)
			}
			IconButton(
				onClick = onEqualizerClicked
			) {
				Icon(
					painter = painterResource(R.drawable.ic_tune),
					contentDescription = stringResource(R.string.equalizer),
					tint = contentColor
				)
			}
		}
	}
}