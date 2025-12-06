package com.example.boomex.feature.about

import android.content.Context
import android.content.pm.PackageManager
import android.graphics.drawable.AdaptiveIconDrawable
import android.os.Build
import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.drawable.toBitmap
import com.example.boomex.R
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(
	onBackClicked: () -> Unit,
) {
	val context = LocalContext.current
	val appVersion = lazy {  appVersion(context) }

	Column (
		modifier = Modifier
			.fillMaxSize()
			.windowInsetsPadding(WindowInsets.navigationBars)
	) {
		TopAppBar(
			title = {
				Text(stringResource(R.string.about))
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
			}
		)
		Column (
			modifier = Modifier
				.fillMaxSize()
				.padding(horizontal = 16.dp)
				.verticalScroll(rememberScrollState()),
			horizontalAlignment = Alignment.CenterHorizontally
		){
			Spacer(Modifier.height(32.dp))
			Icon(
				painter = AdaptiveIconPainterResource(R.mipmap.ic_launcher_round),
				contentDescription = null,
				modifier = Modifier,
				tint = Color.Unspecified
			)
			Spacer(Modifier.height(32.dp))
			Text(
				text = stringResource(R.string.app_name),
				style = MaterialTheme.typography.headlineLarge
			)
			Spacer(Modifier.height(16.dp))
			Text(
				text =stringResource(R.string.version, appVersion.value),
				style = MaterialTheme.typography.bodyMedium,
				color = MaterialTheme.colorScheme.outline
			)

			Spacer(Modifier.weight(1f))
			Text(
				text = stringResource(
					R.string.copyright_year_name,
					Calendar.getInstance().weekYear,
					stringResource(R.string.app_name)
				),
				style = MaterialTheme.typography.bodyMedium,
				color = MaterialTheme.colorScheme.outline
			)
		}
	}
}

@Composable
fun  AdaptiveIconPainterResource(
	@DrawableRes id: Int
): Painter {
	val res = LocalResources.current
	val theme = LocalContext.current.theme

	return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O){
		val adaptiveIcon = ResourcesCompat.getDrawable(res, id, theme) as? AdaptiveIconDrawable
		if (adaptiveIcon != null){
			BitmapPainter(adaptiveIcon.toBitmap().asImageBitmap())
		}else{
			painterResource(id)
		}
	}else{
		painterResource(id)
	}
}

fun appVersion(context: Context): String{
	val packageName = context.packageName
	var versionName = "1.0"

	try {
		val packageInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU){
			context.packageManager.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0))
		}else{
			context.packageManager.getPackageInfo(packageName,0)
		}

		versionName = packageInfo.versionName ?: ""

	}catch (e: Exception){ }

	return  versionName
}
