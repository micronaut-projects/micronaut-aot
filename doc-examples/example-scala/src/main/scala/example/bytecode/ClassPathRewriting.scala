package example.bytecode

import io.micronaut.aot.bytecode.ClassPathTransform

import java.nio.file.{Files, Path}
import scala.jdk.CollectionConverters.*

/** What a Micronaut build plugin does with the class path transform when it packages a fat JAR or a Docker image. */
object ClassPathRewriting:

  def rewrite(
    runtimeClasspath: Seq[Path],
    thirdPartyJars: Seq[Path],
    outputDirectory: Path,
    reportFile: Path,
    log: String => Unit,
    warn: String => Unit
  ): Seq[Path] =
    //tag::desugar[]
    val result = ClassPathTransform.run(
      ClassPathTransform.Request.builder()
        .classPath(runtimeClasspath.asJava)
        .outputDirectory(outputDirectory)
        .desugarLambdas(true)
        .stripLocalVariables(thirdPartyJars.asJava)
        .build()
    )
    result.summary.linesIterator.foreach(log)
    result.warnings.asScala.foreach(warn)
    val report = result.entries.asScala.flatMap { entry =>
      val counts = Seq(
        entry.path, entry.classesStripped, entry.classesUnchanged, entry.fallbacks, entry.bytesSaved,
        entry.sitesRewritten, entry.classesGenerated, entry.sitesLeft, entry.kept.orElse("")
      )
      counts.mkString("\t") +: entry.notes.asScala
    }
    Files.write(reportFile, report.asJava)
    val packaged = result.classPath.asScala.toSeq
    //end::desugar[]
    packaged
