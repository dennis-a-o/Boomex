package com.example.boomex.core.sync

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.boomex.core.domain.repository.MusicRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
internal class MediaSyncWorker @AssistedInject constructor(
	@Assisted context: Context,
	@Assisted params: WorkerParameters,
	private val musicRepository: MusicRepository
): CoroutineWorker(context,params) {

	override suspend fun doWork(): Result {
		return try {
			musicRepository.syncSongs()
			Result.success()
		}catch (e: Exception){
			Result.failure()
		}
	}
}