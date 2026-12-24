// tag::imports[]
import { CoherenceTopicListener, Topic } from "java:io.micronaut.coherence.annotation";
import { OneObject } from "java:io.micronaut.context.typescript";
// end::imports[]
import { Requires } from "java:io.micronaut.context.annotation";

@Requires({ property: "spec.name", value: "MessagingTest" })
// tag::clazz[]
@OneObject
@CoherenceTopicListener   // <1>
export class ProductListener {
    private readonly products: string[] = [];

    @Topic("my-products")   // <2>
    receive(product: string): void { // <3>
        console.info(`Got Product - ${product}`);
        this.products.push(product);
    }
    // end::clazz[]

    getProducts(): string[] {
        return this.products;
    }
    // tag::clazz[]
}
// end::clazz[]
