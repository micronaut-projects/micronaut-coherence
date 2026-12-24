import { Session } from "java:com.tangosol.net";
import { UUID } from "java:com.tangosol.util";
import { MessagingHelper } from "java:io.micronaut.coherence.examples";
import { ApplicationContext } from "java:io.micronaut.context";
import { Property } from "java:io.micronaut.context.annotation";
import { MicronautTest } from "java:io.micronaut.test.extensions.junit5.annotation";
import { Inject } from "java:jakarta.inject";
import { Assertions, BeforeEach, Test } from "java:org.junit.jupiter.api";
import { Mono } from "java:reactor.core.publisher";
import type { int } from "micronaut";
import { eventually } from "../Eventually";
import { Book } from "../model/Book";
import { Product } from "../model/Product";
import { receive } from "../Receive";
import { AsyncCommitListener } from "./AsyncCommitListener";
import { BookClient } from "./BookClient";
import { ManualCommitListener } from "./ManualCommitListener";
import { ProductClient } from "./ProductClient";
import { ProductElementListener } from "./ProductElementListener";
import { ProductListener } from "./ProductListener";
import { SyncCommitListener } from "./SyncCommitListener";

@Property({ name: "spec.name", value: "MessagingTest" })
@MicronautTest
export class MessagingTest {
    @Inject private applicationContext!: ApplicationContext;
    @Inject private session!: Session;
    @Inject private bookClient!: BookClient;
    @Inject private productListener!: ProductListener;
    @Inject private productElementListener!: ProductElementListener;
    @Inject private syncCommitListener!: SyncCommitListener;
    @Inject private asyncCommitListener!: AsyncCommitListener;
    @Inject private manualCommitListener!: ManualCommitListener;

    @BeforeEach
    async awaitSubscribers(): Promise<void> {
        const { applicationContext } = this;
        await eventually(() => MessagingHelper.isSubscribed(applicationContext), 60);
    }

    @Test
    async testPublisherAndListener(): Promise<void> {
        const { applicationContext, productListener } = this;
        // tag::usage[]
        const client = applicationContext.getBean(ProductClient);
        await client.sendProduct("Blue Trainers");
        // end::usage[]
        await client.sendProductTo("my-products", "Red Trainers");
        await eventually(() => productListener.getProducts().length >= 2);
        Assertions.assertEquals("Blue Trainers,Red Trainers", productListener.getProducts().join());
    }

    @Test
    async testReactivePublisher(): Promise<void> {
        const subscriber = this.session.getTopic<Book>("books").createSubscriber();

        const sent = await this.bookClient.sendBook(Mono.just(new Book(new UUID(), "Micronaut in Action", 400)));
        Assertions.assertEquals("Micronaut in Action", sent!.title);
        Assertions.assertEquals("Micronaut in Action", (await receive(subscriber)).title);

        const titles: string[] = [];
        for await (const book of this.bookClient.sendBooks(books())) {
            titles.push(book.title);
        }
        Assertions.assertEquals("One,Two", titles.join());
        Assertions.assertEquals("One", (await receive(subscriber)).title);
        Assertions.assertEquals("Two", (await receive(subscriber)).title);
    }

    @Test
    async testCommitStrategies(): Promise<void> {
        const { productElementListener, syncCommitListener, asyncCommitListener, manualCommitListener } = this;
        const publisher = this.session.getTopic<Product>("products").createPublisher();
        await publisher.publish(new Product("Trainers", "Acme", 3));

        await eventually(() => productElementListener.getElements().length === 1);
        Assertions.assertEquals("Trainers", productElementListener.getElements()[0].getValue().name);
        await eventually(() => syncCommitListener.getProducts().length === 1);
        await eventually(() => asyncCommitListener.getProducts().length === 1);
        await eventually(() => manualCommitListener.getProducts().length === 1);
    }

    @Test
    async testForwarding(): Promise<void> {
        const quantities = this.session.getTopic<int>("product-quantities").createSubscriber();
        const publisher = this.session.getTopic<Product>("awesome-products").createPublisher();
        await publisher.publish(new Product("Trainers", "Acme", 7));

        // both listeners forward the quantity of the product
        Assertions.assertEquals(7, await receive(quantities));
        Assertions.assertEquals(7, await receive(quantities));
    }
}

async function* books(): AsyncIterable<Book> {
    yield new Book(new UUID(), "One", 1);
    yield new Book(new UUID(), "Two", 2);
}
