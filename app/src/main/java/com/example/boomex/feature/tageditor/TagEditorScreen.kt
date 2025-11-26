package com.example.boomex.feature.tageditor

import android.app.Activity
import android.content.ContentUris
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.boomex.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TagEditorScreen(
	viewModel: TagEditorViewModel = hiltViewModel(),
	onBackClicked: () -> Unit
) {
	val state by viewModel.state.collectAsState()

	val context = LocalContext.current

	val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) {
		it?.let {
			viewModel.onEvent(TagEditorEvent.ArtChange(it))
		}
	}

	val permissionLauncher = rememberLauncherForActivityResult(
		ActivityResultContracts.StartIntentSenderForResult()
	) { result ->
		if (result.resultCode == Activity.RESULT_OK){
			viewModel.onEvent(TagEditorEvent.Save)
		}else{
			Toast.makeText(context,"Permission denied",Toast.LENGTH_LONG).show()
		}
	}

	LaunchedEffect(state.intentRequest) {
		state.intentRequest?.let {
			permissionLauncher.launch(it)
			viewModel.onEvent(TagEditorEvent.ResetIntentRequest)
		}
	}

	Column (
		modifier = Modifier
			.fillMaxSize()
			.background(MaterialTheme.colorScheme.surfaceContainerLowest)
	){
		TopAppBar(
			title = {
				Text(stringResource(R.string.tag_editor))
			},
			navigationIcon = {
				IconButton(
					onClick = onBackClicked
				) {
					Icon(
						painter = painterResource(R.drawable.ic_arrow_back),
						contentDescription = null
					)
				}
			},
			colors = TopAppBarDefaults.topAppBarColors(
				containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
			)
		)

		Column (
			modifier = Modifier
				.fillMaxSize()
				.verticalScroll(rememberScrollState())
				.padding(horizontal = 16.dp)
				.windowInsetsPadding(WindowInsets.navigationBars),
			horizontalAlignment = Alignment.CenterHorizontally
		){
			Spacer(Modifier.height(16.dp))
			AsyncImage(
				model = if (state.artUri != null){
					state.artUri
				}else {
					state.albumId.let {
						ContentUris.withAppendedId(
							MediaStore.Audio.Albums.EXTERNAL_CONTENT_URI,
							it
						)
					}
				},
				contentDescription = null,
				modifier = Modifier
					.shadow(1.dp, RoundedCornerShape(16.dp))
					.size(150.dp)
					.clip(RoundedCornerShape(16.dp))
					.clickable{
						galleryLauncher.launch("image/*")
					},
				error = painterResource(R.drawable.default_music_art),
				contentScale = ContentScale.Crop
			)
			Spacer(Modifier.height(16.dp))
			OutlinedTextField(
				value = state.title,
				onValueChange = {
					viewModel.onEvent(TagEditorEvent.TitleChange(it))
				},
				modifier = Modifier
					.fillMaxWidth(),
				label = {
					Text(stringResource(R.string.title))
				},
				singleLine = true,
				keyboardOptions = KeyboardOptions(
					imeAction = ImeAction.Next
				),
				shape = RoundedCornerShape(16.dp)
			)
			Spacer(Modifier.height(16.dp))
			OutlinedTextField(
				value = state.artist,
				onValueChange = {
					viewModel.onEvent(TagEditorEvent.ArtistChange(it))
				},
				modifier = Modifier
					.fillMaxWidth(),
				label = {
					Text(stringResource(R.string.artist))
				}
				,
				singleLine = true,
				keyboardOptions = KeyboardOptions(
					imeAction = ImeAction.Next
				),
				shape = RoundedCornerShape(16.dp)
			)
			Spacer(Modifier.height(16.dp))
			OutlinedTextField(
				value = state.album,
				onValueChange = {
					viewModel.onEvent(TagEditorEvent.AlbumChange(it))
				},
				modifier = Modifier
					.fillMaxWidth(),
				label = {
					Text(stringResource(R.string.album))
				},
				singleLine = true,
				keyboardOptions = KeyboardOptions(
					imeAction = ImeAction.Next
				),
				shape = RoundedCornerShape(16.dp)
			)
			Spacer(Modifier.height(16.dp))
			OutlinedTextField(
				value = "${state.year}",
				onValueChange = {
					it.toLongOrNull()?.let { year ->
						viewModel.onEvent(TagEditorEvent.YearChange(year))
					}
				},
				modifier = Modifier
					.fillMaxWidth(),
				label = {
					Text(stringResource(R.string.year))
				},
				singleLine = true,
				keyboardOptions = KeyboardOptions(
					imeAction = ImeAction.Done
				),
				shape = RoundedCornerShape(16.dp)
			)
			Spacer(Modifier.height(16.dp))
			Button(
				onClick = {
					viewModel.onEvent(TagEditorEvent.Save)
				},
				modifier = Modifier
					.fillMaxWidth(),
				shape = RoundedCornerShape(16.dp)
			) {
				Text(stringResource(R.string.save))
			}
		}

	}
}