plugins {
    id("radioapp.kmp.data")
}

kotlin {
    compilerOptions {
        freeCompilerArgs.add("-Xexpect-actual-classes")
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":app:domain"))
            implementation(project(":feature:radiolive:data"))
            implementation(project(":core:player"))
        }
        androidMain.dependencies {
            implementation(libs.androidx.car.app)
            implementation(libs.kotlinx.coroutines.android)
        }
    }
}
