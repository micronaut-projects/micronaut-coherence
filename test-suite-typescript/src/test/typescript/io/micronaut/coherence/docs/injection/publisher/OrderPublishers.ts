// tag::imports[]
import { Publisher } from "java:com.tangosol.net.topic";
import { Name, SessionName } from "java:io.micronaut.coherence.annotation";
import { Inject, Singleton } from "java:jakarta.inject";
import { Order } from "../../model/Order";
// end::imports[]
import { Requires } from "java:io.micronaut.context.annotation";

@Requires({ property: "spec.name", value: "TopicInjectionTest" })
@Singleton
export class OrderPublishers {

    // tag::inject[]
    @Inject
    orders!: Publisher<Order>;
    // end::inject[]

    // tag::name[]
    @Inject
    @Name("orders")
    publisher!: Publisher<Order>;
    // end::name[]

    // tag::session[]
    @Inject
    @Name("orders")
    @SessionName("Customers")
    customerOrders!: Publisher<Order>;
    // end::session[]

    getOrders(): Publisher<Order> {
        return this.orders;
    }

    getPublisher(): Publisher<Order> {
        return this.publisher;
    }

    getCustomerOrders(): Publisher<Order> {
        return this.customerOrders;
    }
}
