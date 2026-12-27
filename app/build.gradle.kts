plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.callbackdev.chiaro"
    // 37.2: Android 17's second minor platform, the newest stable one (10 dic 2026). The
    // Compose of the day asks for 37.1 at least. A target has no minor.
    compileSdk {
        version = release(37) { minorApiLevel = 2 }
    }

    defaultConfig {
        applicationId = "com.callbackdev.chiaro"
        // 33 (Android 13): the system per-app language picker the IT/EN split needs,
        // one runtime path for POST_NOTIFICATIONS, themed icons, full java.time.
        // Same floor as the rest of the series, for the same reasons.
        minSdk = 33
        targetSdk = 37
        versionCode = 4
        versionName = "2.1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        // Shared debug keystore, committed on purpose (see CLAUDE.md): debug builds
        // from CI and from any machine carry one signature and can update an install.
        getByName("debug") {
            storeFile = rootProject.file("keystore/debug.keystore")
            storePassword = "android"
            keyAlias = "chiaro-debug"
            keyPassword = "android"
        }

        // Real release key. The keystore lives OUTSIDE the repo; the four properties
        // come from ~/.gradle/gradle.properties locally and from ORG_GRADLE_PROJECT_*
        // env vars (GitHub Secrets) in the release workflow. Created only when fully
        // configured, so a clean checkout still builds.
        val releaseStore = findProperty("CHIARO_KEYSTORE") as String?
        val releaseStorePassword = findProperty("CHIARO_KEYSTORE_PASSWORD") as String?
        val releaseKeyAlias = findProperty("CHIARO_KEY_ALIAS") as String?
        val releaseKeyPassword = findProperty("CHIARO_KEY_PASSWORD") as String?
        if (!releaseStore.isNullOrBlank() && !releaseStorePassword.isNullOrBlank() &&
            !releaseKeyAlias.isNullOrBlank() && !releaseKeyPassword.isNullOrBlank()
        ) {
            create("release") {
                storeFile = file(releaseStore)
                storePassword = releaseStorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
    }

    buildTypes {
        debug {
            signingConfig = signingConfigs.getByName("debug")
            // Different app id, so the dev build installs side by side with the
            // release-signed one instead of being uninstallable over it.
            applicationIdSuffix = ".debug"
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            // The real key wins whenever configured. Otherwise -PsignReleaseWithDebugKey
            // signs the minified build with the debug key so it can be smoke-tested
            // (R8 breakage shows up nowhere else). Opt-in, so an unconfigured checkout
            // can never produce an installable release by accident.
            signingConfig = signingConfigs.findByName("release")
                ?: signingConfigs.getByName("debug")
                    .takeIf { project.hasProperty("signReleaseWithDebugKey") }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        // The Application reads VERSION_NAME for the User-Agent it hands the data
        // layer; AGP does not generate BuildConfig unless asked.
        buildConfig = true
    }

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
        }
    }

    sourceSets {
        getByName("main") { java.directories.add("src/main/kotlin") }
        getByName("test") { java.directories.add("src/test/kotlin") }
    }
}

// Kotlin's bytecode at Java's level. AGP compiles Kotlin itself since 9 (10 dic 2026), so the
// level is set on its compile tasks: there is no kotlin-android plugin whose block would take it.
tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinJvmCompile>().configureEach {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

// The README's screenshots (docs/screenshots) are drawn by the `ReadmeScreenshots` tests
// from a recorded Milan (`tools/record_readme_data.py`), and only on request:
// `./gradlew :app:testDebugUnitTest --tests "*ReadmeScreenshots" -PupdateScreenshots`.
// Without the property those tests are skipped, so an ordinary run (CI's included) never
// rewrites a committed image (25 set 2026).
if (providers.gradleProperty("updateScreenshots").isPresent) {
    val screenshots = rootProject.layout.projectDirectory.dir("docs/screenshots").asFile.absolutePath
    tasks.withType<Test>().configureEach {
        systemProperty("chiaro.readmeScreenshots", screenshots)
        outputs.upToDateWhen { false }
    }
}

// `NotificationFitRenderTest` runs in a JVM of its own (10 dic 2026). CI's debug tests died
// nine times between 29 ott and 9 dic 2026 with a crash in native code (SIGSEGV in libc, exit
// 134, no test failed; a re-run of the same commit was green). Never the release tests, which
// do not have this class, and in the three runs whose reports were read the JVM died right
// after it had finished: 4 runs in 284 until 5 dic, 5 in 56 from 6 dic, when the class took
// the tablet widths. The cause is not known yet (the workflow now keeps the JVM's crash
// report). Apart, a crash costs this one class and not the suite, and the suite's other
// classes no longer share a JVM with what it leaves behind.
//
// `./gradlew test` runs it with the rest; by itself it is `:app:testDebugRenderUnitTest`, and
// `:app:testDebugUnitTest --tests` no longer finds it.
val renderTest = "com.callbackdev.chiaro.notifications.NotificationFitRenderTest"
tasks.withType<Test>().configureEach {
    if (name == "testDebugUnitTest") filter { excludeTestsMatching(renderTest) }
}
val renderTests = tasks.register<Test>("testDebugRenderUnitTest") {
    group = "verification"
    description = "Runs NotificationFitRenderTest in a JVM of its own."
    // The debug unit tests' own classes, classpath and inputs (the merged resources and the
    // manifest Robolectric reads), so that what builds them builds this one's too.
    val suite = tasks.named<Test>("testDebugUnitTest").get()
    testClassesDirs = suite.testClassesDirs
    classpath = suite.classpath
    inputs.files(suite.inputs.files)
    // Where every test task of the build writes: said here, since this one is not the plugin's.
    binaryResultsDirectory.set(layout.buildDirectory.dir("test-results/testDebugRenderUnitTest/binary"))
    reports.junitXml.outputLocation.set(layout.buildDirectory.dir("test-results/testDebugRenderUnitTest"))
    reports.html.outputLocation.set(layout.buildDirectory.dir("reports/tests/testDebugRenderUnitTest"))
    filter { includeTestsMatching(renderTest) }
    mustRunAfter(suite)
}
tasks.matching { it.name == "test" }.configureEach { dependsOn(renderTests) }

dependencies {
    implementation(project(":core:data"))
    implementation(project(":core:sync"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.core)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.androidx.work.runtime)
    implementation(libs.androidx.glance.appwidget)
    implementation(libs.androidx.glance.material3)
    debugImplementation(libs.androidx.compose.ui.tooling)

    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.androidx.compose.ui.test.junit4)
    // SkyAlarmSchedulerTest builds the stores it overrides on temp files: the data
    // layer's own libraries, test-only here (they reach main code through :core:data).
    testImplementation(libs.androidx.datastore.preferences)
    testImplementation(libs.kotlinx.serialization.json)
    // The README's rain scene hands its radar image to the app's own reader (`MilanRecording`).
    testImplementation(libs.okhttp)
    // AlertsViewModelTest reads «last fired» off a real history: the in-memory database the
    // data layer's own tests build, test-only here for the same reason.
    testImplementation(libs.androidx.room.runtime)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
