package com.example.boomex.core.data.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.boomex.core.domain.model.PlaybackEffects
import com.example.boomex.core.domain.model.PlaybackState
import com.example.boomex.core.domain.model.RepeatMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

@Singleton
class PlayerPreferencesDataSource @Inject constructor(
	@Named("player")
	private val playerDataStore: DataStore<Preferences>
){
	companion object{
		val KEY_LAST_SONG_ID = longPreferencesKey("last_song_id")
		val KEY_LAST_POSITION = longPreferencesKey("last_position")
		val KEY_SHUFFLE = booleanPreferencesKey("shuffle_enabled")
		val KEY_REPEAT = intPreferencesKey("repeat_mode")
		val KEY_NOW_PLAYING_SONGS = stringPreferencesKey("now_playing_songs")
		val KEY_PLAYBACK_SPEED = floatPreferencesKey("playback_speed")
		val KEY_PLAYBACK_PITCH = floatPreferencesKey("playback_pitch")
	}

	suspend fun savePlaybackState(
		playbackState: PlaybackState
	){
		playerDataStore.edit { prefs ->
			prefs[KEY_LAST_SONG_ID] = playbackState.songId
			prefs[KEY_LAST_POSITION] = playbackState.position
			prefs[KEY_SHUFFLE] = playbackState.shuffle
			prefs[KEY_REPEAT] = when(playbackState.repeat) {
				RepeatMode.OFF -> 0
				RepeatMode.ONE -> 1
				RepeatMode.ALL -> 2
			}
			prefs[KEY_NOW_PLAYING_SONGS] = Json.encodeToString(playbackState.nowPlayingSongIds)
		}
	}

	suspend fun getPlaybackState(): PlaybackState {
		val prefs = playerDataStore.data.first()
		return PlaybackState(
			songId = prefs[KEY_LAST_SONG_ID] ?: -1L,
			position = prefs[KEY_LAST_POSITION] ?: 0,
			shuffle = prefs[KEY_SHUFFLE] ?: false,
			repeat = when(prefs[KEY_REPEAT]){
				1 -> RepeatMode.ONE
				2 -> RepeatMode.ALL
				else -> RepeatMode.OFF
			},
			nowPlayingSongIds = try {
				val json = prefs[KEY_NOW_PLAYING_SONGS] ?: "{}"
				Json.decodeFromString<List<Long>>(json)
			}catch (e: Exception){
				emptyList()
			}
		)
	}

	suspend fun savePlaybackEffects(
		playbackEffects: PlaybackEffects
	){
		playerDataStore.edit { prefs ->
			prefs[KEY_PLAYBACK_SPEED] = playbackEffects.speed
			prefs[KEY_PLAYBACK_PITCH] = playbackEffects.pitch
		}
	}

	fun getPlaybackEffects(): Flow<PlaybackEffects> {
		return playerDataStore.data.map { prefs ->
			PlaybackEffects(
				speed = prefs[KEY_PLAYBACK_SPEED] ?: 1f,
				pitch = prefs[KEY_PLAYBACK_PITCH] ?: 1f
			)
		}
	}
}