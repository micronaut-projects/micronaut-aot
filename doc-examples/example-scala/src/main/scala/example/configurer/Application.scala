package example.configurer

import io.micronaut.context.annotation.ContextConfigurer
import io.micronaut.context.{ApplicationContextBuilder, ApplicationContextConfigurer}
import io.micronaut.runtime.Micronaut

//tag::class[]
class Application

object Application:

  @ContextConfigurer
  class MyConfigurer extends ApplicationContextConfigurer:
    override def configure(context: ApplicationContextBuilder): Unit =
      context.environmentPropertySource(false)

  def main(args: Array[String]): Unit =
    Micronaut.run(classOf[Application], args*)
//end::class[]
