// tag::imports[]
import { EntryProcessorEvent } from "java:com.tangosol.net.events.partition.cache";
import { CoherenceEventListener, Executed, MapName, ScopeName, ServiceName } from "java:io.micronaut.coherence.annotation";
import { Singleton } from "java:jakarta.inject";
// end::imports[]
import { Requires } from "java:io.micronaut.context.annotation";
import { OneObject } from "java:io.micronaut.context.typescript";

@Requires({ property: "spec.name", value: "CoherenceEventsTest" })
@OneObject
@Singleton
export class EntryProcessorListener {
    private readonly events: string[] = [];

    getEvents(): string[] {
        return this.events;
    }

    // tag::all[]
    @CoherenceEventListener
    onEvent(event: EntryProcessorEvent): void {
        this.record("onEvent", event);  // process the event
    }
    // end::all[]

    // tag::types[]
    @CoherenceEventListener
    onExecuted(@Executed event: EntryProcessorEvent): void {
        this.record("onExecuted", event);  // process the event
    }
    // end::types[]

    // tag::mapName[]
    @CoherenceEventListener
    onOrdersEvent(@MapName("orders") event: EntryProcessorEvent): void {
        this.record("onOrdersEvent", event);  // process the event
    }
    // end::mapName[]

    // tag::serviceName[]
    @CoherenceEventListener
    onStorageServiceEvent(@ServiceName("StorageService") event: EntryProcessorEvent): void {
        this.record("onStorageServiceEvent", event);  // process the event
    }
    // end::serviceName[]

    // tag::sessionName[]
    @CoherenceEventListener
    onBackEndEvent(@ScopeName("BackEnd") event: EntryProcessorEvent): void {
        this.record("onBackEndEvent", event);  // process the event
    }
    // end::sessionName[]

    private record(listener: string, event: EntryProcessorEvent): void {
        this.events.push(`${listener}:${event.getType()}:${event.getCacheName()}`);
    }
}
