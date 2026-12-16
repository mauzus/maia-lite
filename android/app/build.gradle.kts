import java.security.MessageDigest

plugins {
    id("com.android.application")
    // The Flutter Gradle Plugin must be applied after the Android and Kotlin Gradle plugins.
    id("dev.flutter.flutter-gradle-plugin")
}

val releaseKeystorePath = System.getenv("MOBILE_MAIA_KEYSTORE")
val releaseStorePassword = System.getenv("MOBILE_MAIA_STORE_PASSWORD")
val releaseKeyPassword = System.getenv("MOBILE_MAIA_KEY_PASSWORD")
val releaseSigningValues = listOf(
    releaseKeystorePath,
    releaseStorePassword,
    releaseKeyPassword,
)

require(releaseSigningValues.all { it == null } || releaseSigningValues.all { it != null }) {
    "Set MOBILE_MAIA_KEYSTORE, MOBILE_MAIA_STORE_PASSWORD, and " +
        "MOBILE_MAIA_KEY_PASSWORD together."
}

// 1.25.1 includes the ARM32 misaligned-read fix in graph optimization
// (microsoft/onnxruntime#27311, fixed by PR #27312). 1.24.x dies with
// SIGBUS/BUS_ADRALN inside createSession on armeabi-v7a for some models.
val maiaRuntimeVersion = "1.25.1"

// Maia size variants: one APK per model size, selected with -PmaiaModelSize=<size>
// (default 3m). The bundled asset is always assets/models/maia.onnx; the build
// copies the chosen size's model there first (tool/build_maia_variant.py), and
// verifyMaiaModel enforces the expected size + hash for the selected variant.
val maiaModelSize = (findProperty("maiaModelSize")?.toString() ?: "3m").trim().lowercase()

class MaiaVariant(
    val applicationId: String,
    val label: String,
    val modelBytes: Long,
    val modelSha256: String,
)

val maiaVariants = mapOf(
    "3m" to MaiaVariant("com.mz.maia_lite_3m", "Maia Lite 3M", 13038260L, "7b97980186ec4f91034033551d5f21b0b474ec36da162f970627bb9766293e9d"),
    "5m" to MaiaVariant("com.mz.maia_lite_5m", "Maia Lite 5M", 21346652L, "ddae2aa893b5ca7ec94d24178871f1c337d09fd72ff38abe8d76b8ecf08cb942"),
    "23m" to MaiaVariant("com.mz.maia_lite_23m", "Maia Lite 23M", 92181609L, "c85615fbaf776c38756189b645a6608c15719cef5edcb365445b7e28caef03e8"),
    "79m" to MaiaVariant("com.mz.maia_lite_79m", "Maia Lite 79M", 316034244L, "3454b03ae78baa64a87b345fdb1a457265d912caec531039b074f07eda0d8010"),
)

val maiaVariant = maiaVariants[maiaModelSize]
    ?: error("Unknown maiaModelSize '$maiaModelSize'; expected one of ${maiaVariants.keys.sorted()}")

dependencies {
    implementation("com.microsoft.onnxruntime:onnxruntime-android:$maiaRuntimeVersion")
    // AGP resolves AndroidTest consistently with the debug app. Flutter's
    // integration_test plugin also supplies AndroidX Test to that app, so both
    // APKs must select the same runner/JUnit dependencies. Keep release unchanged.
    listOf("debugImplementation", "androidTestImplementation").forEach { configuration ->
        add(configuration, "androidx.test.ext:junit:1.2.1")
        add(configuration, "androidx.test:runner:1.6.2")
    }
}

android {
    namespace = "com.dash1971.maia_chess"
    compileSdk = flutter.compileSdkVersion
    ndkVersion = flutter.ndkVersion

    buildFeatures {
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    defaultConfig {
        applicationId = maiaVariant.applicationId
        // Unflavored Stable keeps the canonical F-Droid build command.
        // The shared native transport gates experimental boards on this value.
        buildConfigField("String", "FLAVOR", "\"stable\"")
        buildConfigField("String", "MAIA_RUNTIME_VERSION", "\"$maiaRuntimeVersion\"")
        buildConfigField("String", "MAIA_MODEL_ASSET", "\"flutter_assets/assets/models/maia.onnx\"")
        buildConfigField("String", "MAIA_MODEL_FILE", "\"maia.onnx\"")
        buildConfigField("long", "MAIA_MODEL_BYTES", "${maiaVariant.modelBytes}L")
        buildConfigField("String", "MAIA_MODEL_SHA256", "\"${maiaVariant.modelSha256}\"")
        manifestPlaceholders["maiaAppLabel"] = maiaVariant.label
        // You can update the following values to match your application needs.
        // For more information, see: https://flutter.dev/to/review-gradle-config.
        // Maia Lite 3M targets small/old phones (first target: Galaxy J7,
        // 2016). Flutter raised the minimum supported Android version from 21
        // to 24 (flutter/flutter#170807) and auto-migrated this line, so J7
        // units need the official Android 7 update.
        minSdk = flutter.minSdkVersion
        targetSdk = flutter.targetSdkVersion
        // Uses the version code from pubspec.yaml. When using split APKs, 1000 * ABI_VERSION
        // is added automatically by Flutter. (https://developer.android.com/studio/build/configure-apk-splits#configure-APK-versions)
        // You can force using the value of versionCode by specifying the `-P force-version-code-ignoring-abi=true`
        // flag during build.
        versionCode = flutter.versionCode
        versionName = flutter.versionName
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        if (releaseKeystorePath != null) {
            create("mobileMaiaRelease") {
                storeFile = file(releaseKeystorePath)
                storePassword = releaseStorePassword
                keyAlias = "mobile-maia"
                keyPassword = releaseKeyPassword
            }
        }
    }

    buildTypes {
        release {
            // F-Droid can build an unsigned release when signing credentials are
            // absent. Official Mobile Maia releases provide all three variables.
            signingConfig = signingConfigs.findByName("mobileMaiaRelease")
            // Remove unused Java/Kotlin bytecode, including Flutter's dormant
            // deferred-component bridge. JNI/reflection-sensitive ONNX classes
            // remain protected by the explicit rules in proguard-rules.pro.
            isMinifyEnabled = true
            isShrinkResources = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17
    }
}

flutter {
    source = "../.."
}

// Fail before Flutter copies assets: GitHub ZIP downloads and incomplete LFS
// clones otherwise produce an installable APK with a tiny text pointer as Maia.
val verifyMaiaModel by tasks.registering {
    val model = rootProject.file("../assets/models/maia.onnx")
    val expectedBytes = maiaVariant.modelBytes
    val expectedSha256 = maiaVariant.modelSha256
    inputs.file(model)
    doLast {
        require(model.isFile && model.length() == expectedBytes) {
            "Maia model missing or wrong size for variant '$maiaModelSize'. " +
                "Copy assets/models/maia3-$maiaModelSize.onnx to assets/models/maia.onnx first."
        }
        val digest = MessageDigest.getInstance("SHA-256")
        model.inputStream().buffered().use { stream ->
            val buffer = ByteArray(1024 * 1024)
            while (true) {
                val count = stream.read(buffer)
                if (count < 0) break
                digest.update(buffer, 0, count)
            }
        }
        val sha256 = digest.digest().joinToString("") { "%02x".format(it) }
        require(sha256 == expectedSha256) {
            "Maia model SHA-256 mismatch for variant '$maiaModelSize'. Re-export the model."
        }
    }
}
tasks.matching { it.name == "preBuild" || it.name.startsWith("compileFlutterBuild") }.configureEach {
    dependsOn(verifyMaiaModel)
}
