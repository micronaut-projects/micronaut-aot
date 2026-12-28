package example.optimizer

import io.micronaut.aot.core.{AOTCodeGenerator, AOTContext, AOTModule, Option}

//tag::class[]
@AOTModule(
  id = MyResourceGenerator.ID,
  options = Array(
    new Option(key = "greeter.message", sampleValue = "Hello, world!", description = "The message to write")
  )
)
class MyResourceGenerator extends AOTCodeGenerator:

  override def generate(context: AOTContext): Unit =
    context.registerGeneratedResource("hello.txt", file =>
      val message = context.getConfiguration.mandatoryValue("greeter.message")
      java.nio.file.Files.writeString(file.toPath, message)
    )

object MyResourceGenerator:
  final val ID = "my.resource.generator"
//end::class[]
