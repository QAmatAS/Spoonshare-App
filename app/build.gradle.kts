import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

val apiBaseUrl: String =
    (providers.gradleProperty("apiBaseUrl").orNull
        ?: "https://ralwa.honeyotu.my.id").trimEnd('/') + "/"

android {
    namespace = "com.example.mapboxtestapp"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.mapboxtestapp"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField("String", "API_BASE_URL", "\"$apiBaseUrl\"")
        buildConfigField(
            "boolean",
            "NOTIFICATIONS_ENABLED",
            (providers.gradleProperty("notificationsEnabled").orNull ?: "true"),
        )
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

val adbExecutable: File = run {
    val sdkDir = Properties().apply {
        val props = rootProject.file("local.properties")
        if (props.exists()) props.inputStream().use { load(it) }
    }.getProperty("sdk.dir")
        ?: System.getenv("ANDROID_HOME")
        ?: System.getenv("ANDROID_SDK_ROOT")
    listOfNotNull(sdkDir)
        .map { file("$it/platform-tools/adb.exe") }
        .firstOrNull { it.exists() }
        ?: file("adb.exe")
}

val connectDevApi = tasks.register<Exec>("connectDevApi") {
    group = "dev"
    description = "Runs `adb reverse tcp:3000 tcp:3000` so the app can reach the host backend."
    isIgnoreExitValue = true
    commandLine(adbExecutable.absolutePath, "reverse", "tcp:3000", "tcp:3000")
}

tasks.matching { it.name == "assembleDebug" || it.name == "installDebug" }
    .configureEach { finalizedBy(connectDevApi) }

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    implementation(libs.androidx.work.runtime)
    ksp(libs.androidx.room.compiler)
    testImplementation(libs.junit)
    testImplementation(libs.okhttp.mockwebserver)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)

    implementation("com.mapbox.maps:android-ndk27:11.33.0")
    implementation("com.mapbox.extension:maps-compose-ndk27:11.33.0")
    implementation("androidx.compose.material3:material3:1.2.1")
    implementation("io.coil-kt:coil-compose:2.6.0")
}
