// tag::imports[]
import { MapEvent } from "java:com.tangosol.util";
import { CoherenceEventListener, Deleted, Inserted, MapName } from "java:io.micronaut.coherence.annotation";
import { Singleton } from "java:jakarta.inject";
// end::imports[]
import { Requires } from "java:io.micronaut.context.annotation";
import { OneObject } from "java:io.micronaut.context.typescript";

@Requires({ property: "spec.name", value: "MapEventsTest" })
@OneObject
@Singleton
export class EventTypesListener {
    private readonly events = new Map<string, MapEvent<any, any>[]>();

    // tag::inserted[]
    @CoherenceEventListener
    onInserted(
        @MapName("test")
        @Inserted        // <1>
        event: MapEvent<string, string>): void {
        this.record("onInserted", event);  // process the event
    }
    // end::inserted[]

    // tag::insertedDeleted[]
    @CoherenceEventListener
    onInsertedOrDeleted(
        @MapName("test")
        @Inserted @Deleted       // <1>
        event: MapEvent<string, string>): void {
        this.record("onInsertedOrDeleted", event);  // process the event
    }
    // end::insertedDeleted[]

    // tag::all[]
    @CoherenceEventListener
    onEvent(@MapName("test") event: MapEvent<string, string>): void {
        this.record("onEvent", event);  // process the event
    }
    // end::all[]

    private record(listener: string, event: MapEvent<any, any>): void {
        this.events.set(listener, [...this.getEvents(listener), event]);
    }

    getEvents(listener: string): MapEvent<any, any>[] {
        return this.events.get(listener) ?? [];
    }
}
