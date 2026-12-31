plugins {
    id("com.vanniktech.maven.publish")
    id("org.jetbrains.dokka")
    id("dev.opensavvy.dokka-mkdocs")
}

val libraryDescription = when (project.name) {
    "api" -> "Shared WebGPU API for Kotlin Multiplatform"
    "descriptors" -> "Descriptor implementations for the Graphiks WebGPU API"
    "web-bindings" -> "WebGPU JavaScript bindings and Kotlin JS/Wasm interop"
    "browser" -> "Browser implementation of the Graphiks WebGPU API for Kotlin JS and Wasm"
    "suite-core" -> "Execution contracts for Graphiks WebGPU validation cases"
    "suite-acid-tests" -> "Portable acid tests for the Graphiks WebGPU public API"
    "suite-demos" -> "Portable demonstrations of the Graphiks WebGPU public API"
    "suite-benchmarks" -> "Portable workloads and measurements for the Graphiks WebGPU API"
    "toolkit-core" -> "Generic WebGPU toolkit sessions and extension SPI for Kotlin Multiplatform"
    "toolkit-surface" -> "Presentation and window contracts for the Graphiks WebGPU toolkit"
    "toolkit-web" -> "Browser extension for the Graphiks WebGPU toolkit"
    "toolkit-tck" -> "Contract kit for Graphiks WebGPU toolkit extensions"
    else -> "Graphiks WebGPU for Kotlin Multiplatform"
}

val isPublishing = project.findProperty("signingInMemoryKey")?.toString()?.isNotBlank() == true ||
    project.findProperty("signing.keyId")?.toString()?.isNotBlank() == true

mavenPublishing {
    if (isPublishing) {
        publishToMavenCentral()
        signAllPublications()
    }

    coordinates(group.toString(), project.name, version.toString())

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
