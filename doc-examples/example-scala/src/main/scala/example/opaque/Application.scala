package example.opaque

import io.micronaut.runtime.Micronaut

//tag::class[]
class Application

object Application:

  def main(args: Array[String]): Unit =
    Micronaut.build(args*)
      .environmentPropertySource(false)
      .mainClass(classOf[Application])
      .start()
//end::class[]
