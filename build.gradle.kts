buildscript {
    repositories {
        google()
        mavenCentral()
    }
    dependencies {
        classpath("com.android.tools.build:gradle:8.9.1")
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:1.9.22")
    }
}

// NO agregues el bloque allprojects { repositories { ... } } aquí, 
// ya que eso es lo que causa el conflicto con settings.gradle.kts.
