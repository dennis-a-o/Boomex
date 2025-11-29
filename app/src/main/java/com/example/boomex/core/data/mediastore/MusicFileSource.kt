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
				MediaStore.Audio.AudioColumns._ID,
				MediaStore.Audio.AudioColumns.TITLE,
				MediaStore.Audio.AudioColumns.ARTIST,
				MediaStore.Audio.AudioColumns.ARTIST_ID,
				MediaStore.Audio.AudioColumns.ALBUM,
				MediaStore.Audio.AudioColumns.ALBUM_ID,
				MediaStore.Audio.AudioColumns.DURATION,
				MediaStore.Audio.AudioColumns.DATA,
				MediaStore.Audio.AudioColumns.TRACK,
				MediaStore.Audio.AudioColumns.RELATIVE_PATH,
				MediaStore.Audio.AudioColumns.SIZE,
				MediaStore.Audio.AudioColumns.YEAR,
				MediaStore.Audio.AudioColumns.ARTIST,
				MediaStore.Audio.AudioColumns.DATE_MODIFIED,
				MediaStore.Audio.AudioColumns.DISPLAY_NAME,
			)

			val selection =  "${MediaStore.Audio.AudioColumns.IS_MUSIC} = 1"
			val sortOrder = MediaStore.Audio.Media.DEFAULT_SORT_ORDER
			val musicCursor = context.contentResolver.query(
				MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
				projection,
				selection,
				null,
				sortOrder
			)

			musicCursor?.use { cursor ->
				val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.AudioColumns._ID)
				val titleColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
				val artistColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
				val artistIdColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST_ID)
				val albumColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
				val albumIdColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
				val durationColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
				val uriColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)
				val yearColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.YEAR)
				val sizeColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.SIZE)
				val dateModifiedColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_MODIFIED)
				val displayNameColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DISPLAY_NAME)
				val relativePathColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.RELATIVE_PATH)

				while (cursor.moveToNext()) {

					val id = cursor.getLong(idColumn)
					val title = cursor.getString(titleColumn)
					val artist = cursor.getString(artistColumn)
					val artistId = cursor.getLong(artistIdColumn)
					val album = cursor.getString(albumColumn)
					val albumId = cursor.getLong(albumIdColumn)
					val duration = cursor.getLong(durationColumn)
					val uri = cursor.getString(uriColumn)
					val year = cursor.getLong(yearColumn)
					val size = cursor.getLong(sizeColumn)
					val dateModified = cursor.getLong(dateModifiedColumn)
					val fileName = cursor.getString(displayNameColumn)
					val relativePath = musicCursor.getString(relativePathColumn)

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
								bitrate = 0L,
								year = year,
								size = size,
								lastModified = (dateModified * 1000),//convert dateModified from seconds to milliseconds
								fileName = fileName,
								relativePath = relativePath
							)
						)
					}
				}
			}

			songs
		}
	}
}