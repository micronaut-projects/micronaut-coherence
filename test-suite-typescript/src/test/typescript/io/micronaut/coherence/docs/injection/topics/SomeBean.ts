// tag::imports[]
import { NamedTopic } from "java:com.tangosol.net.topic";
import { Name } from "java:io.micronaut.coherence.annotation";
import { Singleton } from "java:jakarta.inject";
import { Order } from "../../model/Order";
// end::imports[]
import { Requires } from "java:io.micronaut.context.annotation";

@Requires({ property: "spec.name", value: "TopicInjectionTest" })
// tag::clazz[]
@Singleton
export class SomeBean {

    constructor(@Name("orders") private readonly topic: NamedTopic<Order>) {
    }

    getTopic(): NamedTopic<Order> {
        return this.topic;
    }
}
// end::clazz[]
