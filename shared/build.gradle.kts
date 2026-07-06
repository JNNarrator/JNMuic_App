plugins {
    kotlin("multiplatform")
    kotlin("native.cocoapods")
    id("com.google.devtools.ksp")
    kotlin("plugin.serialization")
}

val kuiklyVersion = "2.1.1-1.9.22"

kotlin {
    iosX64()
    iosArm64()
    iosSimulatorArm64()

    cocoapods {
        summary = "JNMusic Shared Module"
        homepage = "https://github.com/jiangnan/JNMusic"
        version = "1.0"
        ios.deploymentTarget = "14.0"
        podfile = project.file("../iosApp/Podfile")
        framework {
            baseName = "shared"
            isStatic = true
        }
    }

    sourceSets {
        val commonMain by getting {
            dependencies {
                implementation("com.tencent.kuikly-open:core:${kuiklyVersion}")
                implementation("com.tencent.kuikly-open:core-annotations:${kuiklyVersion}")
                implementation("io.ktor:ktor-client-core:2.3.10")
                implementation("io.ktor:ktor-client-content-negotiation:2.3.10")
                implementation("io.ktor:ktor-serialization-kotlinx-json:2.3.10")
                implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.2")
                implementation("org.jetbrains.kotlinx:kotlinx-datetime:0.5.0")
                implementation("com.russhwolf:multiplatform-settings:1.1.1")
            }
        }
        val iosX64Main by getting
        val iosArm64Main by getting
        val iosSimulatorArm64Main by getting
        val iosMain by creating {
            dependsOn(commonMain)
            iosX64Main.dependsOn(this)
            iosArm64Main.dependsOn(this)
            iosSimulatorArm64Main.dependsOn(this)
            dependencies {
                implementation("io.ktor:ktor-client-darwin:2.3.10")
            }
        }
    }

    configurations.filter { it.name.startsWith("ksp") }.forEach { config ->
        dependencies.add(config.name, "com.tencent.kuikly-open:core-ksp:${kuiklyVersion}")
    }
}

group = "vip.jnmusic"
version = "1.0.0"

ksp {
    arg("pageName", getPageName())
}

fun getPageName(): String = (project.properties["pageName"] as? String) ?: ""
