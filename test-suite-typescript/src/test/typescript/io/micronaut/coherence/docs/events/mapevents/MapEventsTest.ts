import { NamedMap, Session } from "java:com.tangosol.net";
import { Name } from "java:io.micronaut.coherence.annotation";
import { EventsHelper } from "java:io.micronaut.coherence.examples";
import { Property } from "java:io.micronaut.context.annotation";
import { MicronautTest } from "java:io.micronaut.test.extensions.junit5.annotation";
import { Inject } from "java:jakarta.inject";
import { Assertions, Test } from "java:org.junit.jupiter.api";
import { eventually } from "../../Eventually";
import { Order } from "../../model/Order";
import { Person } from "../../model/Person";
import { EventTypesListener } from "./EventTypesListener";
import { FilteredListener } from "./FilteredListener";
import { MapEventListeners } from "./MapEventListeners";
import { PersonController } from "./PersonController";
import { TransformedListener } from "./TransformedListener";

@Property({ name: "spec.name", value: "MapEventsTest" })
@MicronautTest
export class MapEventsTest {
    @Inject private session!: Session;
    @Inject @Name("Customer") private customerSession!: Session;
    @Inject @Name("Catalog") private catalogSession!: Session;
    @Inject private personController!: PersonController;
    @Inject private listeners!: MapEventListeners;
    @Inject private eventTypesListener!: EventTypesListener;
    @Inject private filteredListener!: FilteredListener;
    @Inject private transformedListener!: TransformedListener;

    @Test
    async testMapEvents(): Promise<void> {
        const people = this.session.getMap<string, Person>("people");
        const foo = this.session.getMap<string, string>("foo");
        const test = this.session.getMap<string, string>("test");
        const orders = this.session.getMap<string, Order>("orders");
        const customerOrders = this.customerSession.getMap<string, Order>("orders");
        const catalogOrders = this.catalogSession.getMap<string, Order>("orders");
        // the listeners are registered asynchronously when the caches are created
        await listenersOf(people, 2);
        for (const map of [foo, test, orders, customerOrders, catalogOrders]) {
            await listenersOf(map, 1);
        }
        // the remaining listeners of a cache are registered by the same asynchronous task
        await new Promise<void>(resolve => setTimeout(resolve, 500));

        await people.async().put("homer", new Person("Homer", "Simpson", 39, "male"));
        await people.async().put("bart", new Person("Bart", "Simpson", 10, "male"));
        await foo.async().put("a", "b");
        await test.async().put("a", "1");
        await test.async().put("a", "2");
        await test.async().remove("a");
        await orders.async().put("1", new Order(1, "homer", "AB1234"));
        await customerOrders.async().put("2", new Order(2, "marge", "AB1234"));
        await catalogOrders.async().put("3", new Order(3, "lisa", "AB1234"));

        const { personController, listeners, eventTypesListener, filteredListener, transformedListener } = this;
        await count(2, () => personController.getNewPeople());
        const expected: [string, number][] = [["onFooMapEvent", 1], ["onFooCacheEvent", 1], ["onStorageFooEvent", 1],
            ["onOrdersEvent", 3], ["onCustomerOrdersEvent", 1], ["onCustomerEvent", 1], ["onCustomerOrders", 1], ["onCatalogOrders", 1]];
        for (const [listener, events] of expected) {
            await count(events, () => listeners.getEvents(listener));
        }
        Assertions.assertEquals("2", listeners.getEvents("onCustomerOrders")[0].getKey());
        Assertions.assertEquals("3", listeners.getEvents("onCatalogOrders")[0].getKey());
        await eventually(() => listeners.getEvents("onEvent").length >= 9);
        await eventually(() => listeners.getEvents("onStorageEvent").length >= 7);

        await count(1, () => eventTypesListener.getEvents("onInserted"));
        await count(2, () => eventTypesListener.getEvents("onInsertedOrDeleted"));
        await count(3, () => eventTypesListener.getEvents("onEvent"));

        await count(1, () => filteredListener.getAdults());
        Assertions.assertEquals("homer", filteredListener.getAdults()[0].getKey());

        // the "orders" maps of all sessions are observed
        await count(3, () => transformedListener.getCustomerIds());
        Assertions.assertEquals("homer,lisa,marge", [...transformedListener.getCustomerIds()].sort().join());
        await count(3, () => [...transformedListener.getNewOrders()]);
        Assertions.assertEquals("1,homer,2,marge,3,lisa", [...transformedListener.getNewOrders()].sort((a, b) => a[0] - b[0]).join());
    }
}

function listenersOf(map: NamedMap<any, any>, expected: number): Promise<void> {
    return eventually(() => EventsHelper.getListenerCount(map) >= expected);
}

/** Waits until there are as many events as expected, and checks that there are no more. */
async function count(expected: number, events: () => unknown[]): Promise<void> {
    await eventually(() => events().length >= expected);
    Assertions.assertEquals(expected, events().length);
}
