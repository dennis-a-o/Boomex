package com.example.boomex.feature.tageditor

import android.net.Uri
import androidx.activity.result.IntentSenderRequest
import com.example.boomex.core.domain.model.Song

data class TagEditorState(
	val song: Song? = null,
	val title: String = "",
	val artist: String = "",
	val album: String = "",
	val year: Long = 1970,
	val albumId: Long = 0,
	val artUri: Uri? = null,
	val intentRequest: IntentSenderRequest? = null
)
