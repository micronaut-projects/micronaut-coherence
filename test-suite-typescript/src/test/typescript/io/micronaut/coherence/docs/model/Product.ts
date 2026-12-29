import { Introspected } from "java:io.micronaut.core.annotation";
import { Serializable } from "java:java.io";
import type { int } from "micronaut";

@Introspected
export class Product implements Serializable {
    constructor(
        public name: string,
        public brand: string,
        public quantity: int) {
    }
}
