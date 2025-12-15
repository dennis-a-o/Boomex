plugins {
	alias(libs.plugins.android.application)
	alias(libs.plugins.kotlin.android)
	alias(libs.plugins.kotlin.compose)
	alias(libs.plugins.dagger.hilt.android)
	alias(libs.plugins.kotlin.serialization)
	alias(libs.plugins.ksp)
	alias(libs.plugins.room)
}

android {
	namespace = "com.example.boomex"
	compileSdk = 36

	defaultConfig {
		applicationId = "com.example.boomex"
		minSdk = 24
		targetSdk = 36
		versionCode = 1
		versionName = "1.0"

		testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
	}

	buildTypes {
		debug {
			isMinifyEnabled = false
			//applicationIdSuffix = ".debug"
		}
		release {
			isMinifyEnabled = true
			proguardFiles(
				getDefaultProguardFile("proguard-android-optimize.txt"),
				"proguard-rules.pro"
			)
		}
	}

	packaging {
		resources {
			excludes.add("/META-INF/{AL2.0,LGPL2.1}")
			pickFirsts += listOf(
				"META-INF/gradle/incremental.annotation.processors"
			)
			excludes += "META-INF/androidx/room/room-compiler-processing/LICENSE.txt"
		}
	}

	compileOptions {
		sourceCompatibility = JavaVersion.VERSION_11
		targetCompatibility = JavaVersion.VERSION_11
	}

	kotlin {
		jvmToolchain(11)
	}

	buildFeatures {
		compose = true
	}

	room {
		schemaDirectory("$projectDir/schemas")
	}

}

configurations.all {
	exclude(group = "com.intellij", module = "annotations")
}

dependencies {
	implementation(libs.androidx.core.ktx)
	implementation(libs.androidx.lifecycle.runtime.ktx)
	implementation(libs.androidx.activity.compose)
	implementation(platform(libs.androidx.compose.bom))
	implementation(libs.androidx.compose.ui)
	implementation(libs.androidx.compose.ui.graphics)
	implementation(libs.androidx.compose.ui.tooling.preview)
	implementation(libs.androidx.compose.material3)

	implementation(libs.androidx.appcompat)

	implementation(libs.compose.navigation)
	implementation(libs.androidx.hilt.navigation.compose)

	implementation(libs.kotlinx.serialization.json )

	implementation(libs.datastore)
	implementation(libs.datastore.preferences)
	implementation(libs.datastore.preferences.core)

	implementation(libs.androidx.core.splashscreen)
	implementation(libs.androidx.material3)
	//implementation(libs.androidx.glance.appwidget)

	ksp(libs.androidx.room.compiler)
	implementation(libs.androidx.room.ktx)
	implementation(libs.androidx.room.paging)
	implementation(libs.androidx.room.runtime)
	implementation(libs.androidx.room.testing)
	implementation(libs.androidx.junit.ktx)

	ksp(libs.dagger.hilt.compiler)
	implementation(libs.dagger.hilt.android)
	implementation(libs.dagger.hilt.android.testing)

	implementation(libs.androidx.hilt.common)
	implementation(libs.androidx.hilt.work)
	ksp(libs.androidx.hilt.compiler)

	implementation(libs.androidx.work.runtime)

	implementation(libs.coil.compose)

	implementation(libs.androidx.material3.window.size.class1)

	implementation(libs.kotlinx.coroutines.test)

	implementation(libs.androidx.appcompat)

	implementation(libs.media3.exoplayer)
	implementation(libs.media3.ui)
	implementation(libs.media3.session)
	implementation(libs.media3.common)
	implementation(libs.media)

	implementation(libs.androidx.documentfile)
	implementation(libs.androidx.palette)
	implementation(libs.androidx.test.core)
	implementation(libs.androidx.compose.material3.adaptive.navigationSuite)
	implementation(libs.google.accompanist.adaptive)
	
	implementation(libs.reorderable)

	testImplementation(libs.junit)
	androidTestImplementation(libs.androidx.junit)
	androidTestImplementation(libs.androidx.espresso.core)
	androidTestImplementation(platform(libs.androidx.compose.bom))
	androidTestImplementation(libs.androidx.compose.ui.test.junit4)
	androidTestImplementation (libs.androidx.test.core)
	androidTestImplementation (libs.androidx.test.core.ktx)
	androidTestImplementation (libs.androidx.test.runner)
	androidTestImplementation (libs.androidx.test.rules)
	debugImplementation(libs.androidx.compose.ui.tooling)
	debugImplementation(libs.androidx.compose.ui.test.manifest)
	testImplementation(kotlin("test"))
}