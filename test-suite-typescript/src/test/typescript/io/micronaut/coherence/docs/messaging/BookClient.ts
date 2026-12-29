import { CoherencePublisher, Topic } from "java:io.micronaut.coherence.annotation";
import { Requires } from "java:io.micronaut.context.annotation";
import { Flux, Mono } from "java:reactor.core.publisher";
import { provided } from "micronaut";
import { Book } from "../model/Book";

@Requires({ property: "spec.name", value: "MessagingTest" })
@CoherencePublisher
export abstract class BookClient {

    // tag::mono[]
    @Topic("books")
    sendBook(book: Mono<Book>): Mono<Book> { return provided(); }
    // end::mono[]

    // tag::flux[]
    @Topic("books")
    sendBooks(books: AsyncIterable<Book>): AsyncIterable<Book> { return provided(); }
    // end::flux[]
}
