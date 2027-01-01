import org.gradle.api.tasks.testing.logging.TestLogEvent

plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.mavenPublish)
    alias(libs.plugins.binaryCompatibilityValidator)
    alias(libs.plugins.ktlint)
    alias(libs.plugins.kover)
    alias(libs.plugins.dokka)
}

kotlin {
    jvmToolchain(25)
    explicitApi()
    compilerOptions {
        allWarningsAsErrors.set(true)
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_21)
        freeCompilerArgs.add("-Xreturn-value-checker=full")
    }
}

java {
    targetCompatibility = JavaVersion.VERSION_21
    sourceCompatibility = JavaVersion.VERSION_21
}

dependencies {
    implementation(libs.symbolProcessingApi)
    testImplementation(kotlin("test"))
    testImplementation(libs.kctfork.core)
    testImplementation(libs.kctfork.ksp)
    testImplementation(project(":sure"))
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
    testLogging {
        events(TestLogEvent.FAILED, TestLogEvent.PASSED, TestLogEvent.SKIPPED)
    }
}

mavenPublishing {
    publishToMavenCentral()
    signAllPublications()
    coordinates(group.toString(), "sure-ksp", version.toString())
    pom {
        name.set("sure-ksp")
        description.set("KSP processor that generates validate() extensions for @Validatable classes")
        url.set("https://github.com/halotukozak-com/sure")
        licenses {
            license {
                name.set("Apache-2.0")
                url.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
            }
        }
        developers {
            developer {
                id.set("halotukozak")
                name.set("Bartłomiej Kozak")
            }
        }
        scm {
            url.set("https://github.com/halotukozak-com/sure")
            connection.set("scm:git:https://github.com/halotukozak-com/sure.git")
            developerConnection.set("scm:git:ssh://git@github.com/halotukozak-com/sure.git")
        }
    }
}
