package io.micronaut.coherence.docs.events.coherenceevents

// tag::imports[]
import com.tangosol.net.events.partition.cache.CacheLifecycleEvent
import io.micronaut.coherence.annotation.CoherenceEventListener
import io.micronaut.coherence.annotation.Created
import io.micronaut.coherence.annotation.Destroyed
import io.micronaut.coherence.annotation.MapName
import io.micronaut.coherence.annotation.ScopeName
import io.micronaut.coherence.annotation.ServiceName
import jakarta.inject.Singleton

import java.util.concurrent.CopyOnWriteArrayList
// end::imports[]
import io.micronaut.context.annotation.Requires

@Requires(property = "spec.name", value = "CoherenceEventsTest")
@Singleton
class CacheLifecycleListener:

  val events = CopyOnWriteArrayList[String]()

  // tag::all[]
  @CoherenceEventListener
  def onEvent(event: CacheLifecycleEvent): Unit =
    record("onEvent", event) // process the event
  // end::all[]

  // tag::types[]
  @CoherenceEventListener
  def onCreatedOrDestroyed(@Created @Destroyed event: CacheLifecycleEvent): Unit =
    record("onCreatedOrDestroyed", event) // process the event
  // end::types[]

  // tag::mapName[]
  @CoherenceEventListener
  def onOrdersEvent(@MapName("orders") event: CacheLifecycleEvent): Unit =
    record("onOrdersEvent", event) // process the event
  // end::mapName[]

  // tag::serviceName[]
  @CoherenceEventListener
  def onStorageServiceEvent(@ServiceName("StorageService") event: CacheLifecycleEvent): Unit =
    record("onStorageServiceEvent", event) // process the event
  // end::serviceName[]

  // tag::sessionName[]
  @CoherenceEventListener
  def onBackEndEvent(@ScopeName("BackEnd") event: CacheLifecycleEvent): Unit =
    record("onBackEndEvent", event) // process the event
  // end::sessionName[]

  private def record(listener: String, event: CacheLifecycleEvent): Unit =
    events.add(s"$listener:${event.getType}:${event.getCacheName}")
