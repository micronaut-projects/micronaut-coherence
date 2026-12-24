package io.micronaut.coherence.docs.events.mapevents

// tag::imports[]
import com.tangosol.util.MapEvent
import io.micronaut.coherence.annotation.CoherenceEventListener
import io.micronaut.coherence.annotation.Deleted
import io.micronaut.coherence.annotation.Inserted
import io.micronaut.coherence.annotation.MapName
import jakarta.inject.Singleton

import java.util
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList
// end::imports[]
import io.micronaut.context.annotation.Requires

@Requires(property = "spec.name", value = "MapEventsTest")
@Singleton
class EventTypesListener:

  val events = ConcurrentHashMap[String, util.List[MapEvent[?, ?]]]()

  // tag::inserted[]
  @CoherenceEventListener
  def onInserted(
    @MapName("test")
    @Inserted // <1>
    event: MapEvent[String, String]
  ): Unit =
    record("onInserted", event) // process the event
  // end::inserted[]

  // tag::insertedDeleted[]
  @CoherenceEventListener
  def onInsertedOrDeleted(
    @MapName("test")
    @Inserted @Deleted // <1>
    event: MapEvent[String, String]
  ): Unit =
    record("onInsertedOrDeleted", event) // process the event
  // end::insertedDeleted[]

  // tag::all[]
  @CoherenceEventListener
  def onEvent(@MapName("test") event: MapEvent[String, String]): Unit =
    record("onEvent", event) // process the event
  // end::all[]

  private def record(listener: String, event: MapEvent[?, ?]): Unit =
    events.computeIfAbsent(listener, _ => CopyOnWriteArrayList()).add(event)

  def getEvents(listener: String): util.List[MapEvent[?, ?]] =
    events.getOrDefault(listener, util.List.of())
