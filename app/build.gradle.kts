plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.kotlin.compose)
  alias(libs.plugins.secrets)
  alias(libs.plugins.google.services)
}

// DO NOT DELETE: Protected Google Services & Secrets loader.
// Reads GOOGLE_SERVICES_JSON strictly from AI Studio Secrets (environment) or gitignored .env.
fun loadGoogleServicesSecretJson(projectRoot: File): String {
  val envVal = System.getenv("GOOGLE_SERVICES_JSON")?.trim().orEmpty()
  if (envVal.isNotEmpty() && envVal != "GOOGLE_SERVICES_JSON_PLACEHOLDER") {
    return envVal
  }
  val envFile = File(projectRoot, ".env")
  if (envFile.exists() && envFile.isFile) {
    val lines = envFile.readLines(Charsets.UTF_8)
    val startIdx = lines.indexOfFirst { it.trimStart().startsWith("GOOGLE_SERVICES_JSON=") }
    if (startIdx >= 0) {
      val firstLine = lines[startIdx].substringAfter("GOOGLE_SERVICES_JSON=").trim()
      val candidate = buildString {
        append(firstLine)
        // Support multi-line JSON pasted after GOOGLE_SERVICES_JSON= until next KEY= line
        if (firstLine.startsWith("{") && !firstLine.trimEnd().endsWith("}")) {
          for (i in (startIdx + 1) until lines.size) {
            val next = lines[i]
            if (Regex("^[A-Z][A-Z0-9_]*=").containsMatchIn(next.trimStart())) break
            append("\n").append(next)
          }
        }
      }.trim().removeSurrounding("\"").removeSurrounding("'")
      if (candidate.isNotEmpty() && candidate != "GOOGLE_SERVICES_JSON_PLACEHOLDER") {
        return candidate
      }
    }
  }
  return ""
}

fun escapeForJavaString(raw: String): String = raw
  .replace("\\", "\\\\")
  .replace("\"", "\\\"")
  .replace("\r", "")
  .replace("\n", "\\n")

val googleServicesSecretRaw: String = loadGoogleServicesSecretJson(rootDir)
val googleServicesSecretEscaped: String = escapeForJavaString(googleServicesSecretRaw)
val hasGoogleServicesSecret: Boolean = googleServicesSecretRaw.isNotBlank()

// Protected sync: materializes app/google-services.json from Secrets ONLY when provided.
// Never deletes an existing app/google-services.json file.
val protectedGoogleServicesFile = File(projectDir, "google-services.json")
if (hasGoogleServicesSecret && googleServicesSecretRaw.trimStart().startsWith("{")) {
  val currentText = if (protectedGoogleServicesFile.exists()) {
    protectedGoogleServicesFile.readText(Charsets.UTF_8)
  } else ""
  if (currentText != googleServicesSecretRaw) {
    protectedGoogleServicesFile.writeText(googleServicesSecretRaw, Charsets.UTF_8)
  }
}

secrets {
  propertiesFileName = ".env"
  defaultPropertiesFileName = ".env.example"
  // Handled manually above so multi-line JSON and quotes never break generated BuildConfig.java
  ignoreList.add("GOOGLE_SERVICES_JSON")
}

android {
  namespace = "com.example"
  compileSdk { version = release(36) { minorApiLevel = 1 } }

  defaultConfig {
    applicationId = "com.aistudio.amperepulse.kzqv"
    minSdk = 24
    targetSdk = 36
    val propVersionCode = project.findProperty("versionCode")?.toString()?.toIntOrNull()
    val propVersionName = project.findProperty("versionName")?.toString()?.takeIf { it.isNotBlank() }
    versionCode = propVersionCode ?: 1
    versionName = propVersionName ?: "1.0.0"
    buildConfigField("String", "LAST_UPDATE_DATE", "\"2026-11-20\"")
    buildConfigField("String", "GOOGLE_SERVICES_JSON", "\"$googleServicesSecretEscaped\"")
    buildConfigField("boolean", "HAS_GOOGLE_SERVICES_SECRET", hasGoogleServicesSecret.toString())

    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
  }

  // Do not remove or modify these signingConfigs. They are necessary for building, installing,
  // and updating Android apps in AI Studio.
  signingConfigs {
    create("release") {
      val keystorePath = System.getenv("KEYSTORE_PATH") ?: "${rootDir}/my-upload-key.jks"
      storeFile = file(keystorePath)
      storePassword = System.getenv("STORE_PASSWORD") ?: "android"
      keyAlias = "upload"
      keyPassword = System.getenv("KEY_PASSWORD") ?: "android"
    }
    create("debugConfig") {
      storeFile = file("${rootDir}/debug.keystore")
      storePassword = "android"
      keyAlias = "androiddebugkey"
      keyPassword = "android"
    }
  }

  buildTypes {
    release {
      isCrunchPngs = false
      isMinifyEnabled = false
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
      // Do not remove or modify this signingConfig assignment. It is necessary for Android apps in
      // AI Studio.
      signingConfig = signingConfigs.getByName("release")
    }
    debug {
      // Do not remove or modify this signingConfig assignment. It is necessary for Android apps in
      // AI Studio.
      signingConfig = signingConfigs.getByName("debugConfig")
    }
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
  }
  buildFeatures {
    compose = true
    buildConfig = true
  }
  testOptions { unitTests { isIncludeAndroidResources = true } }
  dependenciesInfo {
    includeInApk = false
    includeInBundle = true
  }
}

dependencies {
  implementation(platform(libs.androidx.compose.bom))
  implementation(libs.androidx.activity.compose)
  implementation(libs.androidx.compose.material.icons.core)
  implementation(libs.androidx.compose.material.icons.extended)
  implementation(libs.androidx.compose.material3)
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.ui.graphics)
  implementation(libs.androidx.compose.ui.tooling.preview)
  implementation(libs.androidx.core.ktx)
  implementation(libs.androidx.lifecycle.runtime.compose)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.lifecycle.viewmodel.compose)
  implementation(libs.androidx.glance)
  implementation(libs.androidx.glance.appwidget)
  implementation(libs.androidx.glance.material3)
  implementation(libs.play.app.update)
  implementation(libs.play.app.update.ktx)
  implementation(libs.kotlinx.coroutines.android)
  implementation(libs.kotlinx.coroutines.core)
  implementation(libs.okhttp)
  implementation(platform(libs.firebase.bom))
  implementation(libs.firebase.firestore)
  implementation(libs.firebase.auth)
  implementation(libs.androidx.credentials)
  implementation(libs.androidx.credentials.play.services)
  implementation(libs.googleid)
  implementation(libs.androidx.fragment.ktx)
  testImplementation(libs.androidx.compose.ui.test.junit4)
  testImplementation(libs.androidx.core)
  testImplementation(libs.androidx.junit)
  testImplementation(libs.junit)
  testImplementation(libs.kotlinx.coroutines.test)
  testImplementation(libs.robolectric)
  androidTestImplementation(platform(libs.androidx.compose.bom))
  androidTestImplementation(libs.androidx.compose.ui.test.junit4)
  androidTestImplementation(libs.androidx.espresso.core)
  androidTestImplementation(libs.androidx.junit)
  androidTestImplementation(libs.androidx.runner)
  debugImplementation(libs.androidx.compose.ui.test.manifest)
  debugImplementation(libs.androidx.compose.ui.tooling)
}
