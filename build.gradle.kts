plugins {
    id("io.papermc.paperweight.patcher")
}

val jdkVersion = 25

subprojects {
    apply {
        plugin("java")
        plugin("io.papermc.paperweight.paper-checkstyle")
    }

    repositories {
        mavenCentral()
        maven("https://repo.papermc.io/repository/maven-public/")
    }

    dependencies {
        "checkstyle"(project(":thunderbolt-checkstyle"))
    }

    extensions.configure<JavaPluginExtension> {
        toolchain.languageVersion = JavaLanguageVersion.of(jdkVersion)
    }

    tasks.withType<JavaCompile> {
        options.encoding = Charsets.UTF_8.name()
        options.release = jdkVersion
        options.isFork = true
        options.compilerArgs.addAll(listOf(
            "-Xlint:-deprecation",
            "-Xlint:-removal",
            "--add-modules=jdk.incubator.vector"
        ))
    }
    tasks.withType<Javadoc> {
        options.encoding = Charsets.UTF_8.name()
    }
    tasks.withType<ProcessResources> {
        filteringCharset = Charsets.UTF_8.name()
    }
    tasks.withType<Test> {
        testLogging {
            showStackTraces = true
            exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
            events(org.gradle.api.tasks.testing.logging.TestLogEvent.STANDARD_OUT)
        }
    }
}

paperweight {
    upstreams.register("plazma") {
        repo = github("PlazmaMC", "Plazma")
        ref = providers.gradleProperty("plazmaCommit")

        patchFile {
            path = "plazma-server/build.gradle.kts"
            outputFile = file("thunderbolt-server/build.gradle.kts")
            patchFile = file("thunderbolt-server/build.gradle.kts.patch")
        }
        patchFile {
            path = "plazma-api/build.gradle.kts"
            outputFile = file("thunderbolt-api/build.gradle.kts")
            patchFile = file("thunderbolt-api/build.gradle.kts.patch")
        }
        patchFile {
            path = "plazma-checkstyle/build.gradle.kts"
            outputFile = file("thunderbolt-checkstyle/build.gradle.kts")
            patchFile = file("thunderbolt-checkstyle/build.gradle.kts.patch")
        }

        patchRepo("paperApi") {
            upstreamPath = "paper-api"
            outputDir = file("paper-api")
            patchesDir = file("thunderbolt-api/paper-patches")
        }
        patchDir("plazmaApi") {
            upstreamPath = "plazma-api"
            outputDir = file("plazma-api")
            patchesDir = file("thunderbolt-api/plazma-patches")
            excludes = listOf("build.gradle.kts", "build.gradle.kts.patch", "paper-patches")
        }
        patchRepo("paperServer") {
            upstreamPath = "paper-server"
            outputDir = file("paper-server")
            patchesDir = file("thunderbolt-server/paper-patches")
        }
        patchDir("plazmaServer") {
            upstreamPath = "plazma-server"
            outputDir = file("plazma-server")
            patchesDir = file("thunderbolt-server/plazma-patches")
            excludes = listOf("build.gradle.kts", "build.gradle.kts.patch", "paper-patches", "minecraft-patches")
        }
        patchRepo("paperCheckstyle") {
            upstreamPath = "paper-checkstyle"
            outputDir = file("paper-checkstyle")
            patchesDir = file("thunderbolt-checkstyle/paper-patches")
        }
        patchDir("plazmaCheckstyle") {
            upstreamPath = "plazma-checkstyle"
            outputDir = file("plazma-checkstyle")
            patchesDir = file("thunderbolt-checkstyle/plazma-patches")
            excludes = setOf("build.gradle.kts", "build.gradle.kts.patch", "paper-patches")
        }
        patchRepo("checkstyleConfig") {
            upstreamPath = ".checkstyle"
            outputDir = file(".checkstyle")
            patchesDir = file("thunderbolt-checkstyle/paper-config-patches")
        }
    }
}
