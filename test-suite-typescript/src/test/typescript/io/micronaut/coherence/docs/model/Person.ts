import { Introspected } from "java:io.micronaut.core.annotation";
import { Serializable } from "java:java.io";
import type { int } from "micronaut";

@Introspected
export class Person implements Serializable {
    constructor(
        public firstName: string,
        public lastName: string,
        public age: int,
        public gender: string) {
    }
}
