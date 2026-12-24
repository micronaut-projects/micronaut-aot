import { Environment } from "java:io.micronaut.context.env";
import { MicronautTest } from "java:io.micronaut.test.extensions.junit5.annotation";
import { Inject } from "java:jakarta.inject";
import { Assertions, Test } from "java:org.junit.jupiter.api";

@MicronautTest({ startApplication: false })
export class MyConfigurerTest {

    @Inject private environment!: Environment;

    @Test
    testEnvironmentVariablesAreIgnored(): void {
        // the build sets EXAMPLE_CONFIGURER_VARIABLE for the tests
        Assertions.assertFalse(this.environment.containsProperty("example.configurer.variable"));
    }
}
