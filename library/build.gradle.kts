plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    `maven-publish`
}

android {
    namespace = "com.puzzle.grid"
    compileSdk {
        version = release(36)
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
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
}

dependencies {
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
}


publishing {
    publications {
        create<MavenPublication>("release") {
            groupId = project.findProperty("libraryGroupId") as String? ?: "com.github.Xianbana"
            artifactId = project.findProperty("libraryArtifactId") as String? ?: "PuzzleGrid"
            version = project.findProperty("libraryVersion") as String? ?: "1.0.0"

            afterEvaluate {
                from(components["release"])
            }

            pom {
                name.set("PuzzleGrid")
                description.set("A modern Android progress bar library with customizable animations and themes")
                url.set("https://github.com/Xianbana/PuzzleGrid")
                licenses {
                    license {
                        name.set("MIT License")
                        url.set("https://opensource.org/licenses/MIT")
                    }
                }
                scm {
                    connection.set("scm:git:git://github.com/Xianbana/PuzzleGrid.git")
                    developerConnection.set("scm:git:ssh://github.com:Xianbana/PuzzleGrid.git")
                    url.set("https://github.com/Xianbana/PuzzleGrid")
                }
            }
        }
    }
}