// Top-level build file where you can add configuration options common to all sub-projects/modules.

// ******* AGREGA ESTE BLOQUE *******
buildscript {
    dependencies {
        // Esto garantiza que el plugin de Firebase (google-services) se descargue correctamente
        classpath("com.google.gms:google-services:4.4.4")
    }
}
// **********************************

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    id("com.google.gms.google-services") version "4.4.4" apply false
}