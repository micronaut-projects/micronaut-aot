package example.optimizer

import io.micronaut.aot.core.{AOTContext, AOTModule, Configuration}
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

import java.io.File
import java.lang.reflect.{InvocationHandler, Proxy}
import java.nio.file.{Files, Path}
import java.util.function.Consumer
import scala.reflect.ClassTag

class MyResourceGeneratorTest:

  @Test
  def generatesConfiguredResource(@TempDir temporaryDirectory: Path): Unit =
    MyResourceGenerator().generate(contextWithMessage("Hello, docs!", temporaryDirectory))

    assertEquals("Hello, docs!", Files.readString(temporaryDirectory.resolve("hello.txt")))

  @Test
  def describesTheGenerator(): Unit =
    val module = classOf[MyResourceGenerator].getAnnotation(classOf[AOTModule])

    assertEquals("my.resource.generator", module.id)
    assertEquals("greeter.message", module.options.head.key)

  private def contextWithMessage(message: String, outputDirectory: Path): AOTContext =
    val configuration = proxy[Configuration] { case ("mandatoryValue", Seq("greeter.message")) => message }
    proxy[AOTContext] {
      case ("getConfiguration", _) => configuration
      case ("registerGeneratedResource", Seq(path: String, consumer: Consumer[File @unchecked])) =>
        consumer.accept(outputDirectory.resolve(path).toFile)
        null
    }

  private def proxy[T](answers: PartialFunction[(String, Seq[Any]), AnyRef])(using tag: ClassTag[T]): T =
    val handler: InvocationHandler = (_, method, args) =>
      answers.applyOrElse(
        (method.getName, if args == null then Seq.empty else args.toSeq),
        _ => throw UnsupportedOperationException(method.getName)
      )
    val proxyType = tag.runtimeClass
    Proxy.newProxyInstance(proxyType.getClassLoader, Array[Class[?]](proxyType), handler).asInstanceOf[T]
