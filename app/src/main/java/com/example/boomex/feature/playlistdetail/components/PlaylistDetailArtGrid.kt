package com.example.boomex.feature.playlistdetail.components

import android.content.ContentUris
import android.provider.MediaStore
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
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
fun PlaylistDetailArtGrid(
	playList: PlayList?,
	modifier: Modifier = Modifier
) {
	if (playList?.albumsIds != null && playList.albumsIds.size >= 2){
		Box(
			modifier = modifier
				.shadow(
					elevation = 1.dp,
					shape = RoundedCornerShape(
						topStart = 64.dp,
						bottomEnd = 64.dp
					)
				)
				.size(250.dp)
		) {
			LazyVerticalGrid(
				columns = GridCells.Fixed(2),
				modifier = Modifier
					.rotate(45f)
					.size(250.dp),
				contentPadding = PaddingValues(20.dp),
				verticalArrangement = Arrangement.spacedBy(16.dp),
				horizontalArrangement = Arrangement.spacedBy(16.dp),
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
								.height(100.dp)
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
			modifier = modifier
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
	}
}