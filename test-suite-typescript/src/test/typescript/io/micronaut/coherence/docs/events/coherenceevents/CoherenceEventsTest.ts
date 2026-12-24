import { Session } from "java:com.tangosol.net";
import { ExtractorProcessor } from "java:com.tangosol.util.processor";
import { Name } from "java:io.micronaut.coherence.annotation";
import { Property } from "java:io.micronaut.context.annotation";
import { MicronautTest } from "java:io.micronaut.test.extensions.junit5.annotation";
import { Inject } from "java:jakarta.inject";
import { Assertions, Test } from "java:org.junit.jupiter.api";
import { eventually } from "../../Eventually";
import { Order } from "../../model/Order";
import { Person } from "../../model/Person";
import { CacheLifecycleListener } from "./CacheLifecycleListener";
import { CoherenceLifecycleListener } from "./CoherenceLifecycleListener";
import { EntryListener } from "./EntryListener";
import { EntryProcessorListener } from "./EntryProcessorListener";
import { LifecycleListener } from "./LifecycleListener";
import { SessionLifecycleListener } from "./SessionLifecycleListener";
import { TransactionListener } from "./TransactionListener";
import { TransferListener } from "./TransferListener";
import { UnsolicitedCommitListener } from "./UnsolicitedCommitListener";

@Property({ name: "spec.name", value: "CoherenceEventsTest" })
@MicronautTest
export class CoherenceEventsTest {
    @Inject private session!: Session;
    @Inject @Name("BackEnd") private backEndSession!: Session;
    @Inject private cacheLifecycleListener!: CacheLifecycleListener;
    @Inject private coherenceLifecycleListener!: CoherenceLifecycleListener;
    @Inject private entryListener!: EntryListener;
    @Inject private entryProcessorListener!: EntryProcessorListener;
    @Inject private lifecycleListener!: LifecycleListener;
    @Inject private sessionLifecycleListener!: SessionLifecycleListener;
    @Inject private transactionListener!: TransactionListener;
    @Inject private transferListener!: TransferListener;
    @Inject private unsolicitedCommitListener!: UnsolicitedCommitListener;

    @Test
    async testCoherenceEvents(): Promise<void> {
        const orders = this.session.getMap<string, Order>("orders");
        const people = this.backEndSession.getMap<string, Person>("people");

        await orders.async().put("1", new Order(1, "homer", "AB1234"));
        Assertions.assertEquals("homer", await orders.async().invoke("1", new ExtractorProcessor("getCustomerId")));
        await orders.async().remove("1");
        await people.async().put("homer", new Person("Homer", "Simpson", 39, "male"));
        orders.destroy();

        // cacheLifecycleEvent.adoc
        let events = await seen(this.cacheLifecycleListener, "onEvent:CREATED:orders", "onEvent:DESTROYED:orders",
            "onCreatedOrDestroyed:CREATED:orders", "onCreatedOrDestroyed:DESTROYED:orders",
            "onOrdersEvent:CREATED:orders", "onStorageServiceEvent:CREATED:orders", "onBackEndEvent:CREATED:people");
        Assertions.assertFalse(events.includes("onOrdersEvent:CREATED:people"));
        Assertions.assertFalse(events.includes("onBackEndEvent:CREATED:orders"));

        // coherenceLifecycleEvent.adoc
        events = await seen(this.coherenceLifecycleListener, "onEvent:STARTED", "onStartedOrStopped:STARTED", "onDefaultEvent:STARTED");
        Assertions.assertFalse(events.includes("onStartedOrStopped:STARTING"));
        Assertions.assertFalse(events.some(e => e.startsWith("onCustomersEvent")));

        // entryEvent.adoc
        events = await seen(this.entryListener, "onEvent:INSERTING:1", "onEvent:INSERTED:1", "onEvent:REMOVED:1",
            "onInsertedOrRemoved:INSERTED:1", "onInsertedOrRemoved:REMOVED:1",
            "onOrdersEvent:INSERTED:1", "onStorageServiceEvent:INSERTED:1", "onBackEndEvent:INSERTED:homer");
        Assertions.assertFalse(events.includes("onInsertedOrRemoved:INSERTING:1"));
        Assertions.assertFalse(events.includes("onOrdersEvent:INSERTED:homer"));

        // entryProcessorEvent.adoc
        events = await seen(this.entryProcessorListener, "onEvent:EXECUTING:orders", "onEvent:EXECUTED:orders",
            "onExecuted:EXECUTED:orders", "onOrdersEvent:EXECUTED:orders", "onStorageServiceEvent:EXECUTED:orders");
        Assertions.assertFalse(events.includes("onExecuted:EXECUTING:orders"));
        Assertions.assertFalse(events.some(e => e.startsWith("onBackEndEvent") && e.endsWith(":orders")));

        // lifecycleEvent.adoc
        events = await seen(this.lifecycleListener, "onEvent:ACTIVATED", "onActivatedOrDisposing:ACTIVATED");
        Assertions.assertFalse(events.includes("onActivatedOrDisposing:ACTIVATING"));

        // sessionLifecycleEvent.adoc
        events = await seen(this.sessionLifecycleListener, "onEvent:STARTED:Customers", "onStartedOrStopped:STARTED:Customers",
            "onCustomersEvent:STARTED:Customers", "onDefaultEvent:STARTED:");
        Assertions.assertFalse(events.includes("onCustomersEvent:STARTED:Catalog"));

        // transactionEvent.adoc
        events = await seen(this.transactionListener, "onEvent:COMMITTING", "onEvent:COMMITTED", "onCommitted:COMMITTED",
            "onStorageServiceEvent:COMMITTED");
        Assertions.assertFalse(events.includes("onCommitted:COMMITTING"));

        // transferEvent.adoc
        events = await seen(this.transferListener, "onEvent:ASSIGNED", "onStorageServiceEvent:ASSIGNED");
        Assertions.assertFalse(events.some(e => e.startsWith("onLost")));

        // unsolicitedCommitEvent.adoc
        Assertions.assertEquals(0, this.unsolicitedCommitListener.getEvents().length);
    }
}

/** Waits until the listener has seen all the expected events, and returns what it has seen. */
async function seen(listener: { getEvents(): string[] }, ...expected: string[]): Promise<string[]> {
    const missing = () => expected.filter(e => !listener.getEvents().includes(e));
    await eventually(() => missing().length === 0).catch(() => undefined);
    Assertions.assertEquals("", missing().join());
    return listener.getEvents();
}
