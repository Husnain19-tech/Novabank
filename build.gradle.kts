// Top-level build file: Plugins ko yahan define karte hain version ke sath
plugins {
    // Android Application Plugin
    id("com.android.application") version "9.0.1" apply false

    // Kotlin Plugin (Agar aap Java use kar rahi hain tab bhi ye zaroori hota hai background mein)
    id("org.jetbrains.kotlin.android") version "2.2.10" apply false

    // Firebase Google Services Plugin (Paise transfer aur Firestore ke liye)
    id("com.google.gms.google-services") version "4.4.1" apply false
    alias(libs.plugins.android.library) apply false
}