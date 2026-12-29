// tag::imports[]
import { LifecycleEvent } from "java:com.tangosol.net.events.application";
import { Activated, CoherenceEventListener, Disposing } from "java:io.micronaut.coherence.annotation";
import { Singleton } from "java:jakarta.inject";
// end::imports[]
import { Requires } from "java:io.micronaut.context.annotation";
import { OneObject } from "java:io.micronaut.context.typescript";

@Requires({ property: "spec.name", value: "CoherenceEventsTest" })
@OneObject
@Singleton
export class LifecycleListener {
    private readonly events: string[] = [];

    getEvents(): string[] {
        return this.events;
    }

    // tag::all[]
    @CoherenceEventListener
    onEvent(event: LifecycleEvent): void {
        this.record("onEvent", event);  // process the event
    }
    // end::all[]

    // tag::types[]
    @CoherenceEventListener
    onActivatedOrDisposing(@Activated @Disposing event: LifecycleEvent): void {
        this.record("onActivatedOrDisposing", event);  // process the event
    }
    // end::types[]

    private record(listener: string, event: LifecycleEvent): void {
        this.events.push(`${listener}:${event.getType()}`);
    }
}
