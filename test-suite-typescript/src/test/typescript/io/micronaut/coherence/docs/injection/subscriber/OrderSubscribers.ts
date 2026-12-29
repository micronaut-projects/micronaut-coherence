// tag::imports[]
import { Subscriber } from "java:com.tangosol.net.topic";
import { Name, PropertyExtractor, SessionName, SubscriberGroup, WhereFilter } from "java:io.micronaut.coherence.annotation";
import { Inject, Singleton } from "java:jakarta.inject";
import { Order } from "../../model/Order";
// end::imports[]
import { Requires } from "java:io.micronaut.context.annotation";

@Requires({ property: "spec.name", value: "TopicInjectionTest" })
@Singleton
export class OrderSubscribers {

    // tag::inject[]
    @Inject
    orders!: Subscriber<Order>;
    // end::inject[]

    // tag::name[]
    @Inject
    @Name("orders")
    subscriber!: Subscriber<Order>;
    // end::name[]

    // tag::session[]
    @Inject
    @Name("orders")
    @SessionName("Customers")
    customerOrders!: Subscriber<Order>;
    // end::session[]

    // tag::filtered[]
    @Inject
    @Name("orders")
    @WhereFilter("productId = 'AB1234'")
    filteredOrders!: Subscriber<Order>;
    // end::filtered[]

    // tag::group[]
    @Inject
    @Name("orders")
    @SubscriberGroup("accounts")
    accountOrders!: Subscriber<Order>;
    // end::group[]

    // tag::transformed[]
    @Inject
    @Name("orders")
    @PropertyExtractor("productId")
    productIds!: Subscriber<string>;
    // end::transformed[]
}
