package com.example.boomex.core.data.database.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "playList")
data class PlayListEntity(
	@PrimaryKey
	val id: Long,
	@ColumnInfo(name = "name")
	val name: String,
	@ColumnInfo(name = "songCount")
	val songCount: Int,
	@ColumnInfo(name = "createdAt")
	val createdAt: Long = System.currentTimeMillis()
)
