package com.example.boomex.core.domain.model

import android.net.Uri

data class SongMetaData(
	val song: Song,
	val title: String,
	val artist:String,
	val album:String,
	val year: Long,
	val uri: Uri?
)
