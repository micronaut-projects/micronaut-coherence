// tag::imports[]
import { CoherencePublisher, Topic } from "java:io.micronaut.coherence.annotation";
import { provided } from "micronaut";
// end::imports[]
import { Requires } from "java:io.micronaut.context.annotation";

@Requires({ property: "spec.name", value: "MessagingTest" })
// tag::clazz[]
@CoherencePublisher  // <1>
export abstract class ProductClient {

    @Topic("my-products") // <2>
    sendProduct(message: string): Promise<void> { return provided(); } // <3>

    sendProductTo(@Topic topic: string, message: string): Promise<void> { return provided(); } // <4>
}
// end::clazz[]
