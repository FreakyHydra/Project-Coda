dependencies {
    compileOnly(files(rootProject.property("hytaleServerJar") as String))
    implementation(project(":coda-api"))
}

tasks.named<Jar>("jar") {
    archiveBaseName.set("coda-core")
    dependsOn(":coda-api:jar")
    from(zipTree(project(":coda-api").layout.buildDirectory.file("libs/coda-api-0.1.0.jar").get().asFile)) {
        exclude("META-INF/MANIFEST.MF")
    }
}