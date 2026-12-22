plugins {
    application
    id("org.openjfx.javafxplugin") version "0.1.0"
}

// G2FM.exe dosyasının özelliklerinde görünür.
version = "1.0"

repositories {
    mavenCentral()
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

javafx {
    // JavaFX 24 ve üstü JDK 21'de çalışmaz.
    version = "21.0.13"
    modules("javafx.controls")
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:6.1.3"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

application {
    mainModule = "g2fm"
    mainClass = "g2fm.ui.App"
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.compilerArgs.addAll(listOf("-Xlint:all,-serial", "-Werror"))
}

tasks.test {
    useJUnitPlatform()
    // Türkçe yerel ayarda toLowerCase/format gibi çağrılar farklı davranır; hata testte görünsün.
    systemProperty("user.language", "tr")
    systemProperty("user.country", "TR")
}

/** Java kurulu olmayan bilgisayarda da çalışan klasör: build\dist\G2FM\G2FM.exe */
tasks.register<Exec>("appImage") {
    group = "distribution"
    description = "Uygulamayı kendi Java'sıyla birlikte build/dist klasörüne paketler."

    val modules = files(tasks.jar, configurations.runtimeClasspath)
    val icon = layout.projectDirectory.file("src/package/G2FM.ico")
    val dist = layout.buildDirectory.dir("dist")
    val jdk = javaToolchains.launcherFor(java.toolchain).get().metadata.installationPath
    inputs.files(modules, icon)
    inputs.property("version", version)
    outputs.dir(dist)

    // jpackage var olan klasörün üzerine yazmaz.
    doFirst { delete(dist) }
    commandLine(
        jdk.file("bin/jpackage.exe").asFile.path,
        "--type", "app-image",
        "--name", "G2FM",
        "--app-version", version.toString(),
        // Verilmezse dosya özelliklerinde şirket adı "Unknown" yazar.
        "--vendor", "G2FM",
        "--icon", icon.asFile.path,
        "--module-path", modules.asPath,
        "--module", "${application.mainModule.get()}/${application.mainClass.get()}",
        "--dest", dist.get().asFile.path
    )
}
