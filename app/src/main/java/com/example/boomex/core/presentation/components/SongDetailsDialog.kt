package com.example.boomex.core.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.boomex.R
import com.example.boomex.core.domain.model.Song
import com.example.boomex.core.presentation.util.UiUtil

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SongDetailsDialog(
	song: Song,
	modifier: Modifier = Modifier,
	onDismiss: () -> Unit
) {

	BasicAlertDialog(
		onDismissRequest = onDismiss,
		modifier = modifier
	) {
		Column (
			modifier = Modifier
				.wrapContentSize()
				.clip(RoundedCornerShape(32.dp))
				.background(
					MaterialTheme.colorScheme.surface,
					RoundedCornerShape(32.dp)
				)
				.padding(16.dp)
		){
			Text(
				text = stringResource(R.string.details),
				style = MaterialTheme.typography.titleLarge
			)
			Spacer(Modifier.height(16.dp))
			DetailItem(
				label = stringResource(R.string.file_path),
				value = song.uri
			)
			Spacer(Modifier.height(16.dp))
			DetailItem(
				label = stringResource(R.string.file_name),
				value = song.fileName
			)
			Spacer(Modifier.height(16.dp))
			DetailItem(
				label = stringResource(R.string.size),
				value = UiUtil.formatFileSize(song.size)
			)
			Spacer(Modifier.height(16.dp))
			DetailItem(
				label = stringResource(R.string.last_modified),
				value = UiUtil.formatDateTime(song.lastModified)
			)
			Spacer(Modifier.height(16.dp))
			DetailItem(
				label = stringResource(R.string.year),
				value = "${song.year}"
			)
			Spacer(Modifier.height(16.dp))
			DetailItem(
				label = stringResource(R.string.album),
				value = song.album
			)
			Spacer(Modifier.height(16.dp))
			DetailItem(
				label = stringResource(R.string.duration),
				value = UiUtil.formatDuration(song.duration)
			)
			Spacer(Modifier.height(32.dp))
			TextButton(
				modifier = Modifier
					.align(Alignment.End),
				onClick = {
					onDismiss()
				}
			) {
				Text(stringResource(R.string.ok))
			}
		}
	}
}

@Composable
private fun DetailItem(
	label: String,
	value: String,
	modifier: Modifier = Modifier
){
	val annotatedString = buildAnnotatedString {
		withStyle(
			SpanStyle(
				color = MaterialTheme.colorScheme.onSurface,
				fontWeight = FontWeight.Bold
			)
		){
			append("$label:")
		}
		append(" ")
		withStyle(
			SpanStyle(
				color = MaterialTheme.colorScheme.onSurface.copy(0.7f),
				fontWeight = FontWeight.Normal
			)
		){
			append(value)
		}
	}
	Text(
		text = annotatedString,
		modifier = modifier,
	)
}