import { UUID } from "java:com.tangosol.util";
import { Id, MappedEntity } from "java:io.micronaut.data.annotation";
import { Serializable } from "java:java.io";
import type { int } from "micronaut";

@MappedEntity
export class Book implements Serializable {
    constructor(
        @Id readonly uuid: UUID,
        readonly title: string,
        readonly pages: int) {
    }
}
