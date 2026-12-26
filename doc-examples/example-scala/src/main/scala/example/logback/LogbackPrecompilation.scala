package example.logback

import io.micronaut.aot.logback.LogbackPrecompiler

import java.nio.file.{Files, Path}
import scala.jdk.CollectionConverters.*

/** What a Micronaut build plugin does with the Logback precompiler. */
object LogbackPrecompilation:

  def precompile(
    processedResources: Path,
    classesDirectory: Path,
    runtimeClasspath: Seq[Path],
    outputDirectory: Path,
    log: String => Unit,
    warn: String => Unit
  ): LogbackPrecompiler.Result =
    //tag::precompile[]
    val result = LogbackPrecompiler.precompile(
      LogbackPrecompiler.Request.builder()
        .applicationOutput(Seq(processedResources, classesDirectory).asJava)
        .runtimeClasspath(runtimeClasspath.asJava)
        .targetRelease(25)
        .build()
    )
    log(result.message)
    result.warnings.asScala.foreach(warn)
    for (name, content) <- result.entries.asScala do
      val file = outputDirectory.resolve(name)
      Files.createDirectories(file.getParent)
      Files.write(file, content)
    //end::precompile[]
    result
