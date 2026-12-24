// tag::imports[]
import { TransferEvent } from "java:com.tangosol.net.events.partition";
import { Arrived, CoherenceEventListener, Lost, ServiceName } from "java:io.micronaut.coherence.annotation";
import { Singleton } from "java:jakarta.inject";
// end::imports[]
import { Requires } from "java:io.micronaut.context.annotation";
import { OneObject } from "java:io.micronaut.context.typescript";

@Requires({ property: "spec.name", value: "CoherenceEventsTest" })
@OneObject
@Singleton
export class TransferListener {
    private readonly events: string[] = [];

    getEvents(): string[] {
        return this.events;
    }

    // tag::all[]
    @CoherenceEventListener
    onEvent(event: TransferEvent): void {
        this.record("onEvent", event);  // process the event
    }
    // end::all[]

    // tag::arrived[]
    @CoherenceEventListener
    onArrived(@Arrived event: TransferEvent): void {
        const restored = event.getRemoteMember() === event.getLocalMember();
        this.record(restored ? "onRestored" : "onArrived", event);  // process the event
    }
    // end::arrived[]

    // tag::types[]
    @CoherenceEventListener
    onLost(@Lost event: TransferEvent): void {
        this.record("onLost", event);  // process the event
    }
    // end::types[]

    // tag::serviceName[]
    @CoherenceEventListener
    onStorageServiceEvent(@ServiceName("StorageService") event: TransferEvent): void {
        this.record("onStorageServiceEvent", event);  // process the event
    }
    // end::serviceName[]

    private record(listener: string, event: TransferEvent): void {
        this.events.push(`${listener}:${event.getType()}`);
    }
}
