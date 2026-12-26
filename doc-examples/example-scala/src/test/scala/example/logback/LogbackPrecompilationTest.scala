package example.logback

import io.micronaut.aot.logback.LogbackPrecompiler
import org.junit.jupiter.api.Assertions.{assertEquals, assertNotNull, assertTrue}
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

import java.io.File
import java.nio.file.{Files, Path}
import scala.collection.mutable.ListBuffer
import scala.jdk.CollectionConverters.*

class LogbackPrecompilationTest:

  @Test
  def precompilesTheLogbackConfigurationOfAnApplication(@TempDir temporaryDirectory: Path): Unit =
    val outputDirectory = temporaryDirectory.resolve("generated/logback")
    val log = ListBuffer.empty[String]
    val warnings = ListBuffer.empty[String]

    val result = LogbackPrecompilation.precompile(
      processedResources(temporaryDirectory), classesDirectory(temporaryDirectory), applicationRuntimeClasspath(),
      outputDirectory, log += _, warnings += _
    )

    assertEquals(LogbackPrecompiler.Status.GENERATED, result.status, result.message)
    assertEquals(Seq(result.message), log.toSeq)
    assertEquals(Seq.empty, warnings.toSeq)
    assertEquals(4, result.entries.size)
    for entry <- result.entries.keySet.asScala do
      assertTrue(Files.isRegularFile(outputDirectory.resolve(entry)), entry)

  /** An application that enables distributed configuration is still precompiled, with a warning. */
  @Test
  def warnsWhenTheApplicationEnablesDistributedConfiguration(@TempDir temporaryDirectory: Path): Unit =
    val resources = processedResources(temporaryDirectory)
    Files.writeString(
      resources.resolve("bootstrap.yml"),
      """micronaut:
        |  config-client:
        |    enabled: true
        |""".stripMargin
    )
    val log = ListBuffer.empty[String]
    val warnings = ListBuffer.empty[String]

    val result = LogbackPrecompilation.precompile(
      resources, classesDirectory(temporaryDirectory), applicationRuntimeClasspath(),
      temporaryDirectory.resolve("generated/logback"), log += _, warnings += _
    )

    assertEquals(LogbackPrecompiler.Status.GENERATED, result.status, result.message)
    assertEquals(Seq(result.message), log.toSeq)
    assertEquals(result.warnings.asScala.toSeq, warnings.toSeq)
    assertEquals(1, warnings.size, warnings.toString)
    assertTrue(
      warnings.head.startsWith(s"The packaged bootstrap.yml of $resources may enable Micronaut's distributed configuration client"),
      warnings.head
    )

  private def classesDirectory(temporaryDirectory: Path): Path =
    Files.createDirectories(temporaryDirectory.resolve("classes/scala/main"))

  /** The processed resources of an application whose logback.xml the precompiler can compile. */
  private def processedResources(temporaryDirectory: Path): Path =
    val resources = Files.createDirectories(temporaryDirectory.resolve("resources/main"))
    Files.writeString(
      resources.resolve("logback.xml"),
      """<configuration>
        |    <appender name="STDOUT" class="ch.qos.logback.core.ConsoleAppender">
        |        <encoder>
        |            <pattern>%d{HH:mm:ss.SSS} %-5level %logger{36} - %msg%n</pattern>
        |        </encoder>
        |    </appender>
        |    <root level="info">
        |        <appender-ref ref="STDOUT"/>
        |    </root>
        |</configuration>
        |""".stripMargin
    )
    resources

  /**
   * The runtime class path of the application, which the build resolves and passes: it is not the class path
   * of this test, as it is not the class path of a build tool.
   */
  private def applicationRuntimeClasspath(): Seq[Path] =
    val classpath = System.getProperty("example.logback.runtimeClasspath")
    assertNotNull(classpath, "the build did not pass example.logback.runtimeClasspath")
    classpath.split(File.pathSeparator).toSeq.map(Path.of(_))
