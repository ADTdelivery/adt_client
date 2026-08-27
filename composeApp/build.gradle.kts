import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.kotlinxSerialization)
    alias(libs.plugins.googleGmsGoogleServices)
}

kotlin {
    androidTarget {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_11)
        }
    }
    
    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "ComposeApp"
            isStatic = true
        }
    }
    
    sourceSets {
        androidMain.dependencies {
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.androidx.activity.compose)
            implementation(libs.ktor.client.okhttp)
            implementation(libs.okhttp.logging.interceptor)
            implementation(libs.koin.android)
            implementation(libs.firebase.messaging)
            // Vista "Mapa" del feed de reportes de incidentes — Android únicamente
            // (ver comentario en gradle/libs.versions.toml y en
            // IncidentReportListScreen.kt para el porqué de no meter esto en iOS).
            implementation(libs.play.services.maps)
            implementation(libs.maps.compose)
            // Miniaturas de video en la evidencia de reportes — ver
            // core/media/VideoFrameDecoderRegistration.kt.
            implementation(libs.coil.video)
            // Cámara en vivo de "Capturar evidencia" — Android únicamente
            // (ver comentario en gradle/libs.versions.toml), mismo motivo que
            // el mapa interactivo de arriba.
            implementation(libs.androidx.camera.core)
            implementation(libs.androidx.camera.camera2)
            implementation(libs.androidx.camera.lifecycle)
            implementation(libs.androidx.camera.view)
            implementation(libs.androidx.camera.video)
            // Módulo :sell (app "adt_sell" migrada) — Android nativo puro,
            // sin equivalente iOS. Se abre desde el login vía
            // AndroidPlatformActions.openSellApp(). Ver memoria
            // "adt_sell_integration".
            implementation(project(":sell"))
        }
        iosMain.dependencies {
            implementation(libs.ktor.client.darwin)
        }
        commonMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)

            // Ktor
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.content.negotiation)
            implementation(libs.ktor.serialization.kotlinx.json)
            implementation(libs.ktor.client.logging)
            implementation(libs.ktor.client.websockets)

            // Koin
            implementation(libs.koin.core)
            implementation(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)

            // Kotlinx
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.kotlinx.datetime)

            // Navigation
            implementation(libs.navigation.compose)

            // Settings (token storage)
            implementation(libs.multiplatform.settings)
            implementation(libs.multiplatform.settings.no.arg)

            // Coil (Async Image Loading)
            implementation(libs.coil.compose)
            implementation(libs.coil.network.ktor)

            // Compottie (Lottie multiplataforma) — animación de pantalla
            // completa mientras se envía un reporte de incidente.
            implementation(libs.compottie)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.ktor.client.mock)
            implementation(libs.multiplatform.settings.test)
        }
    }
}

android {
    namespace = "com.adt.adtclient"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "com.adt.adtclient"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 14
        versionName = "1.0.14"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    buildTypes {
        getByName("debug") {
            buildConfigField("String", "BASE_URL", "\"https://dev-api.mototaxis.com/\"")
            buildConfigField("String", "ENV", "\"DEV\"")
            // Reportes de incidentes (app-logica-movil-kmp.md secc. 2): valor real
            // a inyectar por CI vía -Papp.api.key.dev, nunca commiteado en claro.
            // No consumido todavía por NetworkConstants (que hoy hardcodea el valor
            // como el resto de las constantes de esta clase, ver MOBILE_APP_API_KEY_DEV) —
            // este campo queda listo para cuando se quiera leer desde BuildConfig.
            buildConfigField("String", "APP_API_KEY", "\"${project.findProperty("app.api.key.dev") ?: "changeme-mobile-api-key"}\"")
            applicationIdSuffix = ".dev"
            versionNameSuffix = "-DEV"
            isDebuggable = true
            // Key de Google Maps del build de dev (com.adt.adtclient.dev) — la
            // misma que ya estaba hardcodeada en AndroidManifest.xml, ahora
            // inyectada por manifestPlaceholder para poder tener una distinta
            // en release (ver esa buildType, más abajo).
            manifestPlaceholders["mapsApiKey"] = "AIzaSyAUS_qVNz_nYYSGZTLUffSTlUaL21tfeSc"
        }
        getByName("release") {
            buildConfigField("String", "BASE_URL", "\"https://api.mototaxis.com/\"")
            buildConfigField("String", "ENV", "\"RELEASE\"")
            buildConfigField("String", "APP_API_KEY", "\"${project.findProperty("app.api.key.release") ?: "changeme-mobile-api-key"}\"")
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("debug")
            // ⚠️ 2026-08-26: placeholder — reemplazar a mano por la API key real
            // de Google Maps para release (paquete "com.adt.adtclient", sin
            // sufijo .dev — necesita su propia key en Google Cloud Console
            // restringida a ese paquete + la huella SHA-1 que firme este build).
            manifestPlaceholders["mapsApiKey"] = "AIzaSyAgniec-ORMYyi7rJJMVUfpy1mB-zVDCK4"
        }
    }
    buildFeatures {
        buildConfig = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.firebase.inappmessaging.display)
    debugImplementation(libs.compose.uiTooling)
}

