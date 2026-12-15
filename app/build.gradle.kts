plugins {
    id("com.android.application") version "8.13.2"
    id("org.jetbrains.kotlin.android") version "2.2.21"
    id("org.jetbrains.kotlin.plugin.compose") version "2.2.21"
}

android {
    namespace = "app.pingvox"
    compileSdk = 36
    buildFeatures { compose = true }
    buildTypes {
        named("debug") { applicationIdSuffix = ".dev" }
        create("composePreview") {
            initWith(getByName("debug"))
            applicationIdSuffix = ".compose"
            matchingFallbacks += listOf("debug")
        }
    }

    defaultConfig {
        applicationId = "app.pingvox"
        minSdk = 33
        targetSdk = 36
        versionCode = 30
        versionName = "0.0.7"
    }

    // Use the existing source tree until the build migration is verified.
    sourceSets.named("main") {
        manifest.srcFile(rootProject.file("AndroidManifest.xml"))
        java.srcDir(rootProject.file("src"))
        res.srcDir(rootProject.file("res"))
    }
    sourceSets.named("test") { java.srcDir(rootProject.file("tests")) }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) }
}

dependencies {
    implementation("androidx.compose.material3:material3:1.4.0")
    testImplementation("junit:junit:4.13.2")
}
