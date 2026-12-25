plugins {
    `java-library`
    id("io.micronaut.build.internal.typescript")
}

repositories {
    mavenCentral()
}

dependencies {
    annotationProcessor(platform(mn.micronaut.core.bom))
    annotationProcessor(mn.micronaut.inject.java)

    implementation(platform(mn.micronaut.core.bom))
    implementation(mn.micronaut.context)
    implementation("io.micronaut:micronaut-context-typescript")

    testImplementation(mnTest.micronaut.test.junit5)
    testRuntimeOnly(mnTest.junit.jupiter.engine)
    testRuntimeOnly(mnTest.junit.platform.launcher)
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
    // MyConfigurerTest checks that an application context does not read it
    environment("EXAMPLE_CONFIGURER_VARIABLE", "present")
}

// Only the TypeScript tests use the Java class of this project, so Sonar would report it as uncovered code. The root
// project adds the extension after this project is evaluated, and its type is not on the class path of this script.
gradle.projectsEvaluated {
    project.extensions.findByName("sonar")?.withGroovyBuilder { setProperty("skipProject", true) }
}
