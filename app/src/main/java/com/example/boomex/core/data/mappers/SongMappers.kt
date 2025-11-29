package com.example.boomex.core.data.mappers

import com.example.boomex.core.data.database.model.SongEntity
import com.example.boomex.core.domain.model.Song

fun SongEntity.toSong(): Song {
	return Song(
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
		fileName = fileName,
		lastModified = lastModified,
		createdAt = createdAt,
		modifiedAt = modifiedAt,
		isFavorite = isFavorite,
		playedAt = playedAt,
		playCount = playCount,
		relativePath = relativePath
	)
}

fun Song.toSongEntity(): SongEntity {
	return SongEntity(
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
		fileName = fileName,
		lastModified = lastModified,
		createdAt = createdAt,
		modifiedAt = modifiedAt,
		isFavorite = isFavorite,
		playedAt = playedAt,
		playCount = playCount,
		relativePath = relativePath
	)
}


