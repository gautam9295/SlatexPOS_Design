plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hiltAndroid)
    alias(libs.plugins.kotlin.parcelize)
//    alias(libs.plugins.kotlin.serialization)
//    alias(libs.plugins.stability.analyzer)
}

android {
    namespace = "com.slatex.pos"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "com.slatex.pos"
        minSdk = 26
        targetSdk = 36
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
        compose = true
        buildConfig = true
    }

    flavorDimensions.add("environment")
    productFlavors {
        create("dev") {
            isDefault = true // this line is to set this build variant as default when we open project first time
            dimension = "environment"
            applicationIdSuffix = ".devnew"
            versionNameSuffix = "-devnew"
            applicationId = "com.slatex.pos"

            val apiUrl = "https://devapi.slatexpos.com/"
            buildConfigField("String", "API_URL", "\"$apiUrl\"")


            val socketUrl = "https://devapi.slatexpos.com/"
            buildConfigField("String", "SOCKET_URL", "\"$socketUrl\"")
            versionCode = 1
            versionName = "1.0"
            resValue("string", "app_name", "Slatex Pos")
            resValue("string", "app_sub_name", "Pos")
            manifestPlaceholders["appIcon"] = "ic_launcher_slatex"
            manifestPlaceholders["appIconRound"] = "ic_launcher_slatex_round"
        }

        create("live") {
            dimension = "environment"
            applicationId = "com.slatex.pos"

            val apiUrl = "https://api.slatexpos.com/"
            buildConfigField("String", "API_URL", "\"$apiUrl\"")


            val socketUrl = "https://api.slatexpos.com/"
            buildConfigField("String", "SOCKET_URL", "\"$socketUrl\"")
            versionCode = 1
            versionName = "1.0"
            resValue("string", "app_name", "Slatex Pos")
            resValue("string", "app_sub_name", "Pos")
            manifestPlaceholders["appIcon"] = "ic_launcher_slatex"
            manifestPlaceholders["appIconRound"] = "ic_launcher_slatex_round"
        }
    }
}

dependencies {
//    implementation(fileTree("libs") {
//        include("*.jar", "*.aar")
//    })
    implementation(project(":printer"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.runtime)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    //Navigation
//    implementation(libs.androidx.navigation)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.navigation3.viewmodel)
    implementation(libs.androidx.navigation3.adaptive)

    implementation(libs.androidx.compose.material3.windowsizeclass)


    //Lottie
    implementation(libs.lottie.compose)

    //Hilt
    implementation(libs.hilt.android)
    ksp(libs.hilt.android.compiler)
    implementation(libs.androidx.hilt.navigation.compose)

    //Constraint
    implementation(libs.androidx.constraintlayout.compose)


    //Serialization
    implementation(libs.kotlinx.serialization.json)

    // Retrofit
    implementation(libs.retrofit)
    implementation(libs.converter.gson)

    // OkHttp
    implementation(libs.okhttp)
    implementation(libs.logging.interceptor)

    //Google GSON
    implementation(libs.gson)

    //FCM
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.messaging)


    //Coroutine
    implementation(libs.kotlinx.coroutines.android)


    //Location
    implementation(libs.play.services.location)


    //Socket IO
    implementation("io.socket:socket.io-client:1.0.0") {
        exclude(group = "org.json", module = "json")
    }

    //StatusBar
    implementation(libs.accompanist.systemuicontroller)


    //Room
    implementation(libs.androidx.room.runtime)
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.room.ktx)

    //Lifecycle service
    implementation(libs.androidx.lifecycle.service)


    //Sdp And Ssp
    implementation (libs.sdp.ssp.compose.multiplatform)

    //accompanist-permissions
    implementation(libs.accompanist.permissions)

    //Coil For Image
    implementation(libs.coil.compose)
    implementation(libs.coil.svg)

    //Star Scale Sdk
    implementation(libs.starmgsio)

}
configurations.all {
    resolutionStrategy {
        force("androidx.test.espresso:espresso-core:3.6.1")
        force ("androidx.test.ext:junit:1.2.1" )
    }
}