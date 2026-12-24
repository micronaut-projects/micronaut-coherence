package io.micronaut.coherence.docs.events.mapevents

import com.tangosol.net.Session
import io.micronaut.coherence.annotation.Name
import io.micronaut.coherence.docs.Waiting.awaitEquals
import io.micronaut.coherence.docs.events.EventsHelper
import io.micronaut.coherence.docs.model.Order
import io.micronaut.coherence.docs.model.Person
import io.micronaut.context.annotation.Property
import io.micronaut.test.extensions.junit5.annotation.MicronautTest
import jakarta.inject.Inject
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

import scala.compiletime.uninitialized
import scala.jdk.CollectionConverters.*

@Property(name = "spec.name", value = "MapEventsTest")
@MicronautTest
class MapEventsTest:

  @Inject
  var session: Session = uninitialized

  @Inject
  @Name("Customer")
  var customerSession: Session = uninitialized

  @Inject
  @Name("Catalog")
  var catalogSession: Session = uninitialized

  @Inject
  var personController: PersonController = uninitialized

  @Inject
  var listeners: MapEventListeners = uninitialized

  @Inject
  var eventTypesListener: EventTypesListener = uninitialized

  @Inject
  var filteredListener: FilteredListener = uninitialized

  @Inject
  var transformedListener: TransformedListener = uninitialized

  @Test
  def testMapEvents(): Unit =
    val people = session.getMap[String, Person]("people")
    val foo = session.getMap[String, String]("foo")
    val test = session.getMap[String, String]("test")
    val orders = session.getMap[String, Order]("orders")
    val customerOrders = customerSession.getMap[String, Order]("orders")
    val catalogOrders = catalogSession.getMap[String, Order]("orders")

    // the listeners are registered asynchronously when the caches are created
    EventsHelper.awaitListeners(people, 2)
    EventsHelper.awaitListeners(foo, 1)
    EventsHelper.awaitListeners(test, 1)
    EventsHelper.awaitListeners(orders, 1)
    EventsHelper.awaitListeners(customerOrders, 1)
    EventsHelper.awaitListeners(catalogOrders, 1)

    people.put("homer", Person("Homer", "Simpson", 39, "male"))
    people.put("bart", Person("Bart", "Simpson", 10, "male"))
    foo.put("a", "b")
    test.put("a", "1")
    test.put("a", "2")
    test.remove("a")
    orders.put("1", Order(1, "homer", "AB1234"))
    customerOrders.put("2", Order(2, "marge", "AB1234"))
    catalogOrders.put("3", Order(3, "lisa", "AB1234"))

    // events.adoc / mapEvents.adoc
    awaitEquals(2)(personController.newPeople.size)
    awaitEquals(1)(listeners.getEvents("onFooMapEvent").size)
    awaitEquals(1)(listeners.getEvents("onFooCacheEvent").size)
    awaitEquals(1)(listeners.getEvents("onStorageFooEvent").size)
    awaitEquals(3)(listeners.getEvents("onOrdersEvent").size)
    awaitEquals(1)(listeners.getEvents("onCustomerOrdersEvent").size)
    awaitEquals(1)(listeners.getEvents("onCustomerEvent").size)
    awaitEquals(1)(listeners.getEvents("onCustomerOrders").size)
    awaitEquals(1)(listeners.getEvents("onCatalogOrders").size)
    assertEquals("2", listeners.getEvents("onCustomerOrders").get(0).getKey)
    assertEquals("3", listeners.getEvents("onCatalogOrders").get(0).getKey)
    assertTrue(listeners.getEvents("onEvent").size >= 9)
    assertTrue(listeners.getEvents("onStorageEvent").size >= 7)

    // eventTypes.adoc
    awaitEquals(1)(eventTypesListener.getEvents("onInserted").size)
    awaitEquals(2)(eventTypesListener.getEvents("onInsertedOrDeleted").size)
    awaitEquals(3)(eventTypesListener.getEvents("onEvent").size)

    // filteringEvents.adoc
    awaitEquals(1)(filteredListener.adults.size)
    assertEquals("homer", filteredListener.adults.get(0).getKey)

    // transformingEvents.adoc
    // the "orders" maps of all sessions are observed
    awaitEquals(List("homer", "lisa", "marge"))(transformedListener.customerIds.asScala.toList.sorted)
    awaitEquals(Map(1L -> "homer", 2L -> "marge", 3L -> "lisa"))(transformedListener.newOrders.asScala.toMap)
