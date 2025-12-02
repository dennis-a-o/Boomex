package com.example.boomex.core.data.database.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
	tableName = "playList",
	indices = [Index(value = ["name"], unique = true)]
)
data class PlayListEntity(
	@PrimaryKey(autoGenerate = true)
	val id: Long,
	@ColumnInfo(name = "name")
	val name: String,
	@ColumnInfo(name = "albumId")
	val albumId: Long? = null,
	@ColumnInfo(name = "albumsIds")
	val albumsIds: String? = null,
	@ColumnInfo(name = "songCount")
	val songCount: Int = 0,
	@ColumnInfo(name = "createdAt")
	val createdAt: Long = System.currentTimeMillis()
)
