package com.example.boomex.feature.tageditor

import android.app.RecoverableSecurityException
import android.os.Build
import androidx.activity.result.IntentSenderRequest
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.boomex.app.navigation.Route
import com.example.boomex.core.domain.model.SongMetaData
import com.example.boomex.core.domain.repository.MusicRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TagEditorViewModel @Inject constructor(
	private val musicRepository: MusicRepository,
	savedStateHandle: SavedStateHandle
): ViewModel() {
	private val songId =  savedStateHandle.toRoute<Route.TagEditor>().songId

	private val _state = MutableStateFlow(TagEditorState())

	val state = _state.asStateFlow()

	init {
		getSong()
	}

	fun onEvent(event: TagEditorEvent){
		when(event) {
			is TagEditorEvent.AlbumChange -> {
				_state.update {
					it.copy(album = event.album)
				}
			}

			is TagEditorEvent.ArtChange -> {
				_state.update {
					it.copy(artUri = event.uri)
				}
			}

			is TagEditorEvent.ArtistChange -> {
				_state.update {
					it.copy(artist = event.artist)
				}
			}

			TagEditorEvent.Save -> save()

			is TagEditorEvent.TitleChange -> {
				_state.update {
					it.copy(title = event.title)
				}
			}

			is TagEditorEvent.YearChange -> {
				_state.update {
					it.copy(year = event.year)
				}
			}

			TagEditorEvent.ResetIntentRequest -> {
				_state.update {
					it.copy(intentRequest = null)
				}
			}
		}
	}

	private fun getSong(){
		viewModelScope.launch {
			musicRepository.getSong(songId)?.let { song ->
				_state.update {
					it.copy(
						song = song,
						title = song.title,
						artist = song.artist,
						album = song.album,
						year = song.year,
						albumId = song.albumId
					)
				}
			}
		}
	}

	private fun save(){
		viewModelScope.launch {
			try {
				_state.value.song?.let {
					musicRepository.updateSongMetaData(
						SongMetaData(
							song = it,
							title = _state.value.title,
							artist = _state.value.artist,
							album = _state.value.album,
							year = _state.value.year,
							uri = _state.value.artUri
						)
					)
				}
			} catch(e: SecurityException){
				if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
					if (e is RecoverableSecurityException) {

						val intentSender = e.userAction.actionIntent.intentSender
						val request = IntentSenderRequest.Builder(intentSender).build()

						_state.update {
							it.copy(intentRequest =  request)
						}
					}
				}
			}catch (_: Exception){ }
		}
	}
}