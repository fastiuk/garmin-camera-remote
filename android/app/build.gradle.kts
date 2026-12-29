import java.util.Properties

plugins {
    id("com.android.application")
}

// Where the signing key is: storeFile, storePassword, keyAlias and keyPassword. The file stays
// outside the repository; without it the release build is not signed.
val signing = Properties().apply {
    System.getenv("SIGNING_PROPERTIES")?.let { file(it).inputStream().use(::load) }
}

android {
    namespace = "io.github.fastiuk.spusk"
    compileSdk = 36

    defaultConfig {
        applicationId = "io.github.fastiuk.spusk"
        minSdk = 33
        targetSdk = 36
        versionCode = 10
        versionName = "1.0.0"
    }

    buildFeatures {
        buildConfig = true
    }

    signingConfigs {
        if (!signing.isEmpty) create("release") {
            storeFile = file(signing.getProperty("storeFile"))
            storePassword = signing.getProperty("storePassword")
            keyAlias = signing.getProperty("keyAlias")
            keyPassword = signing.getProperty("keyPassword")
        }
    }

    buildTypes {
        // Garmin wants different ids for the public and the beta watch app, see watch/build.sh.
        release {
            buildConfigField("String", "WATCH_APP_ID", "\"dc30df637b1a4fcd94587127e1d75809\"")
            signingConfig = signingConfigs.findByName("release")
        }
        debug {
            buildConfigField("String", "WATCH_APP_ID", "\"3b749d3f306a4da19e7cd288c260286a\"")
        }
    }
}

dependencies {
    // Garmin's own library: the only way to get messages from the watch.
    implementation("com.garmin.connectiq:ciq-companion-app-sdk:2.4.0@aar")
    testImplementation("junit:junit:4.13.2")
}
