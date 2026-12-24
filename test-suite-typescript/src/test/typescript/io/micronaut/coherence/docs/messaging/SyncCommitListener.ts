import { CoherenceTopicListener, CommitStrategy, Topic } from "java:io.micronaut.coherence.annotation";
import { Requires } from "java:io.micronaut.context.annotation";
import { OneObject } from "java:io.micronaut.context.typescript";
import { Singleton } from "java:jakarta.inject";
import { Product } from "../model/Product";

@Requires({ property: "spec.name", value: "MessagingTest" })
@OneObject
@Singleton
export class SyncCommitListener {
    private readonly products: Product[] = [];

    // tag::sync[]
    @CoherenceTopicListener({ commitStrategy: CommitStrategy.SYNC })
    @Topic("products")
    receive(product: Product): void {
        this.products.push(product);  // ... process message ...
    }
    // end::sync[]

    getProducts(): Product[] {
        return this.products;
    }
}
