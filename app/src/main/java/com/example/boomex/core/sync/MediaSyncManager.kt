package com.example.boomex.core.sync

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit
import javax.inject.Inject

class MediaSyncManager @Inject constructor(
	 context: Context
) {
	private val workManager = WorkManager.getInstance(context)

	fun startPeriodicSync(){
		val syncWorkerRequest = PeriodicWorkRequestBuilder<MediaSyncWorker>(
			15, TimeUnit.MINUTES,
			5, TimeUnit.MINUTES
		)
			.setConstraints(
				Constraints.Builder()
					.setRequiresCharging(false)
					.setRequiresBatteryNotLow(true)
					.build()
			)
			.build()

		workManager.enqueueUniquePeriodicWork(
			"boomex_media_sync",
			ExistingPeriodicWorkPolicy.KEEP,
			syncWorkerRequest
		)
	}

	fun stopPeriodicSync(){
		workManager.cancelUniqueWork("boomex_media_sync")
	}

	fun startOneTimeSync(){
		val syncWorkerRequest  = OneTimeWorkRequestBuilder<MediaSyncWorker>()
			.setConstraints(
				Constraints.Builder()
					.build()
			)
			.build()

		workManager.enqueue(syncWorkerRequest)
	}
}