// tag::imports[]
import { CoherenceTopicListener, Topic } from "java:io.micronaut.coherence.annotation";
import { SendTo } from "java:io.micronaut.messaging.annotation";
import type { int } from "micronaut";
import { Product } from "../model/Product";
// end::imports[]
import { Requires } from "java:io.micronaut.context.annotation";

@Requires({ property: "spec.name", value: "MessagingTest" })
// tag::clazz[]
@CoherenceTopicListener
export class ReactiveProductQuantityListener {

    @Topic("awesome-products")       // <1>
    @SendTo("product-quantities")    // <2>
    async *receiveProduct(products: AsyncIterable<Product>): AsyncIterable<int> {
        for await (const product of products) {
            console.info(`Got Product - ${product.name} by ${product.brand}`);
            yield product.quantity;  // <3>
        }
    }
}
// end::clazz[]
