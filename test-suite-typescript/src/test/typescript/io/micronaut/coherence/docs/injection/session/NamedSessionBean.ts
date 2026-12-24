// tag::imports[]
import { Session } from "java:com.tangosol.net";
import { Name } from "java:io.micronaut.coherence.annotation";
import { Controller } from "java:io.micronaut.http.annotation";
import { Inject } from "java:jakarta.inject";
// end::imports[]
import { Requires } from "java:io.micronaut.context.annotation";

@Requires({ property: "spec.name", value: "SessionInjectionTest" })
// tag::clazz[]
@Controller
export class NamedSessionBean {

    @Inject
    @Name("Catalog")
    session!: Session;
    // end::clazz[]

    getSession(): Session {
        return this.session;
    }
    // tag::clazz[]
}
// end::clazz[]
