// Módulo Android nativo (NO Kotlin Multiplatform) que aloja el código de
// adt_sell íntegro, migrado con el paquete renombrado a
// com.adt.adtclient.sell. Se mantiene su propio stack (Retrofit/Moshi/
// Compose Material "clásico", DI manual vía ServiceLocator) sin reescribirlo
// a Ktor/Koin/Compose Multiplatform — ver memoria "adt_sell_integration"
// para el porqué. Solo-Android: no forma parte del target iOS.
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.androidLibrary)
    id("org.jetbrains.kotlin.android")
    alias(libs.plugins.composeCompiler)
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_11)
    }
}

android {
    namespace = "com.adt.adtclient.sell"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        minSdk = libs.versions.android.minSdk.get().toInt()
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.17.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.10.0")
    implementation("androidx.activity:activity-compose:1.12.3")
    // Mismos artefactos org.jetbrains.compose (Compose Multiplatform) que usa
    // :composeApp, en vez del androidx compose-bom por separado: ambos
    // publican las clases de androidx.compose.* y, al convivir en el mismo
    // APK, solo sobrevive una versión mezclada en el dex final — un
    // NoSuchMethodError esperando a pasar si quedan desalineadas (ver
    // memoria "adt_sell_integration" / crash de ExposedDropdownMenuBox).
    implementation(libs.compose.runtime)
    implementation(libs.compose.foundation)
    implementation(libs.compose.ui)
    implementation(libs.compose.uiToolingPreview)
    implementation(libs.compose.material3)
    debugImplementation(libs.compose.uiTooling)

    // Material Icons Extended — 1.5.4 no trae los iconos AutoMirrored que usa
    // este módulo; antes compilaba porque el compose-bom forzaba una versión
    // más nueva por conflicto de versiones. Al quitar el bom hay que pinnear
    // una versión explícita con esos iconos.
    implementation("androidx.compose.material:material-icons-extended:1.7.8")

    // Coil for image loading
    implementation("io.coil-kt:coil-compose:2.5.0")

    // Networking — stack propio de adt_sell, independiente del Ktor del host.
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-moshi:2.9.0")
    implementation("com.squareup.okhttp3:okhttp:4.11.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.11.0")
    implementation("com.squareup.moshi:moshi:1.15.0")
    implementation("com.squareup.moshi:moshi-kotlin:1.15.0")

    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.6.2")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.6.2")
    implementation("androidx.fragment:fragment-ktx:1.6.2")
    implementation("androidx.security:security-crypto:1.1.0-alpha06")
    implementation("com.google.accompanist:accompanist-swiperefresh:0.32.0")

    // FCM: solo para el tipo FirebaseMessagingService que trae el módulo (no
    // se registra en el manifest, ver AndroidManifest.xml de este módulo);
    // el push real lo maneja el MyFirebaseMessagingService del host.
    implementation(libs.firebase.messaging)
}
