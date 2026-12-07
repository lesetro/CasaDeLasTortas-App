// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    // Firebase: plugin de Google Services + Crashlytics
    id("com.google.gms.google-services") version "4.4.4" apply false
    id("com.google.firebase.crashlytics") version "3.0.3" apply false
}

// El proyecto vive dentro de OneDrive. La sincronización mantiene abiertos los archivos
// de "build" y Gradle no puede borrarlos, así que la compilación falla con AccessDenied
// (en dexBuilderDebug, mergeDebugResources, etc.). Solución: dejar el código donde está
// —sincronizado y respaldado— y mandar solo los archivos generados fuera de OneDrive.
allprojects {
    layout.buildDirectory.set(file("C:/GradleBuilds/CasaDeLasTortas/${project.name}"))
}