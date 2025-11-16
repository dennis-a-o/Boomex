package com.example.boomex.core.player

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.PlayerNotificationManager
import com.example.boomex.R
import com.example.boomex.app.MainActivity

@UnstableApi
class PlayerNotificationProvider(
	private val context: Context,
): PlayerNotificationManager.MediaDescriptionAdapter {
	override fun getCurrentContentTitle(player: Player): CharSequence {
		return player.mediaMetadata.title ?:
		player.mediaMetadata.displayTitle ?:
		player.mediaMetadata.albumTitle ?:
		player.mediaMetadata.subtitle ?:
		"Unknown Title"
	}

	override fun createCurrentContentIntent(player: Player): PendingIntent? {
		val intent = Intent(context, MainActivity::class.java).apply {
			flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
			putExtra("from_notification", true)
		}

		return PendingIntent.getActivity(
			context,
			0,
			intent,
			PendingIntent.FLAG_UPDATE_CURRENT  or PendingIntent.FLAG_IMMUTABLE
		)
	}

	override fun getCurrentContentText(player: Player): CharSequence? {
		return player.mediaMetadata.artist ?:
		player.mediaMetadata.albumArtist ?:
		player.mediaMetadata.description ?:
		"Unknown Artist"
	}

	override fun getCurrentLargeIcon(
		player: Player,
		callback: PlayerNotificationManager.BitmapCallback
	): Bitmap? {
		val artData = player.mediaMetadata.artworkData
		return if (artData != null){
			BitmapFactory.decodeByteArray(artData,0,artData.size)
		}else{
			val stream = context.resources.openRawResource(R.raw.default_music_art)
			BitmapFactory.decodeStream(stream)
		}
	}

}