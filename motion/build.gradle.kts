plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.metalava)
    alias(libs.plugins.maven.publish)
}

android {
    namespace = "io.github.ardakazanci.materialmotion"
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        minSdk = 24
    }

    buildFeatures {
        compose = true
    }

    lint {
        warningsAsErrors = true
        disable += listOf("AndroidGradlePluginVersion", "GradleDependency", "NewerVersionAvailable")
    }

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
        }
    }
}

kotlin {
    explicitApi()
}

metalava {
    filename = "api/api.txt"
}

// The Metalava plugin adds its configuration late, so it can't be named in the dependencies block.
configurations.matching { it.name == "androidLintTool" || it.name == "metalava" }.configureEach {
    libs.bundles.patched.build.tools.get().forEach {
        dependencyConstraints.add(project.dependencies.constraints.create(it))
    }
}

dependencies {
    api(platform(libs.androidx.compose.bom))
    api(libs.androidx.compose.animation)
    implementation(libs.androidx.compose.material3)

    debugImplementation(libs.androidx.compose.ui.test.manifest)
    testImplementation(libs.androidx.compose.ui.test.junit4)
    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
}
