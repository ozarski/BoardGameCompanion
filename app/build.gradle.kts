import com.ozarski.boardgamecompanion.gradle.GenerateIconSetsTask

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.hilt)
    alias(libs.plugins.ksp)
    alias(libs.plugins.room)
}

val generatedIconsDir = layout.buildDirectory.dir("generated/iconSets")

val generateIconSets = tasks.register<GenerateIconSetsTask>("generateIconSets") {
    description = "Generates the CuratedIcons and AllIcons catalogs from imported drawables"
    catalogFile.set(rootProject.layout.projectDirectory.file("tools/game-icons/catalog.json"))
    allManifestFile.set(rootProject.layout.projectDirectory.file("tools/game-icons/all-icons.tsv"))
    drawableFiles.from(fileTree("src/main/res/drawable") { include("ic_game_*.xml") })
    generatedPackage.set("com.ozarski.boardgamecompanion.ui.icons")
    outputDir.set(generatedIconsDir)
}

androidComponents {
    onVariants { variant ->
        variant.sources.kotlin?.addGeneratedSourceDirectory(
            generateIconSets,
            GenerateIconSetsTask::outputDir
        )
    }
}

android {
    namespace = "com.ozarski.boardgamecompanion"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.ozarski.boardgamecompanion"
        minSdk = 29
        targetSdk = 37
        versionCode = 2
        versionName = "beta-0.2"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("debug")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
}

room {
    schemaDirectory("$projectDir/schemas")
}

dependencies {
    implementation(libs.androidx.compose.animation)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    // build.gradle.kts
    implementation(libs.colorpicker.material3)

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.hilt.navigation.compose)
    implementation(libs.lifecycle.runtime.compose)
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)
}
