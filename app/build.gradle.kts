plugins {
   id("com.android.application")
   id("org.jetbrains.kotlin.android")
   id("org.jetbrains.kotlin.plugin.compose")
   id("com.google.gms.google-services")
}

android {
   namespace = "com.MAD.CookbookPlusPlus"
   compileSdk = 36

   defaultConfig {
      applicationId = "com.MAD.CookbookPlusPlus"
      minSdk = 24
      targetSdk = 36
      versionCode = 1
      versionName = "1.0"
      vectorDrawables.useSupportLibrary = true
      testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
   }

   buildTypes {
      release {
         isMinifyEnabled = true
         proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
      }
      //TODO: isMinifyEnabled: Gradle build configuration flag. It controls whether code minification (shrinking, obfuscation, and optimization) is applied during the build process.
      debug {
         isMinifyEnabled = false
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
      compose = true
   }
   composeOptions {
      kotlinCompilerExtensionVersion = "1.5.12"
   }
   packaging {
      resources {
         // avoid duplicate META-INF collisions from dependencies (during the packaging phase)
         excludes += setOf("/META-INF/{AL2.0,LGPL2.1}")
      }
   }
}

dependencies {
   // AndroidX / Compose BOM
   implementation(platform("androidx.compose:compose-bom:2024.09.00"))

   implementation("androidx.core:core-ktx:1.17.0")
   implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.9.4")
   implementation("androidx.activity:activity-compose:1.11.0")
   implementation("com.squareup.retrofit2:retrofit:2.11.0")
   implementation("com.squareup.retrofit2:converter-gson:2.11.0")

   // Compose UI libs
   implementation("androidx.compose.ui:ui")
   implementation("androidx.compose.ui:ui-graphics")
   implementation("androidx.compose.ui:ui-tooling-preview")
   implementation("androidx.compose.material3:material3")
//   implementation("com.google.firebase:firebase-firestore-ktx:26.0.1")
   debugImplementation("androidx.compose.ui:ui-tooling")
   debugImplementation("androidx.compose.ui:ui-test-manifest")

   // Navigation Compose
   implementation("androidx.navigation:navigation-compose:2.9.5")

   // ViewModel Compose integration
   implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.6")

   // Coroutines
   implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")

   // Image loading
   implementation("io.coil-kt:coil-compose:2.7.0")

   // Networking: Retrofit + Moshi + OkHttp logging
   implementation("com.squareup.retrofit2:retrofit:2.11.0")
   implementation("com.squareup.retrofit2:converter-moshi:2.11.0")
   implementation("com.squareup.okhttp3:logging-interceptor:5.0.0-alpha.14")

   // Firebase dependencies
   implementation(platform("com.google.firebase:firebase-bom:34.3.0"))
   implementation("com.google.firebase:firebase-analytics")
   implementation("com.google.firebase:firebase-auth")
   implementation("com.firebaseui:firebase-ui-auth:9.0.0")

   // Testing
   testImplementation("junit:junit:4.13.2")
   androidTestImplementation("androidx.test.ext:junit:1.3.0")
   androidTestImplementation("androidx.test.espresso:espresso-core:3.7.0")
   androidTestImplementation(platform("androidx.compose:compose-bom:2024.09.00"))
   androidTestImplementation("androidx.compose.ui:ui-test-junit4")

   implementation(platform("com.google.firebase:firebase-bom:34.3.0"))

   // Declare the dependency for the Cloud Firestore library
   // When using the BoM, you don't specify versions in Firebase library dependencies
   implementation("com.google.firebase:firebase-firestore")
   implementation("com.google.firebase:firebase-storage")

}