import { Extractors, Filters, UUID } from "java:com.tangosol.util";
import { MicronautTest } from "java:io.micronaut.test.extensions.junit5.annotation";
import { Inject } from "java:jakarta.inject";
import { Assertions, Test } from "java:org.junit.jupiter.api";
import { Book } from "../model/Book";
import { BookRepository } from "./BookRepository";
import { CoherenceAsyncBookRepository } from "./CoherenceAsyncBookRepository";
import { CoherenceBookRepository } from "./CoherenceBookRepository";

@MicronautTest
export class RepositoryTest {
    @Inject private bookRepository!: BookRepository;
    @Inject private coherenceBookRepository!: CoherenceBookRepository;
    @Inject private coherenceAsyncBookRepository!: CoherenceAsyncBookRepository;

    @Test
    async testRepositories(): Promise<void> {
        const book = await this.bookRepository.save(new Book(new UUID(), "Micronaut in Action", 400));
        Assertions.assertEquals(1, await this.bookRepository.count());
        Assertions.assertTrue((await this.bookRepository.findById(book.uuid)).isPresent());
        const found = await this.bookRepository.findByTitleStartingWith("Micronaut");
        Assertions.assertEquals("Micronaut in Action", found.map(b => b.title).join());

        // the Coherence repositories expose the Coherence API, for example filters, on the same "book" cache
        Assertions.assertEquals(1, this.coherenceBookRepository.count());
        const longBooks = this.coherenceBookRepository.getAll(Filters.greater(Extractors.extract("pages"), 100));
        Assertions.assertEquals(`${book.uuid}`, [...longBooks].map(b => `${b.uuid}`).join());
        const longerBooks = this.coherenceBookRepository.getAll(Filters.greater(Extractors.extract("pages"), 400));
        Assertions.assertEquals(0, [...longerBooks].length);
        Assertions.assertEquals(1, await this.coherenceAsyncBookRepository.count());

        await this.bookRepository.deleteAll();
        Assertions.assertEquals(0, this.coherenceBookRepository.count());
    }
}
