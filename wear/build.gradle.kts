import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.io.FileInputStream
import java.util.Properties

plugins {
    id ("com.android.application")
    id ("kotlinx-serialization")
    id ("com.google.devtools.ksp")
    id ("com.google.dagger.hilt.android")
    id ("org.jetbrains.kotlin.plugin.compose")
    id ("org.jetbrains.kotlin.plugin.parcelize")
    id ("com.google.gms.google-services")
    //id ("com.google.firebase.crashlytics")
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_21)
    }
}

android {
    namespace = "com.weartools.weekdayutccomp"
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.weartools.weekdayutccomp"
        minSdk = 27
        targetSdk = 37
        versionCode = 10000417
        versionName = "4.1.7"

        versionNameSuffix = "-wear"
        versionCode = 20000 + (versionCode ?: 0)
    }
    bundle {
        language {
            enableSplit = false // TO HAVE ALL LANGUAGES AVAILABLE
        }
        androidResources { // <-- Add this block
            localeFilters.addAll(listOf("en","cs","de","el","es","fr","it","pl","pt","ro","ru","sk","sv","tr","uk","zh","zh-rTW"))
        }
    }

    signingConfigs {
        create("release") {
            val keystoreFilePath = System.getenv("KEYSTORE_FILE_PATH")
            if (!keystoreFilePath.isNullOrEmpty()) {
                storeFile = file(keystoreFilePath)
                storePassword = System.getenv("KEYSTORE_PASSWORD")
                keyAlias = System.getenv("KEY_ALIAS")
                keyPassword = System.getenv("KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        val placesApiKey: String = run {
            val envKey = System.getenv("PLACES_API_KEY")
            if (!envKey.isNullOrEmpty()) {
                if (envKey.startsWith("\"") && envKey.endsWith("\"")) envKey else "\"$envKey\""
            } else {
                val apisFile = rootProject.file("../APIs/apis.properties")
                if (apisFile.exists()) {
                    val apis = Properties()
                    FileInputStream(apisFile).use { apis.load(it) }
                    val propKey = apis.getProperty("PLACES_API_KEY") ?: ""
                    val cleanKey = propKey.replace("\\\"", "").replace("\"", "")
                    "\"$cleanKey\""
                } else {
                    "\"\""
                }
            }
        }

        release {
            isMinifyEnabled = true
            isShrinkResources = true
            buildConfigField(type ="String", name = "PLACES_API_KEY", value = placesApiKey)
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")

            val keystoreFilePath = System.getenv("KEYSTORE_FILE_PATH")
            if (!keystoreFilePath.isNullOrEmpty()) {
                val keystoreFile = file(keystoreFilePath)
                if (keystoreFile.exists()) {
                    signingConfig = signingConfigs.getByName("release")
                }
            }
        }
        getByName("debug")  {
            isMinifyEnabled = false
            //noinspection NotShrinkingResources
            isShrinkResources = false
            proguardFiles(getDefaultProguardFile(name = "proguard-android-optimize.txt"), "proguard-rules.pro")
            buildConfigField(type ="String", name = "PLACES_API_KEY", value = placesApiKey)
            signingConfig = signingConfigs.getByName("debug")
            isDebuggable = true
        }
    }
    testBuildType = "debug"

    buildFeatures {
        viewBinding = true
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

}

dependencies {
    val composeBom = platform ("androidx.compose:compose-bom:2026.12.00")

    // Wear OS
    implementation ("com.google.android.gms:play-services-wearable:20.0.1")
    implementation ("androidx.wear.watchface:watchface-complications-data-source-ktx:1.3.0")
    implementation ("androidx.wear:wear:1.4.0")
    implementation ("androidx.wear:wear-remote-interactions:1.2.0")
    implementation ("org.jetbrains.kotlinx:kotlinx-coroutines-guava:1.11.0")

    // General compose dependencies
    implementation (composeBom)
    implementation ("androidx.activity:activity-compose:1.13.0")
    implementation ("androidx.compose.ui:ui:1.12.1")
    implementation ("androidx.compose.ui:ui-tooling-preview:1.12.1")
    implementation ("androidx.compose.material:material-icons-extended:1.7.8")

    // Compose for Wear OS dependencies
    implementation ("androidx.core:core-ktx:1.19.1")
    implementation ("androidx.wear.compose:compose-material3:1.7.2")
    implementation ("androidx.wear.compose:compose-navigation:1.7.2")

    // Mobile
    implementation("androidx.compose.material3:material3:1.5.0")

    // Foundation is additive, so you can use the mobile version in your Wear OS app.
    implementation ("androidx.wear.compose:compose-foundation:1.7.2")

    // Wear OS preview annotations
    implementation ("androidx.wear.compose:compose-ui-tooling:1.7.2")

    // Permissions
    implementation ("com.google.accompanist:accompanist-permissions:0.37.3")

    // Location
    implementation ("com.google.android.gms:play-services-location:21.4.0")

    // Used for WorkManager
    implementation ("androidx.work:work-runtime-ktx:2.12.0")

    // Moon Phase Helper
    implementation ("org.shredzone.commons:commons-suncalc:3.11")

    // Chinese Lunar Calendar Helper
    implementation ("cn.6tail:tyme4j:1.5.6")

    // Testing
    testImplementation ("junit:junit:4.13.2")
    androidTestImplementation ("androidx.compose.ui:ui-test-junit4:1.12.1")
    debugImplementation ("androidx.compose.ui:ui-tooling:1.12.1")
    debugImplementation ("androidx.compose.ui:ui-test-manifest:1.12.1")

    // DataStore
    implementation ("androidx.datastore:datastore:1.2.1")

    // Locale
    implementation ("androidx.appcompat:appcompat:1.8.0")

    // Input
    implementation ("androidx.wear:wear-input:1.2.0")

    // Splash Screen
    implementation ("androidx.core:core-splashscreen:1.2.0")

    // Serialization
    implementation ("org.jetbrains.kotlinx:kotlinx-serialization-json:1.11.0")

    // Hilt
    implementation ("androidx.hilt:hilt-navigation-compose:1.4.0")
    implementation ("com.google.dagger:hilt-android:2.61")
    ksp ("com.google.dagger:hilt-compiler:2.61")

    // Google Places
    implementation ("com.google.android.libraries.places:places:6.0.2") // 4.2.0 and later causing some issues, use 4.1.0!

    // Firebase
    //implementation (platform("com.google.firebase:firebase-bom:34.13.0"))
    //implementation ("com.google.firebase:firebase-crashlytics")

    // Protolayout
    implementation("androidx.wear.protolayout:protolayout-expression:1.4.2")
    implementation("androidx.wear.protolayout:protolayout:1.4.2")
}


