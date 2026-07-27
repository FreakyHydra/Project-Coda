dependencies {
    compileOnly(files(rootProject.property("hytaleServerJar") as String))
}

tasks.withType<Jar> {
    archiveBaseName.set("coda-api")
}