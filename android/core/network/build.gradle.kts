import java.util.Properties

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt.android)
}

val localProperties = providers.fileContents(rootProject.layout.projectDirectory.file("local.properties"))
    .asText.map { contents ->
        Properties().apply { contents.reader().use { load(it) } }
    }

fun endpointField(key: String): String {
    val url = localProperties.get().getProperty(key).orEmpty().trim().removeSurrounding("\"").trim()
    require(url.isNotBlank()) { "Isi $key di local.properties Serakarsa" }
    return "\"${url.trimEnd('/')}/\""
}

android {
    namespace = "com.teknohole.serakarsa.core.network"
    compileSdk {
        version = release(37)
    }

    buildFeatures {
        buildConfig = true
    }

    defaultConfig {
        minSdk = 28
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    buildTypes {
//        debug {
//            buildConfigField("String", "BASE_URL", endpointField("API_BASE_URL_STG"))
//        }
        debug {
            buildConfigField("String", "BASE_URL", endpointField("API_BASE_URL"))
        }
        release {
            buildConfigField("String", "BASE_URL", endpointField("API_BASE_URL"))
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

}

dependencies {
    implementation(project(":core:datastore"))



    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)

//    network dependencies
    implementation(libs.okhttp)
    implementation(libs.okhttp.sse) // Sesuaikan versinya
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.logging.interceptor)
    implementation(libs.javax.inject)


    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
}