package com.example.boomex.core.data.mediastore

import android.content.Context
import android.provider.MediaStore
import com.example.boomex.core.domain.model.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MusicFileSource @Inject constructor(
	private val context: Context
) {

	suspend fun scanMusic(): List<Song>{
		return withContext(Dispatchers.IO) {
			val songs = mutableListOf<Song>()

			var projection = arrayOf(
				MediaStore.Audio.Media._ID,
				MediaStore.Audio.Media.TITLE,
				MediaStore.Audio.Media.ARTIST,
				MediaStore.Audio.Media.ARTIST_ID,
				MediaStore.Audio.Media.ALBUM,
				MediaStore.Audio.Media.ALBUM_ID,
				MediaStore.Audio.Media.DURATION,
				MediaStore.Audio.Media.DATA,
				MediaStore.Audio.Media.BITRATE,
				MediaStore.Audio.Media.YEAR,
				MediaStore.Audio.Media.ARTIST,
				MediaStore.Audio.Media.DATE_MODIFIED,
				MediaStore.Audio.Media.DISPLAY_NAME,
			)

			val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0"

			context.contentResolver.query(
				MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
				projection,
				selection,
				null,
				null
			)?.use { cursor ->
				val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
				val titleColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
				val artistColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
				val artistIdColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST_ID)
				val albumColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
				val albumIdColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
				val durationColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
				val uriColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)
				val bitrateColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.BITRATE)
				val yearColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.YEAR)
				val sizeColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.SIZE)
				val dateModifiedColumn =
					cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_MODIFIED)
				val displayNameColumn =
					cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DISPLAY_NAME)

				while (cursor.moveToNext()) {
					val id = cursor.getLong(idColumn)
					val title = cursor.getString(titleColumn)
					val artist = cursor.getString(artistColumn)
					val artistId = cursor.getLong(artistIdColumn)
					val album = cursor.getString(albumColumn)
					val albumId = cursor.getLong(albumIdColumn)
					val duration = cursor.getLong(durationColumn)
					val uri = cursor.getString(uriColumn)
					val bitrate = cursor.getLong(bitrateColumn)
					val year = cursor.getLong(yearColumn)
					val size = cursor.getLong(sizeColumn)
					val dateModified = cursor.getLong(dateModifiedColumn)
					val fileName = cursor.getString(displayNameColumn)

					if (duration > 0) {
						songs.add(
							Song(
								id = id,
								title = title,
								artist = artist,
								artistId = artistId,
								album = album,
								albumId = albumId,
								duration = duration,
								uri = uri,
								bitrate = bitrate,
								year = year,
								size = size,
								lastModified = dateModified,
								fileName = fileName
							)
						)
					}
				}
			}

			songs
		}
	}
}