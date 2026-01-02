plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    // 新增：Kotlin 注解处理插件 (用于 Room 数据库)
    id("kotlin-kapt")
}

android {
    namespace = "com.appb.todoclock"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.appb.todoclock"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // 新增：指定 Room 的 schema 导出路径（可选，防止编译警告）
        javaCompileOptions {
            annotationProcessorOptions {
                arguments["room.schemaLocation"] = "$projectDir/schemas"
            }
        }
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

    // 新增：开启 ViewBinding (MVVM 架构必备，替代 findViewById)
    buildFeatures {
        viewBinding = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
}

dependencies {
    // --- 原有基础依赖 ---
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    // ==================================================
    // --- 新增项目所需依赖 (Focus Flow) ---
    // ==================================================

    // 1. Navigation 组件 (用于单 Activity 多 Fragment 架构)
    val navVersion = "2.7.7"
    implementation("androidx.navigation:navigation-fragment-ktx:$navVersion")
    implementation("androidx.navigation:navigation-ui-ktx:$navVersion")

    // 2. Lifecycle & ViewModel & LiveData (MVVM 核心)
    val lifecycleVersion = "2.6.2"
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:$lifecycleVersion")
    implementation("androidx.lifecycle:lifecycle-livedata-ktx:$lifecycleVersion")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:$lifecycleVersion")
    // 重要：Service 保活需要这个
    implementation("androidx.lifecycle:lifecycle-service:$lifecycleVersion")

    // 3. Room 数据库 (本地存储专注记录)
    val roomVersion = "2.6.1"
    implementation("androidx.room:room-runtime:$roomVersion")
    implementation("androidx.room:room-ktx:$roomVersion") // 支持协程
    kapt("androidx.room:room-compiler:$roomVersion")      // 注解处理器

    // 4. Retrofit & Gson (网络请求：获取每日语录)
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")

    // 5. Coroutines (协程：异步任务)
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")

    // 6. Fragment KTX (简化 Fragment 操作)
    implementation("androidx.fragment:fragment-ktx:1.6.2")
}