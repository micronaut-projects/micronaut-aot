plugins {
    scala
    jacoco
}

repositories {
    mavenCentral()
}

val scalaVersion = libs.versions.scala.get()

// The runtime class path of the application that the Logback precompiler example compiles for. It is a class
// path of its own: the precompiler takes Logback from the paths it is given, never from its caller's class path.
val logbackApplicationRuntime: Configuration = configurations.create("logbackApplicationRuntime") {
    isCanBeConsumed = false
}

dependencies {
    // The compiler plugin does the work of the annotation processor. It is published once per full Scala version.
    scalaCompilerPlugins("io.micronaut.scala:micronaut-inject-scala_$scalaVersion:${libs.versions.micronaut.scala.get()}")

    implementation(libs.scala3.library)
    implementation(platform(mn.micronaut.core.bom))
    implementation(mn.micronaut.context)
    implementation(projects.micronautAotCore)
    implementation(projects.micronautAotBytecode)
    implementation(projects.micronautAotLogback)

    runtimeOnly(libs.micronaut.runtime.scala)

    logbackApplicationRuntime(libs.logback.precompiler.classic)

    testImplementation(mnTest.junit.jupiter.api)
    testRuntimeOnly(mnTest.junit.jupiter.engine)
    testRuntimeOnly(mnTest.junit.platform.launcher)
}

// Gradle derives the compiler from the scala3-library on the classpath, and the compiler plugin only works with the
// Scala version it was built for, so no dependency may change that version. The zinc configuration holds the
// incremental compiler of Gradle, which needs Scala 2.13.
configurations.configureEach {
    if (name != "zinc") {
        resolutionStrategy.eachDependency {
            if (requested.group == "org.scala-lang") {
                useVersion(scalaVersion)
                because("the Micronaut compiler plugin only works with the Scala version it was built for")
            }
        }
    }
}

tasks.withType<ScalaCompile>().configureEach {
    // Without this Gradle asks for Java 8 bytecode, which Scala 3.9 rejects
    scalaCompileOptions.additionalParameters.add("-release:25")
    // The annotation processing API is not among the root modules of every JDK
    scalaCompileOptions.forkOptions.jvmArgs = listOf("--add-modules=java.compiler")
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
    // ApplicationTest checks that an application context does not read it
    environment("EXAMPLE_CONFIGURER_VARIABLE", "present")
    val applicationRuntime: FileCollection = logbackApplicationRuntime
    inputs.files(applicationRuntime).withPropertyName("logbackApplicationRuntime")
        .withNormalizer(ClasspathNormalizer::class)
    doFirst {
        systemProperty("example.logback.runtimeClasspath", applicationRuntime.asPath)
    }
}

tasks.jacocoTestReport {
    reports {
        xml.required.set(true)
    }
}

tasks.check {
    dependsOn(tasks.jacocoTestReport)
}
