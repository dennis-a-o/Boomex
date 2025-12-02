package com.example.boomex.core.data.mappers

import com.example.boomex.core.data.database.model.PlayListEntity
import com.example.boomex.core.data.database.model.PlayListSongEntity
import com.example.boomex.core.domain.model.PlayList
import com.example.boomex.core.domain.model.PlayListSong
import okhttp3.internal.toLongOrDefault

fun PlayListEntity.toPlayList(): PlayList{
	return PlayList(
		id = id,
		name = name,
		albumId = albumId ?: 0,
		albumsIds = albumsIds?.split(",")?.map { it.toLongOrDefault(0) },
		songCount = songCount,
		createdAt = createdAt
	)
}

fun PlayList.toPlayListEntity(): PlayListEntity{
	return PlayListEntity(
		id = id,
		name = name,
		songCount = songCount,
		createdAt = createdAt
	)
}

fun PlayListSong.toPlayListSongEntity(): PlayListSongEntity{
	return PlayListSongEntity(
		id = id,
		playListId = playListId,
		songId = songId
	)
}

fun PlayListSongEntity.toPlayListSong(): PlayListSong{
	return PlayListSong(
		id = id,
		playListId = playListId,
		songId = songId
	)
}