package io.micronaut.coherence.docs.extractorbinding

import com.tangosol.net.NamedMap
import io.micronaut.coherence.annotation.Name
import io.micronaut.coherence.docs.model.Person
import io.micronaut.context.annotation.Property
import io.micronaut.test.extensions.junit5.annotation.MicronautTest
import jakarta.inject.Inject
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

import scala.compiletime.uninitialized

@Property(name = "spec.name", value = "ExtractorBindingTest")
@MicronautTest
class ExtractorBindingTest:

  @Inject
  @Name("people")
  var people: NamedMap[String, Person] = uninitialized

  @Inject
  var view: PersonAgeView = uninitialized

  @Test
  def testCustomExtractorBinding(): Unit =
    people.put("homer", Person("Homer", "Simpson", 39, "male"))
    people.put("bart", Person("Bart", "Simpson", 10, "male"))

    assertEquals(2, view.ages.size)
    assertEquals(39, view.ages.get("homer"))
    assertEquals(10, view.ages.get("bart"))
