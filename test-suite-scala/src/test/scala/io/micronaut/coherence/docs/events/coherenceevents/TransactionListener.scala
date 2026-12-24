package io.micronaut.coherence.docs.events.coherenceevents

// tag::imports[]
import com.tangosol.net.events.partition.TransactionEvent
import io.micronaut.coherence.annotation.CoherenceEventListener
import io.micronaut.coherence.annotation.Committed
import io.micronaut.coherence.annotation.ServiceName
import jakarta.inject.Singleton

import java.util.concurrent.CopyOnWriteArrayList
// end::imports[]
import io.micronaut.context.annotation.Requires

@Requires(property = "spec.name", value = "CoherenceEventsTest")
@Singleton
class TransactionListener:

  val events = CopyOnWriteArrayList[String]()

  // tag::all[]
  @CoherenceEventListener
  def onEvent(event: TransactionEvent): Unit =
    record("onEvent", event) // process the event
  // end::all[]

  // tag::types[]
  @CoherenceEventListener
  def onCommitted(@Committed event: TransactionEvent): Unit =
    record("onCommitted", event) // process the event
  // end::types[]

  // tag::serviceName[]
  @CoherenceEventListener
  def onStorageServiceEvent(@ServiceName("StorageService") event: TransactionEvent): Unit =
    record("onStorageServiceEvent", event) // process the event
  // end::serviceName[]

  private def record(listener: String, event: TransactionEvent): Unit =
    events.add(s"$listener:${event.getType}")
