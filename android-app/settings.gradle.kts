pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.PREFER_SETTINGS)
    repositories {
        google()
        mavenCentral()
        // Unity library repository location
        flatDir {
            dirs("unityLibrary/libs")
        }
    }
}

rootProject.name = "SafeVitalsXR"
include(":app")

// Reference the embedded unityLibrary module
// In production, the Unity export output goes in the unityLibrary subfolder
include(":unityLibrary")
project(":unityLibrary").projectDir = file("unityLibrary")
