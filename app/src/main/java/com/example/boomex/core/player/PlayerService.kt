package com.example.boomex.core.player

import android.app.PendingIntent
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.CommandButton
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionResult
import com.example.boomex.R
import com.example.boomex.app.presentation.MainActivity
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlin.system.exitProcess


@UnstableApi
@AndroidEntryPoint
class PlayerService: MediaSessionService() {
	private lateinit var player: ExoPlayer
	private  var mediaSession: MediaSession? = null

	private var isFavorite = false

	companion object {
		const val COMMAND_SEEK_PREV = "SEEK_PREV"
		const val COMMAND_PLAY_PAUSE = "PLAY_PAUSE"
		const val COMMAND_SEEK_NEXT = "SEEK_NEXT"
		const val COMMAND_CLOSE = "CLOSE"
		const val COMMAND_FAVORITE = "FAVORITE"
	}

	private val customLayout = listOf(
		CommandButton.Builder(CommandButton.ICON_PREVIOUS)
			.setDisplayName("Previous")
			.setSessionCommand(SessionCommand(COMMAND_SEEK_PREV, Bundle.EMPTY))
			.setCustomIconResId(R.drawable.ic_skip_previous)
			.setSlots(CommandButton.SLOT_BACK)
			.setEnabled(true)
			.build(),
		CommandButton.Builder(CommandButton.ICON_UNDEFINED)
			.setDisplayName("PlayPause")
			.setSessionCommand(SessionCommand(COMMAND_PLAY_PAUSE, Bundle.EMPTY))
			.setCustomIconResId(R.drawable.ic_pause)
			.setSlots(CommandButton.SLOT_CENTRAL)
			.build(),
		CommandButton.Builder(CommandButton.ICON_NEXT)
			.setDisplayName("Next")
			.setSessionCommand(SessionCommand(COMMAND_SEEK_NEXT, Bundle.EMPTY))
			.setCustomIconResId(R.drawable.ic_skip_next)
			.setSlots(CommandButton.SLOT_FORWARD)
			.build(),
		CommandButton.Builder(CommandButton.ICON_UNDEFINED)
			.setDisplayName("UnFavorite")
			.setSessionCommand(SessionCommand(COMMAND_FAVORITE, Bundle.EMPTY))
			.setCustomIconResId(R.drawable.ic_favorite_border)
			.setSlots(CommandButton.SLOT_OVERFLOW)
			.build(),
		CommandButton.Builder(CommandButton.ICON_UNDEFINED)
			.setDisplayName("Close")
			.setSessionCommand(SessionCommand(COMMAND_CLOSE, Bundle.EMPTY))
			.setCustomIconResId(R.drawable.ic_close)
			.setSlots(CommandButton.SLOT_OVERFLOW)
			.build(),
	)

	@Inject
	lateinit var playerManager: PlayerManager

	override fun onCreate() {
		super.onCreate()
		initializeExoPlayerAndMediaSession()
	}

	private fun initializeExoPlayerAndMediaSession(){
		player = ExoPlayer
			.Builder(this)
			.setAudioAttributes(
				AudioAttributes.Builder()
					.setUsage(C.USAGE_MEDIA)
					.setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
					.build(),
				true
			)
			.build()
		if (mediaSession == null) {
			mediaSession = MediaSession.Builder(this, player)
				.setId("Boomex")
				.setBitmapLoader(PlayerBitmapLoader(this))
				.setCallback(PlayerSessionCallback())
				.setSessionActivity(
					PendingIntent.getActivity(
						this,
						0,
						Intent(this, MainActivity::class.java).apply {
							flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
							putExtra("from_notification", true)
						},
						PendingIntent.FLAG_UPDATE_CURRENT  or PendingIntent.FLAG_IMMUTABLE
					)
				)
				.setMediaButtonPreferences(customLayout)
				.build()
		}
	}

	override fun onGetSession(
		controllerInfo: MediaSession.ControllerInfo
	): MediaSession? = mediaSession

