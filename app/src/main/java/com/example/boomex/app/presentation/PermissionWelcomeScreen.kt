package com.example.boomex.app.presentation

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContent
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.boomex.R

@Composable
fun PermissionWelcomeScreen(
	requiredPermission: String,
	onPermissionResult: (Boolean) -> Unit,
) {
	val context = LocalContext.current

	val requestPermissionLauncher = rememberLauncherForActivityResult(
		ActivityResultContracts.RequestPermission()
	){ isGranted ->
		onPermissionResult(isGranted)
		Toast.makeText(context, "Permission $isGranted", Toast.LENGTH_LONG).show()
	}


	Column (
		modifier = Modifier
			.fillMaxSize()
			.windowInsetsPadding(WindowInsets.safeContent)
			.padding(horizontal = 16.dp),
		horizontalAlignment = Alignment.CenterHorizontally
	){
		Spacer(Modifier.height(16.dp))
		Icon(
			painter = painterResource(R.drawable.ic_launcher_foreground),
			contentDescription = null,
			tint = Color.Unspecified
		)
		Spacer(Modifier.height(16.dp))
		Text(
			text = stringResource(R.string.welcome_to_app_name_music_player),
			style = MaterialTheme.typography.headlineLarge,
			textAlign = TextAlign.Center,
			fontWeight = FontWeight.Bold,
			color = MaterialTheme.colorScheme.primary
		)
		Spacer(Modifier.height(64.dp))
		Text(
			text = stringResource(R.string.storage_access_description),
			style = MaterialTheme.typography.bodyMedium,
			color = MaterialTheme.colorScheme.outline,
			textAlign = TextAlign.Center,
		)
		Spacer(Modifier.height(16.dp))
		Button(
			onClick = {
				requestPermissionLauncher.launch(requiredPermission)
			}
		) {
			Text(stringResource(R.string.grant_permission))
		}
		Spacer(Modifier.weight(1f))
		Button(
			onClick = {
				requestPermissionLauncher.launch(requiredPermission)
			}
		) {
			Text(stringResource(R.string.lets_continue))
		}
		Spacer(Modifier.height(16.dp))
	}
}