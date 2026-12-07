import java.util.Properties
import java.io.FileInputStream

val localProperties = Properties()
val localPropertiesFile = rootProject.file("local.properties")
if (localPropertiesFile.exists()) {
    localProperties.load(FileInputStream(localPropertiesFile))
}

plugins {
    alias(libs.plugins.android.application)
    id("com.google.gms.google-services")
    id("com.google.firebase.crashlytics")
}

android {
    namespace = "com.trabajopractico.casatortas"
    compileSdk {
        version = release(36) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.trabajopractico.casatortas"
        minSdk = 33
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        manifestPlaceholders["MAPS_API_KEY"] = localProperties.getProperty("MAPS_API_KEY") ?: ""
        // Sin clave, Google Maps muestra un mapa gris: la app lo detecta y muestra un aviso tocable
        buildConfigField("boolean", "HAY_CLAVE_MAPS",
            (!localProperties.getProperty("MAPS_API_KEY").isNullOrBlank()).toString())
    }

    // Firma de release: los datos viven en keystore.properties (NO se sube a git)
    val keystorePropsFile = rootProject.file("keystore.properties")
    val keystoreProps = Properties()
    if (keystorePropsFile.exists()) keystoreProps.load(FileInputStream(keystorePropsFile))

    signingConfigs {
        if (keystorePropsFile.exists()) {
            create("release") {
                storeFile = file(keystoreProps.getProperty("storeFile"))
                storePassword = keystoreProps.getProperty("storePassword")
                keyAlias = keystoreProps.getProperty("keyAlias")
                keyPassword = keystoreProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        debug {
            // Debug: servidor local (IP de la PC en la red WiFi), HTTP permitido
            buildConfigField("String", "API_BASE_URL",
                "\"${localProperties.getProperty("API_URL_DEBUG") ?: "http://192.168.0.105:5169/"}\"")
            manifestPlaceholders["usesCleartext"] = "true"
        }
        release {
            // Release: servidor publicado (MonsterASP), solo HTTPS
            buildConfigField("String", "API_BASE_URL",
                "\"${localProperties.getProperty("API_URL_RELEASE") ?: "https://COMPLETAR.runasp.net/"}\"")
            manifestPlaceholders["usesCleartext"] = "false"
            if (keystorePropsFile.exists()) signingConfig = signingConfigs.getByName("release")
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
        buildConfig = true
    }
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.recyclerview)
    implementation("androidx.viewpager2:viewpager2:1.1.0")
    implementation(libs.constraintlayout)
    implementation(libs.lifecycle.livedata.ktx)
    implementation(libs.lifecycle.viewmodel.ktx)
    implementation(libs.navigation.fragment)
    implementation(libs.navigation.ui)
    implementation(libs.retrofit)
    implementation(libs.converter.gson)
    implementation(libs.play.services.maps)
    implementation(libs.legacy.support.v4)
    implementation(libs.fragment.ktx)
    implementation(libs.glide)

    // Ingreso con huella (BiometricPrompt)
    implementation("androidx.biometric:biometric:1.1.0")

    // Firebase (BoM maneja las versiones)
    implementation(platform("com.google.firebase:firebase-bom:34.14.1"))
    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.firebase:firebase-crashlytics")
    implementation("com.google.firebase:firebase-analytics")
    implementation("com.google.firebase:firebase-messaging")

    // Login con Google (Credential Manager + Google Identity)
    implementation("androidx.credentials:credentials:1.3.0")
    implementation("androidx.credentials:credentials-play-services-auth:1.3.0")
    implementation("com.google.android.libraries.identity.googleid:googleid:1.1.1")

    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}
