dependencies {
    compileOnly(files(rootProject.extra["hytaleServerJar"] as String))

    // coda-core owns the API classes - it bundles them into its JAR
    implementation(project(":coda-api"))
}

tasks.named<Jar>("jar") {
    archiveBaseName.set("coda-core")
    dependsOn(":coda-api:jar")
    // Bundle coda-api into coda-core only.
    // Other modules get API classes from coda-core via Hytale's bridge classloader.
    from(zipTree(project(":coda-api").layout.buildDirectory.file("libs/coda-api-0.1.0.jar").get().asFile)) {
        exclude("META-INF/MANIFEST.MF")
    }
}