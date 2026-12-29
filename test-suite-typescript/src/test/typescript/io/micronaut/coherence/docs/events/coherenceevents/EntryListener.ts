// tag::imports[]
import { EntryEvent } from "java:com.tangosol.net.events.partition.cache";
import { CoherenceEventListener, Inserted, MapName, Removed, ScopeName, ServiceName } from "java:io.micronaut.coherence.annotation";
import { Singleton } from "java:jakarta.inject";
// end::imports[]
import { Requires } from "java:io.micronaut.context.annotation";
import { OneObject } from "java:io.micronaut.context.typescript";

@Requires({ property: "spec.name", value: "CoherenceEventsTest" })
@OneObject
@Singleton
export class EntryListener {
    private readonly events: string[] = [];

    getEvents(): string[] {
        return this.events;
    }

    // tag::all[]
    @CoherenceEventListener
    onEvent(event: EntryEvent<any, any>): void {
        this.record("onEvent", event);  // process the event
    }
    // end::all[]

    // tag::types[]
    @CoherenceEventListener
    onInsertedOrRemoved(@Inserted @Removed event: EntryEvent<any, any>): void {
        this.record("onInsertedOrRemoved", event);  // process the event
    }
    // end::types[]

    // tag::mapName[]
    @CoherenceEventListener
    onOrdersEvent(@MapName("orders") event: EntryEvent<any, any>): void {
        this.record("onOrdersEvent", event);  // process the event
    }
    // end::mapName[]

    // tag::serviceName[]
    @CoherenceEventListener
    onStorageServiceEvent(@ServiceName("StorageService") event: EntryEvent<any, any>): void {
        this.record("onStorageServiceEvent", event);  // process the event
    }
    // end::serviceName[]

    // tag::sessionName[]
    @CoherenceEventListener
    onBackEndEvent(@ScopeName("BackEnd") event: EntryEvent<any, any>): void {
        this.record("onBackEndEvent", event);  // process the event
    }
    // end::sessionName[]

    private record(listener: string, event: EntryEvent<any, any>): void {
        this.events.push(`${listener}:${event.getType()}:${event.getKey()}`);
    }
}
