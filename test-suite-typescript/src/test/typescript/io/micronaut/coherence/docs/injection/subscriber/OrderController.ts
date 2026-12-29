// tag::imports[]
import { Subscriber } from "java:com.tangosol.net.topic";
import { Name } from "java:io.micronaut.coherence.annotation";
import { Controller } from "java:io.micronaut.http.annotation";
import { Order } from "../../model/Order";
// end::imports[]
import { Requires } from "java:io.micronaut.context.annotation";

@Requires({ property: "spec.name", value: "TopicInjectionTest" })
// tag::clazz[]
@Controller
export class OrderController {

    constructor(@Name("orders") private readonly topic: Subscriber<Order>) {
    }

    getTopic(): Subscriber<Order> {
        return this.topic;
    }
}
// end::clazz[]
