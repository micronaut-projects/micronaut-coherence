// tag::imports[]
import { UnsolicitedCommitEvent } from "java:com.tangosol.net.events.partition";
import { CoherenceEventListener } from "java:io.micronaut.coherence.annotation";
import { Singleton } from "java:jakarta.inject";
// end::imports[]
import { Requires } from "java:io.micronaut.context.annotation";
import { OneObject } from "java:io.micronaut.context.typescript";

@Requires({ property: "spec.name", value: "CoherenceEventsTest" })
@OneObject
@Singleton
export class UnsolicitedCommitListener {
    private readonly events: string[] = [];

    getEvents(): string[] {
        return this.events;
    }

    // tag::all[]
    @CoherenceEventListener
    onEvent(event: UnsolicitedCommitEvent): void {
        this.events.push(`${event.getType()}`);  // process the event
    }
    // end::all[]
}
