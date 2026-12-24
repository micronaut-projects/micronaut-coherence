// tag::imports[]
import { NamedTopic } from "java:com.tangosol.net.topic";
import { Name, SessionName } from "java:io.micronaut.coherence.annotation";
import { Inject, Singleton } from "java:jakarta.inject";
import { Order } from "../../model/Order";
import { Person } from "../../model/Person";
// end::imports[]
import { Requires } from "java:io.micronaut.context.annotation";

@Requires({ property: "spec.name", value: "TopicInjectionTest" })
@Singleton
export class TopicsBean {

    // tag::inject[]
    @Inject
    people!: NamedTopic<Person>;
    // end::inject[]

    // tag::name[]
    @Inject
    @Name("orders")
    orders!: NamedTopic<Order>;
    // end::name[]

    // tag::session[]
    @Inject
    @SessionName("Customers")
    @Name("orders")
    topic!: NamedTopic<Order>;
    // end::session[]

    getPeople(): NamedTopic<Person> {
        return this.people;
    }

    getOrders(): NamedTopic<Order> {
        return this.orders;
    }

    getTopic(): NamedTopic<Order> {
        return this.topic;
    }
}
