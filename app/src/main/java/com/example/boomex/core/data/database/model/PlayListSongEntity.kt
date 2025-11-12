package com.example.boomex.core.data.database.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "playListSong")
data class PlayListSongEntity(
	@PrimaryKey(autoGenerate = true)
	val id: Long,
	@ColumnInfo(name = "playListId")
	val playListId: Long,
	@ColumnInfo(name = "songId")
	val songId: Long,
)
