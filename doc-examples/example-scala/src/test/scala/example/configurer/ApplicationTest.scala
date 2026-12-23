package example.configurer

import io.micronaut.context.ApplicationContext
import org.junit.jupiter.api.Assertions.{assertDoesNotThrow, assertFalse}
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.function.Executable

class ApplicationTest:

  @Test
  def applicationStartsWithContextConfigurer(): Unit =
    val start: Executable = () => Application.main(Array.empty)
    assertDoesNotThrow(start)

  /** Any application context sees the configurer, so environment variables are not a source of configuration. */
  @Test
  def configurerAppliesToAnyApplicationContext(): Unit =
    val context = ApplicationContext.run()
    try assertFalse(context.containsProperty("path"))
    finally context.close()
