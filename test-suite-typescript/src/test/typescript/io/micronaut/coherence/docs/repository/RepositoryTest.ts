import { UUID } from "java:com.tangosol.util";
import { MicronautTest } from "java:io.micronaut.test.extensions.junit5.annotation";
import { Inject } from "java:jakarta.inject";
import { Assertions, Test } from "java:org.junit.jupiter.api";
import { Book } from "../model/Book";
import { BookRepository } from "./BookRepository";

@MicronautTest
export class RepositoryTest {
    @Inject private bookRepository!: BookRepository;

    @Test
    async testRepositories(): Promise<void> {
        const book = await this.bookRepository.save(new Book(new UUID(), "Micronaut in Action", 400));
        Assertions.assertEquals(1, await this.bookRepository.count());
        Assertions.assertTrue((await this.bookRepository.findById(book.uuid)).isPresent());
        const found = await this.bookRepository.findByTitleStartingWith("Micronaut");
        Assertions.assertEquals("Micronaut in Action", found.map(b => b.title).join());

        await this.bookRepository.deleteAll();
        Assertions.assertEquals(0, await this.bookRepository.count());
    }
}
