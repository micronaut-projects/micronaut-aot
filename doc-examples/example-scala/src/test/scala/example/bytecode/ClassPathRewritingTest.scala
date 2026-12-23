package example.bytecode

import io.micronaut.context.ApplicationContext
import io.micronaut.core.annotation.Internal
import org.junit.jupiter.api.Assertions.{assertEquals, assertTrue}
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

import java.nio.file.{Files, Path}
import scala.collection.mutable.ListBuffer

class ClassPathRewritingTest:

  @Test
  def desugarsTheClassPathAndStripsItsThirdPartyJars(@TempDir temporaryDirectory: Path): Unit =
    val core = jarOf(classOf[Internal])
    val context = jarOf(classOf[ApplicationContext])
    val outputDirectory = temporaryDirectory.resolve("rewritten")
    val reportFile = temporaryDirectory.resolve("report.tsv")
    val log = ListBuffer.empty[String]
    val warnings = ListBuffer.empty[String]

    val packaged = ClassPathRewriting.rewrite(
      Seq(context, core), Seq(core), outputDirectory, reportFile, log += _, warnings += _
    )

    assertEquals(
      Seq(
        outputDirectory.resolve("0").resolve(context.getFileName),
        outputDirectory.resolve("1").resolve(core.getFileName)
      ),
      packaged,
      "each jar is replaced by a copy of the same name"
    )
    assertEquals(2, log.size, log.toString)
    assertTrue(log.head.startsWith("Desugared "), log.toString)
    assertTrue(log(1).startsWith("Stripped local-variable tables from "), log.toString)
    assertEquals(Seq.empty, warnings.toSeq)
    val report = Files.readAllLines(reportFile)
    assertEquals(2, report.size, report.toString)
    val contextCounts = report.get(0).split("\t", -1)
    assertEquals(context.toString, contextCounts(0))
    assertTrue(contextCounts(5).toInt > 0, "lambda call sites of micronaut-context were rewritten")
    val counts = report.get(1).split("\t", -1)
    assertEquals(core.toString, counts(0))
    assertTrue(counts(1).toInt > 0, report.toString)
    assertEquals("0", counts(3), "no fallback")
    assertEquals("", counts(8), "the jar went through the steps")

  private def jarOf(`type`: Class[?]): Path =
    Path.of(`type`.getProtectionDomain.getCodeSource.getLocation.toURI)
