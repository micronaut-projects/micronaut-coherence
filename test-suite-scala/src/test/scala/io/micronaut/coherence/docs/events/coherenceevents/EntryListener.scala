package io.micronaut.coherence.docs.events.coherenceevents

// tag::imports[]
import com.tangosol.net.events.partition.cache.EntryEvent
import io.micronaut.coherence.annotation.CoherenceEventListener
import io.micronaut.coherence.annotation.Inserted
import io.micronaut.coherence.annotation.MapName
import io.micronaut.coherence.annotation.Removed
import io.micronaut.coherence.annotation.ScopeName
import io.micronaut.coherence.annotation.ServiceName
import jakarta.inject.Singleton

import java.util.concurrent.CopyOnWriteArrayList
// end::imports[]
import io.micronaut.context.annotation.Requires

@Requires(property = "spec.name", value = "CoherenceEventsTest")
@Singleton
class EntryListener:

  val events = CopyOnWriteArrayList[String]()

  // tag::all[]
  @CoherenceEventListener
  def onEvent(event: EntryEvent[?, ?]): Unit =
    record("onEvent", event) // process the event
  // end::all[]

  // tag::types[]
  @CoherenceEventListener
  def onInsertedOrRemoved(@Inserted @Removed event: EntryEvent[?, ?]): Unit =
    record("onInsertedOrRemoved", event) // process the event
  // end::types[]

  // tag::mapName[]
  @CoherenceEventListener
  def onOrdersEvent(@MapName("orders") event: EntryEvent[?, ?]): Unit =
    record("onOrdersEvent", event) // process the event
  // end::mapName[]

  // tag::serviceName[]
  @CoherenceEventListener
  def onStorageServiceEvent(@ServiceName("StorageService") event: EntryEvent[?, ?]): Unit =
    record("onStorageServiceEvent", event) // process the event
  // end::serviceName[]

  // tag::sessionName[]
  @CoherenceEventListener
  def onBackEndEvent(@ScopeName("BackEnd") event: EntryEvent[?, ?]): Unit =
    record("onBackEndEvent", event) // process the event
  // end::sessionName[]

  private def record(listener: String, event: EntryEvent[?, ?]): Unit =
    events.add(s"$listener:${event.getType}:${event.getKey}")
