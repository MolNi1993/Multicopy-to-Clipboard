import java.util.Properties
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

// ---------------------------------------------------------------------------
// Optional local files (never committed, see .gitignore):
//
//   signing/github.properties   -> release signing key of the "github" edition
//   private-flavor.properties   -> adds a second edition ("privat") with its own
//                                  name, application id suffix and start language
//   signing/private.properties  -> release signing key of the "privat" edition
//
// Without these files the project builds the "github" edition only and its
// release APK stays unsigned.
// ---------------------------------------------------------------------------
fun loadProps(path: String): Properties? {
    val file = rootProject.file(path)
    if (!file.isFile) return null
    return Properties().apply { file.reader(Charsets.UTF_8).use { load(it) } }
}

val privateFlavor = loadProps("private-flavor.properties")
val githubSigning = loadProps("signing/github.properties")
val privateSigning = loadProps("signing/private.properties")

android {
    namespace = "app.multiclipboard"
    compileSdk = 36
    buildToolsVersion = "36.0.0"

    defaultConfig {
        applicationId = "app.multiclipboard"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
    }

    androidResources {
        localeFilters += listOf("en", "de", "zh", "hi", "es", "fr", "ar", "bn", "pt", "ru", "ur")
    }

    signingConfigs {
        fun register(name: String, props: Properties?) {
            if (props == null) return
            create(name) {
                storeFile = rootProject.file(props.getProperty("storeFile"))
                storePassword = props.getProperty("storePassword")
                keyAlias = props.getProperty("keyAlias")
                keyPassword = props.getProperty("keyPassword")
                enableV2Signing = true
                enableV3Signing = true
            }
        }
        register("github", githubSigning)
        register("privat", privateSigning)
    }

    flavorDimensions += "edition"
    productFlavors {
        create("github") {
            dimension = "edition"
            resValue("string", "app_name", "Clipboard")
            buildConfigField("String", "DEFAULT_LANGUAGE", "\"en\"")
            buildConfigField("boolean", "FIRST_RUN_LANGUAGE_PICKER", "true")
            signingConfig = signingConfigs.findByName("github")
        }
        privateFlavor?.let { props ->
            create("privat") {
                dimension = "edition"
                applicationIdSuffix = props.getProperty("applicationIdSuffix", ".privat")
                resValue("string", "app_name", props.getProperty("appName", "Clipboard"))
                buildConfigField(
                    "String",
                    "DEFAULT_LANGUAGE",
                    "\"${props.getProperty("defaultLanguage", "en")}\""
                )
                buildConfigField(
                    "boolean",
                    "FIRST_RUN_LANGUAGE_PICKER",
                    props.getProperty("firstRunLanguagePicker", "false")
                )
                signingConfig = signingConfigs.findByName("privat")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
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

    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }

    // The language is chosen inside the app, so an app bundle must keep all languages together.
    bundle {
        language {
            enableSplit = false
        }
    }

    packaging {
        resources {
            excludes += setOf("/META-INF/{AL2.0,LGPL2.1}")
        }
    }

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
            all {
                it.systemProperty("robolectric.graphicsMode", "NATIVE")
                it.systemProperty("roborazzi.test.record", "true")
                it.maxHeapSize = "2g"
            }
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2025.10.01")
    implementation(composeBom)
    implementation("androidx.core:core-ktx:1.17.0")
    implementation("androidx.activity:activity-compose:1.11.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.9.4")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.9.4")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-core")

    testImplementation(composeBom)
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.16")
    testImplementation("androidx.test:core:1.7.0")
    testImplementation("androidx.test.ext:junit:1.3.0")
    testImplementation("androidx.compose.ui:ui-test-junit4")
    testImplementation("io.github.takahirom.roborazzi:roborazzi:1.50.0")
    testImplementation("io.github.takahirom.roborazzi:roborazzi-compose:1.50.0")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
