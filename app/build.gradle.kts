plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)

    id("com.google.gms.google-services")
}

android {
    namespace = "com.jashanpreet.nexmeet"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.jashanpreet.nexmeet"
        minSdk = 24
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

    }

}

dependencies {

    // ================= ANDROID CORE =================

    implementation(libs.androidx.core.ktx)

    implementation(libs.androidx.lifecycle.runtime.ktx)

    implementation(libs.androidx.activity.compose)



    // ================= COMPOSE =================

    implementation(platform(libs.androidx.compose.bom))

    implementation(libs.androidx.compose.ui)

    implementation(libs.androidx.compose.ui.graphics)

    implementation(libs.androidx.compose.ui.tooling.preview)

    implementation(libs.androidx.compose.material3)

    implementation("androidx.compose.material:material-icons-extended:1.6.0")



    // ================= FIREBASE =================

    implementation(platform("com.google.firebase:firebase-bom:33.1.0"))

    implementation("com.google.firebase:firebase-auth-ktx")

    implementation("com.google.firebase:firebase-database-ktx")



    // ================= GOOGLE LOGIN =================

    implementation("com.google.android.gms:play-services-auth:21.0.0")



    // ================= BIOMETRIC LOGIN =================

    implementation("androidx.biometric:biometric:1.1.0")



    // ================= CREDENTIAL MANAGER =================

    implementation("androidx.credentials:credentials:1.2.0")

    implementation("androidx.credentials:credentials-play-services-auth:1.2.0")



    // ================= MATERIAL ICONS =================

    implementation("androidx.compose.material:material-icons-core:1.6.0")

    implementation("androidx.compose.material:material-icons-extended:1.6.0")



    // ================= TEST =================

    testImplementation(libs.junit)

    androidTestImplementation(libs.androidx.junit)

    androidTestImplementation(libs.androidx.espresso.core)

    androidTestImplementation(platform(libs.androidx.compose.bom))

    androidTestImplementation(libs.androidx.compose.ui.test.junit4)



    // ================= DEBUG =================

    debugImplementation(libs.androidx.compose.ui.tooling)

    debugImplementation(libs.androidx.compose.ui.test.manifest)

}