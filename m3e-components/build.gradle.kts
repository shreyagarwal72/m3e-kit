plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.compose)
    `maven-publish`
}

android {
    namespace = "dev.m3e.kit.components"
    compileSdk = 37

    defaultConfig {
        minSdk = 26
        consumerProguardFiles("consumer-rules.pro")
    }

    buildFeatures {
        compose = true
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

dependencies {
    api(project(":m3e-core"))
    api(project(":m3e-icons"))
    api(project(":m3e-navigation"))
    implementation(platform(libs.androidx.compose.bom))
}

afterEvaluate {
    publishing {
        publications {
            register<MavenPublication>("release") {
                from(components["release"])
                groupId = project.findProperty("GROUP") as String? ?: "dev.m3e.kit"
                artifactId = "m3e-components"
                version = project.findProperty("VERSION_NAME") as String? ?: "0.1.0"
            }
        }
    }
}