	override fun onTaskRemoved(rootIntent: Intent?) {
		super.onTaskRemoved(rootIntent)
		if (player.playWhenReady){
			player.pause()
		}
		stopSelf()
	}

	override fun onDestroy() {
		mediaSession?.run {
			player.release()
			release()
			mediaSession = null
		}
		super.onDestroy()
	}

	private fun handlePreviousCommand(){
		playerManager.previousSong()
	}

	private fun handleNextCommand(){
		playerManager.nextSong()
	}

	private fun handleFavoriteCommand(){
		isFavorite = !isFavorite
		updateFavoriteButton()
		//save to db for repository
	}

	private fun updateFavoriteButton(){
		val favoriteButton = CommandButton.Builder(CommandButton.ICON_UNDEFINED)
			.setDisplayName(if(isFavorite) "Favorite" else "UnFavorite")
			.setSessionCommand(SessionCommand(COMMAND_FAVORITE, Bundle.EMPTY))
			.setCustomIconResId(if(isFavorite) R.drawable.ic_favorite else R.drawable.ic_favorite_border)
			.setSlots(CommandButton.SLOT_OVERFLOW)
			.build()

		val currentLayout = mediaSession?.mediaButtonPreferences
		val updatedLayout = currentLayout?.map { button ->
			if (button.sessionCommand?.customAction == COMMAND_FAVORITE){
				favoriteButton
			}else{
				button
			}
		}

		updatedLayout?.let { mediaSession?.setMediaButtonPreferences(it) }
	}

	private fun handleCloseCommand(){
		stopSelf()
		exitProcess(0)
	}

	private fun updateFavorite(){

	}

	@UnstableApi
	inner class PlayerSessionCallback: MediaSession.Callback {
		override fun onSetMediaItems(
			mediaSession: MediaSession,
			controller: MediaSession.ControllerInfo,
			mediaItems: List<MediaItem>,
			startIndex: Int,
			startPositionMs: Long
		): ListenableFuture<MediaSession.MediaItemsWithStartPosition> {
			Log.d("PlayerService","onSetMediaItems() $mediaItems")
			return super.onSetMediaItems(
				mediaSession,
				controller,
				mediaItems,
				startIndex,
				startPositionMs
			)
		}

		override fun onConnect(
			session: MediaSession,
			controller: MediaSession.ControllerInfo
		): MediaSession.ConnectionResult {
			val connectionResult = super.onConnect(session, controller)
			val availableSessionCommands = connectionResult.availableSessionCommands.buildUpon()

			customLayout.map { commandButton ->
				commandButton.sessionCommand?.let(availableSessionCommands::add)
			}

			return MediaSession.ConnectionResult.accept(
				availableSessionCommands.build(),
				connectionResult.availablePlayerCommands
			)
		}

		override fun onCustomCommand(
			session: MediaSession,
			controller: MediaSession.ControllerInfo,
			customCommand: SessionCommand,
			args: Bundle
		): ListenableFuture<SessionResult> {
			return when(customCommand.customAction){
				COMMAND_SEEK_PREV ->{
					handlePreviousCommand()
					Futures.immediateFuture(SessionResult(SessionResult.RESULT_SUCCESS))
				}
				COMMAND_SEEK_NEXT ->{
					handleNextCommand()
					Futures.immediateFuture(SessionResult(SessionResult.RESULT_SUCCESS))
				}
				COMMAND_FAVORITE -> {
					handleFavoriteCommand()
					Futures.immediateFuture(SessionResult(SessionResult.RESULT_SUCCESS))
				}
				COMMAND_CLOSE ->{
					handleCloseCommand()
					Futures.immediateFuture(SessionResult(SessionResult.RESULT_SUCCESS))
				}
				else-> {
					super.onCustomCommand(session, controller, customCommand, args)
				}
			}
		}

		override fun onPostConnect(session: MediaSession, controller: MediaSession.ControllerInfo) {
			super.onPostConnect(session, controller)
			if (customLayout.isEmpty()){
				mediaSession?.setMediaButtonPreferences(customLayout)
			}
		}
	}
}