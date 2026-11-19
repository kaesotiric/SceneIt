import java.util.Properties
plugins {
    alias(libs.plugins.android.application)
}

// Load the .env file from project root
val env = Properties()
val envFile = rootProject.file(".env")

if (envFile.exists()) {
    envFile.inputStream().use {
        env.load(it)
    }
}

android {
    namespace = "com.example.sceneit"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.sceneit"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // Well use this BuildConfig which containsthe TMDB token
        buildConfigField(
            "String",
            "TMDB_READ_TOKEN",
            "\"${env.getProperty("TMDB_READ_TOKEN", "")}\""
        )
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        buildConfig = true
    }

    buildTypes {
        debug {
            enableUnitTestCoverage = true
        }
    }

    //Added specifically for Robolectric
    testOptions {
        unitTests {
            isIncludeAndroidResources = true
        }
        unitTests.all {
            it.jvmArgs("-noverify") //Needed to run with coverage because of Robolectric (Known bug)
        }
    }
}

dependencies {
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.core)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.junit)
    implementation(libs.material)
    implementation(libs.sqlite.jdbc)
    implementation("uk.co.conoregan:themoviedbapi:3.1.0") //Adds the API as a dependency to our project
    implementation(libs.androidx.recyclerview) //horizontal movie rows. Recycles movie cells that slides of the edge.
    implementation(libs.glide) // downloads and catches movies posters from tmdb urls
    testImplementation(libs.junit)
    testImplementation(libs.mockito.core)
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.14.1") //Needed to test Context in real DB
    testImplementation("androidx.test:core:1.6.1")
}