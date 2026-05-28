import java.util.Properties
import java.io.InputStream

plugins {
    alias(libs.plugins.android.application)
    id("com.google.gms.google-services")
}

// Load local.properties to read API keys safely
val localProperties = Properties()
val localPropertiesFile = rootProject.file("local.properties")
if (localPropertiesFile.exists()) {
    localPropertiesFile.inputStream().use { stream: InputStream ->
        localProperties.load(stream)
    }
}

val googleMapsKey = localProperties.getProperty("google_maps_key") ?: "YOUR_GOOGLE_MAPS_KEY"
val openWeatherApiKey = localProperties.getProperty("openweather_api_key") ?: "YOUR_OPENWEATHER_KEY"

android {
    namespace = "com.example.spotter"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "com.example.spotter"
        minSdk = 36
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // Inject API keys from local.properties (dynamic and secure)
        resValue("string", "google_maps_key", googleMapsKey)
        resValue("string", "openweather_api_key", openWeatherApiKey)
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        viewBinding = true
        resValues = true
    }
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
    
    // Firebase BoM and Services
    implementation(platform("com.google.firebase:firebase-bom:33.1.0"))
    implementation("com.google.firebase:firebase-firestore")
    implementation("com.google.firebase:firebase-storage")
    implementation("com.google.firebase:firebase-auth")

    // Glide
    implementation("com.github.bumptech.glide:glide:4.16.0")
    annotationProcessor("com.github.bumptech.glide:compiler:4.16.0")

    // ViewPager2 for image carousel
    implementation("androidx.viewpager2:viewpager2:1.1.0")

    // Google Maps & Location SDK
    implementation("com.google.android.gms:play-services-maps:19.0.0")
    implementation("com.google.android.gms:play-services-location:21.3.0")

    // OkHttp for networking (Weather API)
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
}