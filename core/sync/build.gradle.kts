// Android library: the single periodic background job shared by sync, alerts, rules
// and sky observation (Fase 6, VISION §7.1). The notifiers it calls are TEXT and
// text is presentation, so they live in :app behind [SyncNotifiers] — this module
// decides WHEN to speak, never what to say.
plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.callbackdev.chiaro.core.sync"
    // 37.2: Android 17's second minor platform, the newest stable one (10 dic 2026). The
    // Compose of the day asks for 37.1 at least. A target has no minor.
    compileSdk {
        version = release(37) { minorApiLevel = 2 }
    }

    defaultConfig {
        minSdk = 33
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
        }
    }

    sourceSets {
        getByName("main") { java.directories.add("src/main/kotlin") }
        getByName("test") {
            java.directories.add("src/test/kotlin")
            // The recorded Open-Meteo answers of :core:data's tests (15.11, 29 Oct 2026): the
            // worker reads two places' forecasts, and a forecast is a real response or nothing.
            resources.directories.add("../data/src/test/resources")
        }
    }
}

// Kotlin's bytecode at Java's level. AGP compiles Kotlin itself since 9 (10 dic 2026), so the
// level is set on its compile tasks: there is no kotlin-android plugin whose block would take it.
tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinJvmCompile>().configureEach {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    api(project(":core:data"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.work.runtime)

    testImplementation(libs.junit)
    // WeatherSyncWorkerTest (9 set 2026, ported from the earlier app): the worker runs on
    // Robolectric against the real repository pointed at an unreachable host, so the
    // test builds that repository itself — the data layer's libraries, test-only here.
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.junit)
    testImplementation(libs.androidx.work.testing)
    testImplementation(libs.androidx.datastore.preferences)
    testImplementation(libs.androidx.room.runtime)
    testImplementation(libs.kotlinx.serialization.json)
    testImplementation(libs.retrofit)
    testImplementation(libs.retrofit.converter.kotlinx.serialization)
    testImplementation(libs.okhttp)
}
