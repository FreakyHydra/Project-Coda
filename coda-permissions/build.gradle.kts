dependencies {
    compileOnly(files(rootProject.extra["hytaleServerJar"] as String))

    // compileOnly: classes come from coda-core at runtime via bridge classloader
    compileOnly(project(":coda-api"))
    compileOnly(project(":coda-core"))

    // Tests need the API on the JVM classpath
    testImplementation(project(":coda-api"))
}

tasks.named<Jar>("jar") {
    archiveBaseName.set("coda-permissions")
    // Do NOT bundle coda-api here.
    // coda-core provides the single shared copy via Hytale's bridge classloader.
}