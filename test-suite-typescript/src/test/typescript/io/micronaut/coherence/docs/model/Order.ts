import { Introspected } from "java:io.micronaut.core.annotation";
import { Serializable } from "java:java.io";
import type { long } from "micronaut";

@Introspected
export class Order implements Serializable {
    constructor(
        public orderId: long,
        public customerId: string,
        public productId: string) {
    }
}
