// tag::imports[]
import { NamedTopic } from "java:com.tangosol.net.topic";
import { Name, SessionName } from "java:io.micronaut.coherence.annotation";
import { Controller } from "java:io.micronaut.http.annotation";
import { Order } from "../../model/Order";
// end::imports[]
import { Requires } from "java:io.micronaut.context.annotation";

@Requires({ property: "spec.name", value: "TopicInjectionTest" })
// tag::clazz[]
@Controller
export class OrderProcessor {

    constructor(@SessionName("Customers") @Name("orders") private readonly orders: NamedTopic<Order>) {
    }

    getOrders(): NamedTopic<Order> {
        return this.orders;
    }
}
// end::clazz[]
