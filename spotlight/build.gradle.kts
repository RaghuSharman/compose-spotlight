plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.compose)
    `maven-publish`
}

android {
    namespace = "io.github.raghusharman.composespotlight"

    compileSdk {
        version = release(36) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        minSdk = 24

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")
    }

    buildFeatures {
        compose = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    publishing {
        singleVariant("release") {
            withSourcesJar()
        }
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.material3)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}

afterEvaluate {
    publishing {
        publications {
            create<MavenPublication>("release") {
                from(components["release"])

                groupId = "io.github.raghusharman"
                artifactId = "compose-spotlight"
                version = "0.1.0-alpha01"

                pom {
                    name.set("Compose Spotlight")
                    description.set("A Jetpack Compose showcase and walkthrough library for highlighting UI elements.")
                    url.set("https://github.com/raghusharman/compose-spotlight")

                    licenses {
                        license {
                            name.set("MIT License")
                            url.set("https://opensource.org/licenses/MIT")
                        }
                    }

                    developers {
                        developer {
                            id.set("raghusharman")
                            name.set("Raghu Sharman")
                            email.set("raghusharman11@gmail.com")
                        }
                    }

                    scm {
                        connection.set("scm:git:github.com/raghusharman/compose-spotlight.git")
                        developerConnection.set("scm:git:ssh://github.com/raghusharman/compose-spotlight.git")
                        url.set("https://github.com/raghusharman/compose-spotlight")
                    }
                }
            }
        }
    }
}