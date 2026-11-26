import java.util.Properties
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

// Single source of truth: the repository root version.txt. The names are suffixed because inside
// defaultConfig { } the receiver's own versionName/versionCode properties would shadow them.
val appVersionName = rootProject.file("version.txt").readText().trim()
// A prerelease suffix (-nightly, -beta) belongs to versionName but not to versionCode.
val versionParts = appVersionName.substringBefore('-').split(".").mapNotNull { it.toIntOrNull() }
val appVersionCode = versionParts.take(3).fold(0) { acc, part -> acc * 100 + part.coerceIn(0, 99) }

// Release signing comes from keystore.properties (local) or environment variables (CI).
val keystoreProps = Properties().apply {
    rootProject.file("keystore.properties").takeIf { it.exists() }?.inputStream()?.use { load(it) }
}
fun signingValue(key: String, env: String) = System.getenv(env) ?: keystoreProps.getProperty(key)
// Paths are relative to the repository root, not to app/, so a local keystore.properties can point
// at a keystore kept outside the module.
val storeFileResolved = signingValue("storeFile", "KEYSTORE_PATH")
    ?.let { rootProject.file(it) }
    ?.takeIf { it.exists() }
val storePasswordValue = signingValue("storePassword", "KEYSTORE_PASSWORD")
val keyAliasValue = signingValue("keyAlias", "KEY_ALIAS")
val keyPasswordValue = signingValue("keyPassword", "KEY_PASSWORD")

android {
    namespace = "com.piboh.chessbot"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.piboh.chessbot"
        minSdk = 26
        targetSdk = 35
        this.versionCode = appVersionCode
        this.versionName = appVersionName
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        if (storeFileResolved != null) {
            create("release") {
                storeFile = storeFileResolved
                storePassword = storePasswordValue
                this.keyAlias = keyAliasValue
                this.keyPassword = keyPasswordValue
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.findByName("release")
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    packaging {
        resources.excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("androidx.datastore:datastore-preferences:1.1.1")

    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.material3:material3")
    // Outlined Material Symbols for the home rows; R8 keeps only the used icons in release builds.
    implementation("androidx.compose.material:material-icons-extended")

    debugImplementation("androidx.compose.ui:ui-tooling")

    testImplementation("junit:junit:4.13.2")

    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test:runner:1.6.2")
    androidTestImplementation("androidx.test:core-ktx:1.6.1")
}
