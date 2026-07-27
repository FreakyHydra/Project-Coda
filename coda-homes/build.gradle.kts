dependencies {
    compileOnly(files(rootProject.extra["hytaleServerJar"] as String))

    // compileOnly: classes come from coda-core at runtime via bridge classloader
    compileOnly(project(":coda-api"))
    compileOnly(project(":coda-core"))
    compileOnly(project(":coda-permissions"))

    // Tests need these on the JVM classpath
    testImplementation(project(":coda-api"))
    testImplementation(project(":coda-core"))
}

tasks.named<Jar>("jar") {
    archiveBaseName.set("coda-homes")
    // Do NOT bundle coda-api here.
    // coda-core provides the single shared copy via Hytale's bridge classloader.
}
