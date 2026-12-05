plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kmp.library)
    alias(libs.plugins.compose.compiler)
}

kotlin {
    android {
        namespace = "prayit.simplebudget.core.components"
        compileSdk {
            version = release(project.property("ANDROID_COMPILE_SDK").toString().toInt()) {
                minorApiLevel = project.property("ANDROID_COMPILE_SDK_MINOR").toString().toInt()
            }
        }
        minSdk = project.property("ANDROID_MIN_SDK").toString().toInt()
        compilerOptions {
            jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17
        }
        androidResources {
            enable = true
        }
    }

    jvm()

    wasmJs {
        browser()
        binaries.executable()
    }

    iosArm64()
    iosSimulatorArm64()

    sourceSets {
        commonMain.dependencies {
            api(project(":core:utils"))
            api(project(":core:resources"))
            api(libs.compose.runtime)
            api(libs.compose.ui)
            api(libs.compose.foundation)
            api(libs.compose.material3)
            api(libs.icons.lucide.cmp)
            api(libs.compose.ui.tooling.preview)
            implementation(libs.compose.resources)
        }
        androidMain.dependencies {
            implementation(libs.compose.ui.tooling)
        }
    }
}
