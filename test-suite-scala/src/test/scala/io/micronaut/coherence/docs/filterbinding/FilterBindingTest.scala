package io.micronaut.coherence.docs.filterbinding

import com.tangosol.net.NamedMap
import io.micronaut.coherence.annotation.Name
import io.micronaut.coherence.docs.model.Person
import io.micronaut.context.annotation.Property
import io.micronaut.test.extensions.junit5.annotation.MicronautTest
import jakarta.inject.Inject
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

import java.util
import scala.compiletime.uninitialized

@Property(name = "spec.name", value = "FilterBindingTest")
@MicronautTest
class FilterBindingTest:

  @Inject
  @Name("people")
  var people: NamedMap[String, Person] = uninitialized

  @Inject
  var view: AdultMalesView = uninitialized

  @Test
  def testCustomFilterBinding(): Unit =
    people.put("homer", Person("Homer", "Simpson", 39, "male"))
    people.put("marge", Person("Marge", "Simpson", 36, "female"))
    people.put("bart", Person("Bart", "Simpson", 10, "male"))
    people.put("lisa", Person("Lisa", "Simpson", 8, "female"))

    assertEquals(util.Set.of("homer"), view.adultMales.keySet)
    assertEquals(util.Set.of("marge"), view.adultFemales.keySet)
