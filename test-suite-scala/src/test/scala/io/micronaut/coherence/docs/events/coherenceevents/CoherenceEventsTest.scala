package io.micronaut.coherence.docs.events.coherenceevents

import com.tangosol.net.Session
import com.tangosol.util.processor.ExtractorProcessor
import io.micronaut.coherence.annotation.Name
import io.micronaut.coherence.docs.Waiting.awaitTrue
import io.micronaut.coherence.docs.model.Order
import io.micronaut.coherence.docs.model.Person
import io.micronaut.context.annotation.Property
import io.micronaut.test.extensions.junit5.annotation.MicronautTest
import jakarta.inject.Inject
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

import java.util
import scala.compiletime.uninitialized
import scala.jdk.CollectionConverters.*

@Property(name = "spec.name", value = "CoherenceEventsTest")
@MicronautTest
class CoherenceEventsTest:

  @Inject
  var session: Session = uninitialized

  @Inject
  @Name("BackEnd")
  var backEndSession: Session = uninitialized

  @Inject
  var cacheLifecycleListener: CacheLifecycleListener = uninitialized

  @Inject
  var coherenceLifecycleListener: CoherenceLifecycleListener = uninitialized

  @Inject
  var entryListener: EntryListener = uninitialized

  @Inject
  var entryProcessorListener: EntryProcessorListener = uninitialized

  @Inject
  var lifecycleListener: LifecycleListener = uninitialized

  @Inject
  var sessionLifecycleListener: SessionLifecycleListener = uninitialized

  @Inject
  var transactionListener: TransactionListener = uninitialized

  @Inject
  var transferListener: TransferListener = uninitialized

  @Inject
  var unsolicitedCommitListener: UnsolicitedCommitListener = uninitialized

  @Test
  def testCoherenceEvents(): Unit =
    val orders = session.getMap[String, Order]("orders")
    val people = backEndSession.getMap[String, Person]("people")

    orders.put("1", Order(1, "homer", "AB1234"))
    assertEquals("homer", orders.invoke("1", ExtractorProcessor[String, Order, Order, String]("getCustomerId")))
    orders.remove("1")
    people.put("homer", Person("Homer", "Simpson", 39, "male"))
    orders.destroy()

    // cacheLifecycleEvent.adoc
    awaitEvents(cacheLifecycleListener.events, "onEvent:CREATED:orders", "onEvent:DESTROYED:orders",
      "onCreatedOrDestroyed:CREATED:orders", "onCreatedOrDestroyed:DESTROYED:orders",
      "onOrdersEvent:CREATED:orders", "onStorageServiceEvent:CREATED:orders", "onBackEndEvent:CREATED:people")
    assertFalse(cacheLifecycleListener.events.contains("onOrdersEvent:CREATED:people"))
    assertFalse(cacheLifecycleListener.events.contains("onBackEndEvent:CREATED:orders"))

    // coherenceLifecycleEvent.adoc
    awaitEvents(coherenceLifecycleListener.events, "onEvent:STARTED", "onStartedOrStopped:STARTED", "onDefaultEvent:STARTED")
    assertFalse(coherenceLifecycleListener.events.contains("onStartedOrStopped:STARTING"))
    assertFalse(coherenceLifecycleListener.events.asScala.exists(_.startsWith("onCustomersEvent")))

    // entryEvent.adoc
    awaitEvents(entryListener.events, "onEvent:INSERTING:1", "onEvent:INSERTED:1", "onEvent:REMOVED:1",
      "onInsertedOrRemoved:INSERTED:1", "onInsertedOrRemoved:REMOVED:1",
      "onOrdersEvent:INSERTED:1", "onStorageServiceEvent:INSERTED:1", "onBackEndEvent:INSERTED:homer")
    assertFalse(entryListener.events.contains("onInsertedOrRemoved:INSERTING:1"))
    assertFalse(entryListener.events.contains("onOrdersEvent:INSERTED:homer"))

    // entryProcessorEvent.adoc
    awaitEvents(entryProcessorListener.events, "onEvent:EXECUTING:orders", "onEvent:EXECUTED:orders",
      "onExecuted:EXECUTED:orders", "onOrdersEvent:EXECUTED:orders", "onStorageServiceEvent:EXECUTED:orders")
    assertFalse(entryProcessorListener.events.contains("onExecuted:EXECUTING:orders"))
    assertFalse(entryProcessorListener.events.asScala.exists(_.startsWith("onBackEndEvent")))

    // lifecycleEvent.adoc
    awaitEvents(lifecycleListener.events, "onEvent:ACTIVATED", "onActivatedOrDisposing:ACTIVATED")
    assertFalse(lifecycleListener.events.contains("onActivatedOrDisposing:ACTIVATING"))

    // sessionLifecycleEvent.adoc
    awaitEvents(sessionLifecycleListener.events, "onEvent:STARTED:Customers", "onStartedOrStopped:STARTED:Customers",
      "onCustomersEvent:STARTED:Customers", "onDefaultEvent:STARTED:")
    assertFalse(sessionLifecycleListener.events.contains("onCustomersEvent:STARTED:Catalog"))

    // transactionEvent.adoc
    awaitEvents(transactionListener.events, "onEvent:COMMITTING", "onEvent:COMMITTED", "onCommitted:COMMITTED",
      "onStorageServiceEvent:COMMITTED")
    assertFalse(transactionListener.events.contains("onCommitted:COMMITTING"))

    // transferEvent.adoc
    awaitEvents(transferListener.events, "onEvent:ASSIGNED", "onStorageServiceEvent:ASSIGNED")
    assertFalse(transferListener.events.asScala.exists(_.startsWith("onLost")))

    // unsolicitedCommitEvent.adoc
    assertTrue(unsolicitedCommitListener.events.isEmpty)

  private def awaitEvents(events: util.List[String], expected: String*): Unit =
    awaitTrue(events.containsAll(expected.asJava))
    assertEquals(Set.empty, expected.toSet -- events.asScala, s"Missing in $events")
