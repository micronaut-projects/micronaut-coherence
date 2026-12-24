package io.micronaut.coherence.docs.events.coherenceevents

// tag::imports[]
import com.tangosol.net.events.partition.TransferEvent
import io.micronaut.coherence.annotation.Arrived
import io.micronaut.coherence.annotation.CoherenceEventListener
import io.micronaut.coherence.annotation.Lost
import io.micronaut.coherence.annotation.ServiceName
import jakarta.inject.Singleton

import java.util.concurrent.CopyOnWriteArrayList
// end::imports[]
import io.micronaut.context.annotation.Requires

@Requires(property = "spec.name", value = "CoherenceEventsTest")
@Singleton
class TransferListener:

  val events = CopyOnWriteArrayList[String]()

  // tag::all[]
  @CoherenceEventListener
  def onEvent(event: TransferEvent): Unit =
    record("onEvent", event) // process the event
  // end::all[]

  // tag::arrived[]
  @CoherenceEventListener
  def onArrived(@Arrived event: TransferEvent): Unit =
    val restored = event.getRemoteMember == event.getLocalMember
    record(if restored then "onRestored" else "onArrived", event) // process the event
  // end::arrived[]

  // tag::types[]
  @CoherenceEventListener
  def onLost(@Lost event: TransferEvent): Unit =
    record("onLost", event) // process the event
  // end::types[]

  // tag::serviceName[]
  @CoherenceEventListener
  def onStorageServiceEvent(@ServiceName("StorageService") event: TransferEvent): Unit =
    record("onStorageServiceEvent", event) // process the event
  // end::serviceName[]

  private def record(listener: String, event: TransferEvent): Unit =
    events.add(s"$listener:${event.getType}")
