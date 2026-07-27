import java.io.File
import java.util.Properties

// Load local.properties if it exists (machine-specific, not committed)
val localProps = Properties().apply {
    val localFile = rootProject.file("local.properties")
    if (localFile.exists()) {
        localFile.inputStream().use { load(it) }
    }
}

fun localProp(key: String): String {
    return localProps.getProperty(key)
        ?: providers.gradleProperty(key).orNull
        ?: throw GradleException(
            "Missing required property '$key'. " +
            "Copy local.properties.example to local.properties and fill in your local paths."
        )
}

// Expose to subprojects
rootProject.extra["hytaleServerJar"] = localProp("hytaleServerJar")
rootProject.extra["serverModsPath"] = localProp("serverModsPath")

plugins {
    id("java-library")
}

allprojects {
    group = "com.freakyhydra"
    version = "0.1.0"

    repositories {
        mavenCentral()
    }
}

subprojects {
    apply(plugin = "java-library")

    java {
        toolchain {
            languageVersion.set(JavaLanguageVersion.of(25))
        }
    }

    tasks.withType<JavaCompile> {
        options.encoding = "UTF-8"
        options.release.set(25)
    }

    dependencies {
        testImplementation(platform("org.junit:junit-bom:5.10.2"))
        testImplementation("org.junit.jupiter:junit-jupiter")
        testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    }

    tasks.test {
        useJUnitPlatform()
    }
}

tasks.register("distribute") {
    dependsOn(subprojects.filter { it.name != "coda-api" }.map { "${it.path}:build" })
    doLast {
        val distDir = rootProject.layout.buildDirectory.dir("dist").get().asFile
        distDir.mkdirs()
        subprojects.filter { it.name != "coda-api" }.forEach { sub ->
            val sourceJar = sub.layout.buildDirectory.file("libs/${sub.name}-${version}.jar").get().asFile
            if (sourceJar.exists()) {
                sourceJar.copyTo(distDir.resolve(sourceJar.name), overwrite = true)
            }
        }
    }
}

tasks.register("deployToServer") {
    group = "deployment"
    description = "Copies all plugin JARs to the Hytale server mods folder"

    dependsOn(subprojects.filter { it.name != "coda-api" }.map { "${it.path}:build" })

    doLast {
        val modsDir = File(rootProject.extra["serverModsPath"] as String)
        modsDir.mkdirs()

        subprojects.filter { it.name != "coda-api" }.forEach { sub ->
            val sourceJar = sub.layout.buildDirectory.file("libs/${sub.name}-${version}.jar").get().asFile
            if (sourceJar.exists()) {
                val target = modsDir.resolve(sourceJar.name)
                sourceJar.copyTo(target, overwrite = true)
                println("Deployed: ${sourceJar.name} -> ${target.absolutePath}")
            }
        }

        println("All Coda plugins deployed to: ${modsDir.absolutePath}")
    }
}

tasks.register("cleanDist") {
    doLast {
        val distDir = rootProject.layout.buildDirectory.dir("dist").get().asFile
        distDir.deleteRecursively()
    }
}