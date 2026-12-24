// tag::imports[]
import { Coherence } from "java:com.tangosol.net";
import { SessionLifecycleEvent } from "java:com.tangosol.net.events";
import { CoherenceEventListener, Name, Started, Stopped } from "java:io.micronaut.coherence.annotation";
import { Singleton } from "java:jakarta.inject";
// end::imports[]
import { Requires } from "java:io.micronaut.context.annotation";
import { OneObject } from "java:io.micronaut.context.typescript";

@Requires({ property: "spec.name", value: "CoherenceEventsTest" })
@OneObject
@Singleton
export class SessionLifecycleListener {
    private readonly events: string[] = [];

    getEvents(): string[] {
        return this.events;
    }

    // tag::all[]
    @CoherenceEventListener
    onEvent(event: SessionLifecycleEvent): void {
        this.record("onEvent", event);  // process the event
    }
    // end::all[]

    // tag::types[]
    @CoherenceEventListener
    onStartedOrStopped(@Started @Stopped event: SessionLifecycleEvent): void {
        this.record("onStartedOrStopped", event);  // process the event
    }
    // end::types[]

    // tag::name[]
    @CoherenceEventListener
    onCustomersEvent(@Name("Customers") event: SessionLifecycleEvent): void {
        this.record("onCustomersEvent", event);  // process the event
    }
    // end::name[]

    // tag::defaultName[]
    @CoherenceEventListener
    onDefaultEvent(@Name(Coherence.DEFAULT_NAME) event: SessionLifecycleEvent): void {
        this.record("onDefaultEvent", event);  // process the event
    }
    // end::defaultName[]

    private record(listener: string, event: SessionLifecycleEvent): void {
        this.events.push(`${listener}:${event.getType()}:${event.getSession().getName()}`);
    }
}
