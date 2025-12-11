package com.example.boomex.feature.playlists.components

import android.content.ContentUris
import android.provider.MediaStore
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.boomex.R
import com.example.boomex.core.domain.model.PlayList

@Composable
fun PlaylistsArtGrid(
	playList: PlayList?,
	modifier: Modifier = Modifier
) {
	if (playList?.albumsIds != null && playList.albumsIds.size >= 2){
		Box(
			modifier = modifier
				.shadow(
					elevation = 1.dp,
					shape = RoundedCornerShape(16.dp)
				)
				.background(MaterialTheme.colorScheme.surfaceContainerLowest)

				.size(150.dp)
		) {
			LazyVerticalGrid(
				columns = GridCells.Fixed(2),
				modifier = Modifier
					.rotate(20f)
					.size(150.dp),
				verticalArrangement = Arrangement.spacedBy(8.dp),
				horizontalArrangement = Arrangement.spacedBy(8.dp),
				userScrollEnabled = false

			) {
				for (i in 0 until 4){
					item {
						AsyncImage(
							model = ContentUris.withAppendedId(
								MediaStore.Audio.Albums.EXTERNAL_CONTENT_URI,
								if (i >= playList.albumsIds.size){
									playList.albumsIds[(i % playList.albumsIds.size)]
								}else {
									playList.albumsIds[i]
								}
							)
							,
							contentDescription = null,
							modifier = modifier
								.shadow(
									elevation = 1.dp,
									shape = RoundedCornerShape(16.dp)
								)
								.height(70.dp)
								.clip(RoundedCornerShape(topStart = 16.dp)),
							error = painterResource(R.drawable.default_music_art),
							contentScale = ContentScale.Crop
						)
					}
				}
			}
		}
	}else {
		AsyncImage(
			model = playList?.albumId.let {
				ContentUris.withAppendedId(
					MediaStore.Audio.Albums.EXTERNAL_CONTENT_URI,
					it ?: -1
				)
			},
			contentDescription = null,
			modifier = Modifier
				.background(MaterialTheme.colorScheme.surfaceContainerLowest)
				.shadow(1.dp, RoundedCornerShape(16.dp))
				.height(150.dp)
				.fillMaxWidth()
				.clip(RoundedCornerShape(16.dp)),
			error = painterResource(R.drawable.default_music_art),
			contentScale = ContentScale.Crop
		)
	}
}