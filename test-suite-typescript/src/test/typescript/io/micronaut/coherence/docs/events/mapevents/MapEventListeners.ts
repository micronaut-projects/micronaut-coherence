// tag::imports[]
import { MapEvent } from "java:com.tangosol.util";
import { CacheName, CoherenceEventListener, MapName, ServiceName, SessionName } from "java:io.micronaut.coherence.annotation";
import { Singleton } from "java:jakarta.inject";
import { Order } from "../../model/Order";
// end::imports[]
import { Requires } from "java:io.micronaut.context.annotation";
import { OneObject } from "java:io.micronaut.context.typescript";

@Requires({ property: "spec.name", value: "MapEventsTest" })
@OneObject
@Singleton
export class MapEventListeners {
    private readonly events = new Map<string, MapEvent<any, any>[]>();

    // tag::all[]
    @CoherenceEventListener
    onEvent(event: MapEvent<string, string>): void {
        this.record("onEvent", event);  // process the event
    }
    // end::all[]

    // tag::mapName[]
    @CoherenceEventListener
    onFooMapEvent(
        @MapName("foo")  // <1>
        event: MapEvent<string, string>): void {
        this.record("onFooMapEvent", event);  // process the event
    }
    // end::mapName[]

    // tag::cacheName[]
    @CoherenceEventListener
    onFooCacheEvent(
        @CacheName("foo")  // <1>
        event: MapEvent<string, string>): void {
        this.record("onFooCacheEvent", event);  // process the event
    }
    // end::cacheName[]

    // tag::serviceName[]
    @CoherenceEventListener
    onStorageFooEvent(
        @MapName("foo")
        @ServiceName("StorageService")  // <1>
        event: MapEvent<string, string>): void {
        this.record("onStorageFooEvent", event);  // process the event
    }
    // end::serviceName[]

    // tag::serviceOnly[]
    @CoherenceEventListener
    onStorageEvent(
        @ServiceName("StorageService")  // <1>
        event: MapEvent<string, string>): void {
        this.record("onStorageEvent", event);  // process the event
    }
    // end::serviceOnly[]

    // tag::allSessions[]
    @CoherenceEventListener
    onOrdersEvent(
        @MapName("orders")  // <1>
        event: MapEvent<string, Order>): void {
        this.record("onOrdersEvent", event);  // process the event
    }
    // end::allSessions[]

    // tag::sessionName[]
    @CoherenceEventListener
    onCustomerOrdersEvent(
        @MapName("orders")
        @SessionName("Customer")  // <1>
        event: MapEvent<string, Order>): void {
        this.record("onCustomerOrdersEvent", event);  // process the event
    }
    // end::sessionName[]

    // tag::sessionOnly[]
    @CoherenceEventListener
    onCustomerEvent(
        @SessionName("Customer")  // <1>
        event: MapEvent<string, Order>): void {
        this.record("onCustomerEvent", event);  // process the event
    }
    // end::sessionOnly[]

    // tag::routing[]
    @CoherenceEventListener
    onCustomerOrders(
        @SessionName("Customer")  // <1>
        @MapName("orders")
        event: MapEvent<string, Order>): void {
        this.record("onCustomerOrders", event);  // process the event
    }

    @CoherenceEventListener
    onCatalogOrders(
        @SessionName("Catalog")   // <2>
        @MapName("orders")
        event: MapEvent<string, Order>): void {
        this.record("onCatalogOrders", event);  // process the event
    }
    // end::routing[]

    private record(listener: string, event: MapEvent<any, any>): void {
        this.events.set(listener, [...this.getEvents(listener), event]);
    }

    getEvents(listener: string): MapEvent<any, any>[] {
        return this.events.get(listener) ?? [];
    }
}
