plugins {
    id("com.vanniktech.maven.publish")
    id("org.jetbrains.dokka")
    id("dev.opensavvy.dokka-mkdocs")
    base
}

// Artifact ids drop the "webgpu-" prefix (coordinates() below). Keep the archive file
// names aligned with the published coordinates so the Gradle module metadata does not
// mix two naming schemes (files[].name on-disk name vs files[].url published name).
// The Android AAR keeps its unsuffixed file name under the -android coordinates — the
// standard KMP+AGP shape; consumers resolve through the url field.
base {
    archivesName = project.name.removePrefix("webgpu-")
}

val libraryDescription = when (project.name) {
    "webgpu-api" -> "Shared WebGPU API for Kotlin Multiplatform"
    "webgpu-descriptors" -> "Descriptor implementations for the Graphiks WebGPU API"
    "webgpu-web-bindings" -> "WebGPU JavaScript bindings and Kotlin JS/Wasm interop"
    "webgpu-browser" -> "Browser implementation of the Graphiks WebGPU API for Kotlin JS and Wasm"
    "suite-core" -> "Execution contracts for Graphiks WebGPU validation cases"
    "suite-acid-tests" -> "Portable acid tests for the Graphiks WebGPU public API"
    "suite-demos" -> "Portable demonstrations of the Graphiks WebGPU public API"
    "suite-benchmarks" -> "Portable workloads and measurements for the Graphiks WebGPU API"
    "webgpu-toolkit-core" -> "Generic WebGPU toolkit sessions and extension SPI for Kotlin Multiplatform"
    "webgpu-toolkit-surface" -> "Presentation and window contracts for the Graphiks WebGPU toolkit"
    "webgpu-toolkit-web" -> "Browser extension for the Graphiks WebGPU toolkit"
    "webgpu-toolkit-tck" -> "Contract kit for Graphiks WebGPU toolkit extensions"
    else -> "Graphiks WebGPU for Kotlin Multiplatform"
}

val isPublishing = project.findProperty("signingInMemoryKey")?.toString()?.isNotBlank() == true ||
    project.findProperty("signing.keyId")?.toString()?.isNotBlank() == true

mavenPublishing {
    if (isPublishing) {
        publishToMavenCentral()
        signAllPublications()
    }

    coordinates(group.toString(), project.name.removePrefix("webgpu-"), version.toString())

    pom {
        name.set(project.name)
        description.set(libraryDescription)
        url.set("https://github.com/Graphiks-org/WebGPU")
        inceptionYear.set("2025")

        licenses {
            license {
                name.set("MIT")
                url.set("https://opensource.org/license/MIT")
            }
        }

        developers {
            developer {
                id.set("amommers")
                name.set("Alexandre Mommers")
            }
        }

        scm {
            connection.set("scm:git:https://github.com/Graphiks-org/WebGPU.git")
            developerConnection.set("scm:git:https://github.com/Graphiks-org/WebGPU.git")
            url.set("https://github.com/Graphiks-org/WebGPU")
        }
    }
}
