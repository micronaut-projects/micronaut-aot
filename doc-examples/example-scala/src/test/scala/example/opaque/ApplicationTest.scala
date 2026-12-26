package example.opaque

import org.junit.jupiter.api.Assertions.assertDoesNotThrow
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.function.Executable

class ApplicationTest:

  @Test
  def applicationStartsWithOpaqueBuilderConfiguration(): Unit =
    val start: Executable = () => Application.main(Array.empty)
    assertDoesNotThrow(start)
