import java.io.FileInputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.Properties

plugins {
    id("com.android.application")
}

val keystorePropertiesFile = rootProject.file("keystore.properties")
val keystoreProperties = Properties().apply {
    if (keystorePropertiesFile.exists()) {
        FileInputStream(keystorePropertiesFile).use { load(it) }
    }
}

// Версия всегда привязана к дате сборки: и имя APK, и экран «О приложении»
// показывают актуальную дату. Номер пересборки растёт вместе с versionCode
// (1174 — versionCode исходного APK, поэтому 1184 = rebuild10).
val appVersionCode = 1292
val appVersionName = SimpleDateFormat("dd.MM.yyyy", Locale.US).format(Date()) +
        "-a11y-rebuild" + (appVersionCode - 1174) +
        (if (project.hasProperty("wamBeta")) "-beta" else "")

android {
    namespace = "com.noillicedert.bus_unofficial_client"
    compileSdk {
        version = release(37)
    }
    buildToolsVersion = "36.0.0"

    defaultConfig {
        applicationId = "com.noillicedert.bus_unofficial_client"
        minSdk = 29
        targetSdk = 37
        versionCode = appVersionCode
        versionName = appVersionName
        vectorDrawables.useSupportLibrary = true
    }

    signingConfigs {
        create("release") {
            if (keystorePropertiesFile.exists()) {
                storeFile = rootProject.file(keystoreProperties.getProperty("storeFile"))
                storePassword = keystoreProperties.getProperty("storePassword")
                keyAlias = keystoreProperties.getProperty("keyAlias")
                keyPassword = keystoreProperties.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            isShrinkResources = false
            signingConfig = if (keystorePropertiesFile.exists()) {
                signingConfigs.getByName("release")
            } else {
                signingConfigs.getByName("debug")
            }
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
        debug {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    lint {
        abortOnError = false
        checkReleaseBuilds = false
    }

    packaging {
        // Сжимаем DEX внутри APK: при медленной раздаче GitFlic важнее
        // размер загрузки, чем ускорение установки на несколько секунд.
        dex {
            useLegacyPackaging = true
        }
        resources {
            excludes += setOf(
                "META-INF/DEPENDENCIES",
                "META-INF/LICENSE",
                "META-INF/LICENSE.txt",
                "META-INF/NOTICE",
                "META-INF/NOTICE.txt"
            )
        }
    }
}

dependencies {
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("androidx.core:core:1.13.1")
    implementation("androidx.fragment:fragment:1.8.5")
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("androidx.swiperefreshlayout:swiperefreshlayout:1.1.0")
    implementation("androidx.viewpager:viewpager:1.0.0")
    implementation("androidx.drawerlayout:drawerlayout:1.2.0")
    implementation("androidx.constraintlayout:constraintlayout:2.2.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel:2.8.7")
    implementation("androidx.lifecycle:lifecycle-process:2.8.7")
    implementation("androidx.preference:preference:1.2.1")

    implementation("com.google.android.material:material:1.12.0")
    implementation("com.google.android.gms:play-services-location:21.3.0")

    implementation("io.reactivex.rxjava2:rxjava:2.2.21")
    implementation("io.reactivex.rxjava2:rxandroid:2.1.1")

    implementation("com.squareup.okhttp3:okhttp:3.14.9")

    implementation("org.osmdroid:osmdroid-android:6.1.18")
    implementation("com.github.MKergall:osmbonuspack:6.9.0")

    implementation("org.jetbrains.kotlin:kotlin-stdlib:1.9.24")
    // Anko Р±РѕР»СЊС€Рµ РЅРµ РїСѓР±Р»РёРєСѓРµС‚СЃСЏ: РёСЃРїРѕР»СЊР·СѓРµС‚СЃСЏ Р»РѕРєР°Р»СЊРЅР°СЏ Р·Р°РјРµРЅР° org.jetbrains.anko.AsyncKt
}

// Release-сборка автоматически выкладывает APK в корень проекта
// под именем «prognoz-transporta-<versionName>.apk» (versionName берётся из
// defaultConfig этого файла, поэтому имя меняется вместе с версией).
val apkExportName = "prognoz-transporta-${android.defaultConfig.versionName}.apk"

val exportReleaseApk = tasks.register("exportReleaseApk") {
    group = "build"
    description = "Копирует release-APK в корень проекта как $apkExportName"
    dependsOn("assembleRelease")
    doLast {
        val apkDir = layout.buildDirectory.dir("outputs/apk/release").get().asFile
        val apk = apkDir.listFiles()
            ?.filter { it.isFile && it.name.endsWith(".apk") && !it.name.contains("unsigned") }
            ?.maxByOrNull { it.lastModified() }
            ?: throw GradleException("release-APK не найден в $apkDir")
        val dest = rootProject.projectDir.parentFile.resolve(apkExportName)
        apk.copyTo(dest, overwrite = true)
        println("APK выложен: ${dest.absolutePath}")
    }
}

afterEvaluate {
    tasks.named("assembleRelease") {
        finalizedBy(exportReleaseApk)
    }
}
