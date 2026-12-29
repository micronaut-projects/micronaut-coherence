// tag::imports[]
import { Session } from "java:com.tangosol.net";
import { Name } from "java:io.micronaut.coherence.annotation";
import { Controller } from "java:io.micronaut.http.annotation";
// end::imports[]
import { Requires } from "java:io.micronaut.context.annotation";

@Requires({ property: "spec.name", value: "SessionInjectionTest" })
// tag::clazz[]
@Controller
export class NamedSessionConstructorBean {

    constructor(@Name("Catalog") private readonly session: Session) {
    }

    getSession(): Session {
        return this.session;
    }
}
// end::clazz[]
