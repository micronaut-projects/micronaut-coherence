package io.micronaut.coherence.docs.injection.maps

import com.tangosol.net.cache.ContinuousQueryCache
import io.micronaut.coherence.docs.model.Person
import io.micronaut.context.annotation.Property
import io.micronaut.test.extensions.junit5.annotation.MicronautTest
import jakarta.inject.Inject
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertInstanceOf
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

import java.util
import scala.compiletime.uninitialized
import scala.jdk.CollectionConverters.*

@Property(name = "spec.name", value = "NamedMapInjectionTest")
@MicronautTest
class NamedMapInjectionTest:

  @Inject
  var peopleService: PeopleService = uninitialized

  @Inject
  var someBean: SomeBean = uninitialized

  @Inject
  var catalogService: CatalogService = uninitialized

  @Inject
  var catalogController: CatalogController = uninitialized

  @Inject
  var asyncPeopleService: AsyncPeopleService = uninitialized

  @Inject
  var peopleViews: PeopleViews = uninitialized

  @Test
  def testInjectNamedMap(): Unit =
    assertEquals("people", peopleService.people.getName)
    assertEquals("people", peopleService.map.getName)
    assertEquals("people", someBean.map.getName)
    assertEquals("people", asyncPeopleService.map.getNamedMap.getName)

    peopleService.people.put("homer", Person("Homer", "Simpson", 39, "male"))

    assertEquals("Homer", peopleService.map.get("homer").firstName)
    assertEquals("Homer", someBean.map.get("homer").firstName)
    assertEquals("Homer", asyncPeopleService.map.get("homer").join().firstName)

  @Test
  def testInjectNamedMapFromSession(): Unit =
    val products = catalogService.map

    assertEquals("products", products.getName)
    assertEquals("products", catalogController.products.getName)
    assertEquals("Catalog", products.getService.getBackingMapManager.getCacheFactory.getScopeName)
    assertNotEquals(peopleService.people.getService, products.getService)

  @Test
  def testInjectViews(): Unit =
    val people = peopleService.people
    people.put("homer", Person("Homer", "Simpson", 39, "male"))
    people.put("marge", Person("Marge", "Simpson", 36, "female"))
    people.put("maggie", Person("Maggie", "Simpson", 1, "female"))
    people.put("ned", Person("Ned", "Flanders", 60, "male"))

    assertInstanceOf(classOf[ContinuousQueryCache[?, ?, ?]], peopleViews.map)
    assertEquals(4, peopleViews.map.size)
    assertEquals(3, peopleViews.simpsons.size)
    assertTrue(peopleViews.simpsons.values.asScala.forall(_.lastName == "Simpson"))
    assertEquals(util.Set.of("homer"), peopleViews.adultMaleSimpsons.keySet)
    assertEquals(4, peopleViews.ages.size)
    assertEquals(List(1, 36, 39, 60), peopleViews.ages.values.asScala.map(_.intValue).toList.sorted)
