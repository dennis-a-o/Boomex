package com.example.boomex.app.presentation

import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.media3.common.util.UnstableApi
import com.example.boomex.core.player.PlayerManager
import com.example.boomex.core.presentation.theme.BoomexTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
	@Inject
	lateinit var pm: PlayerManager
	override fun onStart() {
		super.onStart()
		pm.start()
	}

	@OptIn(UnstableApi::class)
	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		enableEdgeToEdge()

		setContent {
			val darkTheme = isSystemInDarkTheme()

			window.navigationBarColor = MaterialTheme.colorScheme.surface.toArgb()

			BoomexTheme {
				val sal = rememberLauncherForActivityResult(
					ActivityResultContracts.GetMultipleContents()
				) { uris ->
					if (uris.isNotEmpty()){
						Log.d("URI","SUCCESS $uris")
						pm.test(uris)
					}else{
						Log.e("URI","ERROR $uris")
					}

				}
				val songArtData = pm.artData.collectAsState()

				Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
					Column(modifier = Modifier.padding(innerPadding)) {
						Greeting(
							name = "Android",
						)
						songArtData.value?.let { b->
							Image(
								bitmap = BitmapFactory.decodeByteArray(
									b,
									0,
									b.size
								).asImageBitmap(),
								contentDescription = null,
								modifier = Modifier
									.height(100.dp)
									.width(100.dp)
									.clip(RoundedCornerShape(16.dp))
									.background(MaterialTheme.colorScheme.inversePrimary),
								alignment = Alignment.TopCenter,
								contentScale = ContentScale.Crop

							)
						}
						Button(
							onClick = {
								sal.launch("audio/*")
							}
						) {
							Text("test")
						}
						Button(onClick = {
							pm.playPause()
						}) {
							Text("PP")
						}
					}
				}
			}
		}
	}

	override fun onDestroy() {
		super.onDestroy()
		pm.finish()
	}
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
	Column (modifier = modifier){
		Text(
			text = "Hello $name!",
		)
	}
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
	BoomexTheme {
		Greeting("Android")
	}
}