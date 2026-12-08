import com.android.build.api.dsl.LibraryExtension
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.dokka)
    alias(libs.plugins.kotlin.serialization)
    id("maven-publish")
}

extensions.configure<LibraryExtension> {
    namespace = "com.bhuvaneshw.pdf"
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        minSdk = 24

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")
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
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    publishing {
        singleVariant("release") {
            withSourcesJar()
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(libs.androidx.annotation.jvm)
    implementation(libs.androidx.webkit)
    implementation(libs.androidx.core.ktx)
    implementation(libs.kotlinx.serialization.json)
}

dokka {
    dokkaSourceSets.configureEach {
        includes.from(project.files(), "module.md")
    }
    pluginsConfiguration.html {
        @Suppress("DEPRECATION") // Moved to DokkaPublication#suppressInheritedMembers. but not working as expected.
        suppressInheritedMembers.set(true)
        customStyleSheets.from("../dokka/style.css", "../dokka/dokka-style.css")
        customAssets.from("../dokka/logo.png")
        footerMessage.set("By Bhuvaneshwaran")
    }
}

afterEvaluate {
    publishing {
        publications {
            create<MavenPublication>("release") {
                from(components["release"])
                groupId = "com.bhuvaneshw.pdf"
                artifactId = "core"
            }
        }
    }
}
