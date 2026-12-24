// tag::imports[]
import { TransactionEvent } from "java:com.tangosol.net.events.partition";
import { CoherenceEventListener, Committed, ServiceName } from "java:io.micronaut.coherence.annotation";
import { Singleton } from "java:jakarta.inject";
// end::imports[]
import { Requires } from "java:io.micronaut.context.annotation";
import { OneObject } from "java:io.micronaut.context.typescript";

@Requires({ property: "spec.name", value: "CoherenceEventsTest" })
@OneObject
@Singleton
export class TransactionListener {
    private readonly events: string[] = [];

    getEvents(): string[] {
        return this.events;
    }

    // tag::all[]
    @CoherenceEventListener
    onEvent(event: TransactionEvent): void {
        this.record("onEvent", event);  // process the event
    }
    // end::all[]

    // tag::types[]
    @CoherenceEventListener
    onCommitted(@Committed event: TransactionEvent): void {
        this.record("onCommitted", event);  // process the event
    }
    // end::types[]

    // tag::serviceName[]
    @CoherenceEventListener
    onStorageServiceEvent(@ServiceName("StorageService") event: TransactionEvent): void {
        this.record("onStorageServiceEvent", event);  // process the event
    }
    // end::serviceName[]

    private record(listener: string, event: TransactionEvent): void {
        this.events.push(`${listener}:${event.getType()}`);
    }
}
