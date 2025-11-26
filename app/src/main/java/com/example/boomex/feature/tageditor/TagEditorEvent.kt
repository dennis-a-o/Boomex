package com.example.boomex.feature.tageditor

import android.net.Uri

sealed class TagEditorEvent {
	data class TitleChange(val title: String): TagEditorEvent()
	data class ArtistChange(val artist: String): TagEditorEvent()
	data class AlbumChange(val album: String): TagEditorEvent()
	data class ArtChange(val uri: Uri): TagEditorEvent()
	data class YearChange(val year: Long): TagEditorEvent()
	data object ResetIntentRequest: TagEditorEvent()
	data object Save: TagEditorEvent()
}