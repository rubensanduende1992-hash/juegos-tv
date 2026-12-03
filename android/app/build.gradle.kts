plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
android {
    namespace = "com.juegos.tv"
    compileSdk = 34
    defaultConfig { applicationId = "com.juegos.tv"; minSdk = 24; targetSdk = 34; versionCode = System.getenv("GITHUB_RUN_NUMBER")?.toIntOrNull() ?: 1; versionName = "1.0"; ndk { abiFilters += listOf("armeabi-v7a", "arm64-v8a") } }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    signingConfigs { getByName("debug") { storeFile = file("debug.keystore"); storePassword = "android"; keyAlias = "androiddebugkey"; keyPassword = "android" } }
    kotlinOptions { jvmTarget = "17"; freeCompilerArgs += listOf("-Xskip-metadata-version-check") }
    packaging { jniLibs { useLegacyPackaging = true } }
}
dependencies {
    implementation("org.nanohttpd:nanohttpd:2.3.1")
    implementation("androidx.core:core:1.12.0")
    implementation("com.journeyapps:zxing-android-embedded:4.3.0")
    // Emuladores nativos (NES, SNES, Sega, PlayStation) dentro de la app
    implementation("com.github.Swordfish90:LibretroDroid:0.14.0")
    // Lectura de .7z (NES, SNES, Sega)
    implementation("org.apache.commons:commons-compress:1.21")
    implementation("org.tukaani:xz:1.9")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.6.2")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
}
