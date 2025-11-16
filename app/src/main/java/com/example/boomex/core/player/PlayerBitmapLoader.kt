package com.example.boomex.core.player

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.media3.common.MediaMetadata
import androidx.media3.common.util.BitmapLoader
import androidx.media3.common.util.UnstableApi
import com.example.boomex.R
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture


@UnstableApi
class PlayerBitmapLoader(
	private val context: Context
): BitmapLoader {
	override fun loadBitmapFromMetadata(metadata: MediaMetadata): ListenableFuture<Bitmap>? {
		val data = metadata.artworkData
		val bitmap = if (data?.isNotEmpty() ?: false){
			BitmapFactory.decodeByteArray(data,0,data.size)
		}else{
			val stream = context.resources.openRawResource(R.raw.default_music_art)
			BitmapFactory.decodeStream(stream)
		}
		return Futures.immediateFuture(bitmap)
	}

	override fun supportsMimeType(mimeType: String): Boolean {
		return mimeType.isNotEmpty()
	}

	override fun decodeBitmap(data: ByteArray): ListenableFuture<Bitmap> {
		val bitmap = if (data.isNotEmpty()){
			BitmapFactory.decodeByteArray(data,0,data.size)
		}else{
			val stream = context.resources.openRawResource(R.raw.default_music_art)
			BitmapFactory.decodeStream(stream)
		}

		return Futures.immediateFuture(bitmap)
	}

	override fun loadBitmap(uri: Uri): ListenableFuture<Bitmap> {
		return try {
			val  bitmap = if (uri.path!= null){
				BitmapFactory.decodeStream(context.contentResolver.openInputStream(uri))
			} else {
				val stream = context.resources.openRawResource(R.raw.default_music_art)
				BitmapFactory.decodeStream(stream)
			}
			Futures.immediateFuture(bitmap)
		} catch (e: Exception){
			val stream = context.resources.openRawResource(R.raw.default_music_art)
			val bitmap = BitmapFactory.decodeStream(stream)
			Futures.immediateFuture(bitmap)
		}
	}
}