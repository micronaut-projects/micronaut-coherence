// tag::imports[]
import { UUID } from "java:com.tangosol.util";
import { CoherenceRepository } from "java:io.micronaut.coherence.data.annotation";
import { CrudRepository } from "java:io.micronaut.data.repository";
import { Book } from "../model/Book";
// end::imports[]

// tag::clazz[]
export interface BookRepository extends CrudRepository<Book, UUID> {
}

@CoherenceRepository("book")
export abstract class BookRepository {

    abstract findByTitleStartingWith(keyword: string): Promise<Book[]>;
}
// end::clazz[]
