import { Subscriber } from "java:com.tangosol.net.topic";
import { CoherenceTopicListener, Topic } from "java:io.micronaut.coherence.annotation";
import { Requires } from "java:io.micronaut.context.annotation";
import { OneObject } from "java:io.micronaut.context.typescript";
import { Singleton } from "java:jakarta.inject";
import { Product } from "../model/Product";

@Requires({ property: "spec.name", value: "MessagingTest" })
@OneObject
@Singleton
export class ProductElementListener {
    private readonly elements: Subscriber.Element<Product>[] = [];

    // tag::element[]
    @CoherenceTopicListener
    @Topic("products")
    receive(product: Subscriber.Element<Product>): void {
        this.elements.push(product);  // ... process message ...
    }
    // end::element[]

    getElements(): Subscriber.Element<Product>[] {
        return this.elements;
    }
}
