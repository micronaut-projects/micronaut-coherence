import { CoherenceTopicListener, CommitStrategy, Topic } from "java:io.micronaut.coherence.annotation";
import { Requires } from "java:io.micronaut.context.annotation";
import { OneObject } from "java:io.micronaut.context.typescript";
import { Singleton } from "java:jakarta.inject";
import { Product } from "../model/Product";

@Requires({ property: "spec.name", value: "MessagingTest" })
@OneObject
@Singleton
export class AsyncCommitListener {
    private readonly products: Product[] = [];

    // tag::async[]
    @CoherenceTopicListener({ commitStrategy: CommitStrategy.ASYNC })
    @Topic("products")
    receive(product: Product): void {
        this.products.push(product);  // ... process message ...
    }
    // end::async[]

    getProducts(): Product[] {
        return this.products;
    }
}
