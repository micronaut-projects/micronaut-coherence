// tag::imports[]
import { UUID } from "java:com.tangosol.util";
import { AbstractCoherenceRepository } from "java:io.micronaut.coherence.data";
import { CoherenceRepository } from "java:io.micronaut.coherence.data.annotation";
import { Book } from "../model/Book";
// end::imports[]

// tag::clazz[]
@CoherenceRepository("book")
export abstract class CoherenceBookRepository extends AbstractCoherenceRepository<Book, UUID> {
}
// end::clazz[]
