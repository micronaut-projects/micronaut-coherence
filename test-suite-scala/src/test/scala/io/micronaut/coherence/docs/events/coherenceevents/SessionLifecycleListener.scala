package io.micronaut.coherence.docs.events.coherenceevents

// tag::imports[]
import com.tangosol.net.Coherence
import com.tangosol.net.events.SessionLifecycleEvent
import io.micronaut.coherence.annotation.CoherenceEventListener
import io.micronaut.coherence.annotation.Name
import io.micronaut.coherence.annotation.Started
import io.micronaut.coherence.annotation.Stopped
import jakarta.inject.Singleton

import java.util.concurrent.CopyOnWriteArrayList
// end::imports[]
import io.micronaut.context.annotation.Requires

@Requires(property = "spec.name", value = "CoherenceEventsTest")
@Singleton
class SessionLifecycleListener:

  val events = CopyOnWriteArrayList[String]()

  // tag::all[]
  @CoherenceEventListener
  def onEvent(event: SessionLifecycleEvent): Unit =
    record("onEvent", event) // process the event
  // end::all[]

  // tag::types[]
  @CoherenceEventListener
  def onStartedOrStopped(@Started @Stopped event: SessionLifecycleEvent): Unit =
    record("onStartedOrStopped", event) // process the event
  // end::types[]

  // tag::name[]
  @CoherenceEventListener
  def onCustomersEvent(@Name("Customers") event: SessionLifecycleEvent): Unit =
    record("onCustomersEvent", event) // process the event
  // end::name[]

  // tag::defaultName[]
  @CoherenceEventListener
  def onDefaultEvent(@Name(Coherence.DEFAULT_NAME) event: SessionLifecycleEvent): Unit =
    record("onDefaultEvent", event) // process the event
  // end::defaultName[]

  private def record(listener: String, event: SessionLifecycleEvent): Unit =
    events.add(s"$listener:${event.getType}:${event.getSession.getName}")
