import { Subscriber } from "java:com.tangosol.net.topic";
import { CoherenceTopicListener, CommitStrategy, Topic } from "java:io.micronaut.coherence.annotation";
import { Requires } from "java:io.micronaut.context.annotation";
import { OneObject } from "java:io.micronaut.context.typescript";
import { Singleton } from "java:jakarta.inject";
import { Product } from "../model/Product";

@Requires({ property: "spec.name", value: "MessagingTest" })
@OneObject
@Singleton
export class ManualCommitListener {
    private readonly products: Product[] = [];

    // tag::manual[]
    @CoherenceTopicListener({ commitStrategy: CommitStrategy.MANUAL })
    @Topic("products")
    receive(element: Subscriber.Element<Product>): void {
        this.products.push(element.getValue());  // ... process message ...
        // manually commit the element, without blocking the event loop
        element.commitAsync().then(result => {
            if (!result.isSuccess()) {
                console.error(`The message was not committed: ${result}`);
            }
        }, error => console.error("The commit failed", error));
    }
    // end::manual[]

    getProducts(): Product[] {
        return this.products;
    }
}
