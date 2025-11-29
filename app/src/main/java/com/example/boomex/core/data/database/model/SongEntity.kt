package com.example.boomex.core.data.database.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "songs")
data class SongEntity(
	@PrimaryKey
	val id: Long,
	@ColumnInfo(name = "title")
	val title: String,
	@ColumnInfo(name = "artist")
	val artist: String,
	@ColumnInfo(name = "artistId")
	val artistId: Long,
	@ColumnInfo(name = "album")
	val album: String,
	@ColumnInfo(name = "albumId")
	val albumId: Long,
	@ColumnInfo(name = "duration")
	val duration: Long,
	@ColumnInfo(name = "uri")
	val uri: String,
	@ColumnInfo(name = "bitrate")
	val bitrate: Long = 0,
	@ColumnInfo(name = "year")
	val year: Long = 0,
	@ColumnInfo(name = "size")
	val size: Long = 0,
	@ColumnInfo(name = "fileName")
	val fileName: String = "",
	@ColumnInfo(name = "lastModified")
	val lastModified: Long = 0,
	@ColumnInfo(name = "createdAt")
	val createdAt: Long = 0,
	@ColumnInfo(name = "modifiedAt")
	val modifiedAt: Long = 0,
	@ColumnInfo(name = "isFavorite")
	val isFavorite: Boolean = false,
	@ColumnInfo(name = "playCount")
	val playCount: Long = 0,
	@ColumnInfo(name = "playedAt")
	val playedAt: Long = 0,
	@ColumnInfo(name = "relativePath")
	val relativePath: String
)
