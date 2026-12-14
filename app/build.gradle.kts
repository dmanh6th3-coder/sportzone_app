plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
    id("com.google.gms.google-services")
    id("com.google.android.libraries.mapsplatform.secrets-gradle-plugin")
}

android {
    namespace = "com.devpro.sportzone"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.devpro.sportzone"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        viewBinding = true
    }
}

dependencies {
    implementation(fileTree(mapOf("dir" to "libs", "include" to listOf("*.aar", "*.jar"))))
    implementation(libs.activity.ktx)
    implementation(libs.fragment.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    
    // Navigation
    implementation(libs.navigation.fragment.ktx)
    implementation(libs.navigation.ui.ktx)

    // DataStore
    implementation(libs.datastore.preferences)

    // Room
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)

    // Hilt
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
    
    // Coil
    implementation(libs.coil)
    implementation(libs.ucrop)

    // Firebase Bill of Materials (quản lý phiên bản Firebase)
    implementation(platform("com.google.firebase:firebase-bom:33.9.0"))

    // Firebase Analytics - Theo dõi hành vi người dùng
    implementation("com.google.firebase:firebase-analytics")

    // Firebase Authentication - Đăng nhập/đăng ký bằng Email, Google,...
    implementation("com.google.firebase:firebase-auth")

    // Cloud Firestore - Cơ sở dữ liệu NoSQL trên cloud
    implementation("com.google.firebase:firebase-firestore")

    // Firebase Storage - Lưu trữ ảnh, video, file
    implementation("com.google.firebase:firebase-storage")

    // OkHttp - Gửi HTTP Request tới API
    implementation("com.squareup.okhttp3:okhttp:4.6.0")

    // Commons Codec - Mã hóa/giải mã (MD5, SHA, Base64,...)
    implementation("commons-codec:commons-codec:1.14")

    // Gson - Chuyển đổi JSON <-> Object Kotlin/Java
    implementation("com.google.code.gson:gson:2.10.1")

    // Glide - Load và cache ảnh
    implementation("com.github.bumptech.glide:glide:4.16.0")

    // Retrofit - Thư viện gọi REST API
    implementation("com.squareup.retrofit2:retrofit:2.11.0")

    // Retrofit Gson Converter - Chuyển JSON từ API thành Object
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")

    // OkHttp Logging Interceptor - Hiển thị log Request/Response khi debug
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    implementation(libs.mpandroidchart)
    implementation("com.google.android.gms:play-services-maps:19.0.0")
    implementation("com.google.android.gms:play-services-location:21.3.0")
    implementation("com.google.android.libraries.places:places:4.1.0")
    implementation("com.google.maps.android:android-maps-utils:3.8.2")
}
