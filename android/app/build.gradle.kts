plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.claudeapprover"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.claudeapprover"
        minSdk = 26
        targetSdk = 34
        versionCode = 12
        versionName = "1.11"
    }

    // 서명 키는 저장소에 커밋하지 않는다. 과거 공개 저장소에 있던 debug.keystore는
    // 유출로 폐기됐다(2026-10-22, PR #2). debug 빌드는 기계마다 새로 만드는 디버그 키를 쓰는
    // 테스트 전용이고, 릴리스 빌드는 저장소 밖의 비공개 키를 환경 변수로만 받는다.
    //   CLAUDE_APPROVER_KEYSTORE_FILE / CLAUDE_APPROVER_KEYSTORE_PASSWORD
    //   CLAUDE_APPROVER_KEY_ALIAS / CLAUDE_APPROVER_KEY_PASSWORD
    // 환경 변수가 없으면 release는 서명 없는 APK로 빌드된다.
    val releaseKeystoreFile = System.getenv("CLAUDE_APPROVER_KEYSTORE_FILE")
    val hasReleaseKey = !releaseKeystoreFile.isNullOrBlank()

    signingConfigs {
        if (hasReleaseKey) {
            create("release") {
                storeFile = file(releaseKeystoreFile!!)
                storePassword = System.getenv("CLAUDE_APPROVER_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("CLAUDE_APPROVER_KEY_ALIAS")
                keyPassword = System.getenv("CLAUDE_APPROVER_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            if (hasReleaseKey) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        viewBinding = true
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("androidx.cardview:cardview:1.0.0")
    implementation("androidx.lifecycle:lifecycle-service:2.8.4")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
}
