import java.util.Base64

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.zhiwei.launcher"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.zhiwei.launcher"
        minSdk = 24
        targetSdk = 35
        versionCode = 2
        versionName = "2.0.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    // 仅当 CI 提供密钥库时启用签名；未配置的本地构建保持 unsigned
    val ksB64 = System.getenv("SIGNING_KEY_BASE64")
    if (!ksB64.isNullOrBlank()) {
        val ksFile = layout.buildDirectory.file("zhiwei-release.jks").get().asFile
        ksFile.parentFile?.mkdirs()
        ksFile.writeBytes(Base64.getDecoder().decode(ksB64))
        signingConfigs.create("release") {
            storeFile = ksFile
            storePassword = System.getenv("SIGNING_STORE_PASSWORD")
            keyAlias = System.getenv("SIGNING_KEY_ALIAS")
            keyPassword = System.getenv("SIGNING_KEY_PASSWORD")
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            if (!ksB64.isNullOrBlank()) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

// 仅在本地 ARM64（如 Proot/Termux）环境强制使用 aarch64 版 AAPT2。
// GitHub Actions 的 runner 是 x86_64，必须走默认分类器，否则会 exec format error。
val isArm64 = System.getProperty("os.arch")?.lowercase()?.let {
    it == "aarch64" || it == "arm64"
} ?: false

if (isArm64) {
    configurations.all {
        resolutionStrategy.eachDependency {
            if (requested.group == "com.android.tools.build" && requested.name == "aapt2") {
                useTarget("com.android.tools.build:aapt2:${'$'}{requested.version}:linux-aarch64")
            }
        }
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.foundation)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.ui.tooling.preview)
    testImplementation(libs.junit)
    debugImplementation(libs.androidx.ui.tooling)
}