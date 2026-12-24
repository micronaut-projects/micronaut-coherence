package io.micronaut.coherence.docs.events.coherenceevents

// tag::imports[]
import com.tangosol.net.events.partition.UnsolicitedCommitEvent
import io.micronaut.coherence.annotation.CoherenceEventListener
import jakarta.inject.Singleton

import java.util.concurrent.CopyOnWriteArrayList
// end::imports[]
import io.micronaut.context.annotation.Requires

@Requires(property = "spec.name", value = "CoherenceEventsTest")
@Singleton
class UnsolicitedCommitListener:

  val events = CopyOnWriteArrayList[String]()

  // tag::all[]
  @CoherenceEventListener
  def onEvent(event: UnsolicitedCommitEvent): Unit =
    events.add(event.getType.toString) // process the event
  // end::all[]
