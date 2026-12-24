// tag::imports[]
import { MapEvent } from "java:com.tangosol.util";
import { CoherenceEventListener, Inserted, MapName, PropertyExtractor } from "java:io.micronaut.coherence.annotation";
import { Singleton } from "java:jakarta.inject";
import type { JavaList, long } from "micronaut";
// end::imports[]
import { Requires } from "java:io.micronaut.context.annotation";
import { OneObject } from "java:io.micronaut.context.typescript";

@Requires({ property: "spec.name", value: "MapEventsTest" })
@OneObject
@Singleton
export class TransformedListener {
    private readonly customerIds: string[] = [];
    private readonly newOrders = new Map<long, string>();

    getCustomerIds(): string[] {
        return this.customerIds;
    }

    getNewOrders(): Map<long, string> {
        return this.newOrders;
    }

    // tag::extractor[]
    @CoherenceEventListener
    @PropertyExtractor("customerId")                        // <1>
    onOrder(
        @MapName("orders")                  // <2>
        event: MapEvent<string, string>): void {   // <3>
        this.customerIds.push(event.getNewValue());  // process event...
    }
    // end::extractor[]

    // tag::extractors[]
    @CoherenceEventListener
    @PropertyExtractor("customerId")                     // <1>
    @PropertyExtractor("orderId")
    onNewOrder(
        @Inserted                     // <2>
        @MapName("orders")
        event: MapEvent<string, JavaList<any>>): void {  // <3>
        const [customerId, orderId]: [string, long] = [...event.getNewValue()] as [string, long];  // <4>
        this.newOrders.set(orderId, customerId);
    }
    // end::extractors[]
}
