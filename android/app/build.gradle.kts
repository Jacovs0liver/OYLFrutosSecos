plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.kapt)
}
android {
    namespace = "cl.oyl.frutossecos"
    compileSdk = 36
    defaultConfig {
        applicationId = "cl.oyl.frutossecos.revision"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions { jvmTarget = "11" }
    buildFeatures { compose = true }
    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
}
kapt { correctErrorTypes = true }
dependencies {
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    testImplementation("io.kotest:kotest-assertions-core:5.9.1")
    testImplementation("io.mockk:mockk:1.14.5")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.10.2")
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons.core)
    implementation(libs.androidx.room.runtime)
    kapt(libs.androidx.room.compiler)
    implementation(libs.osmdroid.android)
    implementation(libs.play.services.code.scanner)
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    testImplementation(libs.junit)
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test:core:1.6.1")
    androidTestImplementation("androidx.test:runner:1.6.2")
}

dependencies {
    implementation("com.google.firebase:firebase-messaging:24.1.2")
    testImplementation("org.robolectric:robolectric:4.15.1")
    testImplementation("com.squareup.okhttp3:mockwebserver:3.14.9")
    testImplementation("androidx.test:core:1.6.1")
}

android.buildTypes.getByName("debug") {
    enableUnitTestCoverage = true
    enableAndroidTestCoverage = true
}

// La configuración pública del cliente se toma del proyecto Firebase del estudiante.
val firebaseJson = file("google-services.json")
if (firebaseJson.exists()) {
    val configuracion = groovy.json.JsonSlurper().parse(firebaseJson) as Map<*, *>
    val proyecto = configuracion["project_info"] as Map<*, *>
    val clientes = configuracion["client"] as List<*>
    val cliente = clientes.map { it as Map<*, *> }.first {
        val info = it["client_info"] as Map<*, *>
        (info["android_client_info"] as Map<*, *>)["package_name"] == android.defaultConfig.applicationId
    }
    val info = cliente["client_info"] as Map<*, *>
    val apiKey = (cliente["api_key"] as List<*>).first() as Map<*, *>
    android.defaultConfig {
        resValue("string", "google_app_id", info["mobilesdk_app_id"].toString())
        resValue("string", "gcm_defaultSenderId", proyecto["project_number"].toString())
        resValue("string", "project_id", proyecto["project_id"].toString())
        resValue("string", "google_api_key", apiKey["current_key"].toString())
    }
}

android.testOptions.unitTests.isIncludeAndroidResources = true
tasks.withType<Test>().configureEach {
    // Robolectric descarga su imagen de pruebas usando las propiedades de red del entorno.
    listOf("http.proxyHost","http.proxyPort","https.proxyHost","https.proxyPort",
        "http.nonProxyHosts","javax.net.ssl.trustStore").forEach { nombre ->
        System.getProperty(nombre)?.let { systemProperty(nombre, it) }
    }
    systemProperty("robolectric.dependency.repo.url", "https://repo.maven.apache.org/maven2")
}

val archivoFirma = System.getenv("OYL_ALMACEN")
if (!archivoFirma.isNullOrBlank()) {
    android.signingConfigs.create("revision") {
        storeFile = file(archivoFirma)
        storePassword = System.getenv("OYL_CLAVE_FIRMA")
        keyAlias = "oyl-revision"
        keyPassword = storePassword
    }
    android.buildTypes.getByName("release").signingConfig = android.signingConfigs.getByName("revision")
}
