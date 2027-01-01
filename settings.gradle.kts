rootProject.name = "webgpu-ktypes-root"
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    includeBuild("build-logic")

    repositories {
        gradlePluginPortal()
        google()
        mavenCentral()
        maven {
            name = "sonatypeSnapshots"
            url = uri("https://central.sonatype.com/repository/maven-snapshots/")
            mavenContent {
                snapshotsOnly()
            }
            content {
                includeGroup("io.ygdrasil")
            }
        }
    }
}

dependencyResolutionManagement {
    repositories {
        mavenLocal()
        google()
        mavenCentral()
    }

    versionCatalogs {
        create("kotlinWrappers") {
            val wrappersVersion = "2026.10.0"
            from("org.jetbrains.kotlin-wrappers:kotlin-wrappers-catalog:$wrappersVersion")
        }
    }
}

// The Gradle project names match the published Maven coordinates; the source
// directories keep their historical webgpu-* names.
include("api")
project(":api").projectDir = file("webgpu-api")
include("descriptors")
project(":descriptors").projectDir = file("webgpu-descriptors")
include("web-bindings")
project(":web-bindings").projectDir = file("webgpu-web-bindings")
include("browser")
project(":browser").projectDir = file("webgpu-browser")
include("specifications")
project(":specifications").projectDir = file("webgpu-specifications")
include("toolkit-core")
project(":toolkit-core").projectDir = file("webgpu-toolkit-core")
include("toolkit-surface")
project(":toolkit-surface").projectDir = file("webgpu-toolkit-surface")
include("toolkit-web")
project(":toolkit-web").projectDir = file("webgpu-toolkit-web")
include("toolkit-tck")
project(":toolkit-tck").projectDir = file("webgpu-toolkit-tck")
include("docs")
include("suite-core", "suite-acid-tests", "suite-browser", "suite-demos", "suite-benchmarks")
include("arraybuffer-benchmarks", "arraybuffer-android-instrumentation")
