plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "io.github.ardakazanci.materialmotion.sample"
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "io.github.ardakazanci.materialmotion.sample"
        minSdk = 28
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            optimization {
                enable = true
            }
        }
    }

    buildFeatures {
        compose = true
    }

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
        }
    }
}

// Run with -PrecordReadme to write the README recordings to docs/media.
val recordReadme = providers.gradleProperty("recordReadme").isPresent
val mediaDirectory = rootProject.layout.projectDirectory.dir("docs/media").asFile.path

tasks.withType<Test>().configureEach {
    if (recordReadme) {
        systemProperty("recordings.directory", mediaDirectory)
        outputs.upToDateWhen { false }
        outputs.cacheIf { false }
    }
}

dependencies {
    implementation(projects.motion)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    debugImplementation(libs.androidx.compose.ui.tooling)

    debugImplementation(libs.androidx.compose.ui.test.manifest)
    testImplementation(libs.androidx.compose.ui.test.junit4)
    testImplementation(libs.junit)
    testImplementation(libs.robolectric)

    constraints {
        libs.bundles.patched.build.tools.get().forEach {
            "androidLintTool"(it)
        }
    }
}
