package com.example.boomex.core.presentation.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object UiUtil {
	fun formatFileSize(bytes: Long): String{
		if (bytes < 0) return "0 B"

		val kb = 1024.0
		val mb = kb * 1024
		val gb = mb * 2024

		return when{
			bytes >= gb -> String.format("%.1f GB", bytes/gb)
			bytes >= mb -> String.format("%.1f MB", bytes/mb)
			bytes >= kb -> String.format("%.1f KB", bytes/kb)
			else -> "$bytes B"
		}
	}

	fun formatDuration(millis: Long): String{
		if (millis < 0) return  "00:00"

		val totalSeconds = millis / 1000
		val seconds = totalSeconds % 60
		val minutes = (totalSeconds / 60) % 60
		val hours = totalSeconds / 3600

		return when{
			hours > 0 -> String.format("%02d:%02d:%02d", hours,minutes, seconds)
			minutes > 0 -> String.format("%02d:%02d", minutes, seconds)
			else -> String.format("%02d:%02d", 0, seconds)
		}
	}

	fun formatDateTime(millis: Long, timeZone: TimeZone = TimeZone.getDefault()): String{
		if (millis < 0 ) return "1979/01/01 00:00:00"

		val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())
		sdf.timeZone = timeZone

		return sdf.format(Date(millis))
	}
}