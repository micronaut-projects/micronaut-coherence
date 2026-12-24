// tag::imports[]
import { Session } from "java:com.tangosol.net";
import { Controller } from "java:io.micronaut.http.annotation";
// end::imports[]
import { Requires } from "java:io.micronaut.context.annotation";

@Requires({ property: "spec.name", value: "SessionInjectionTest" })
// tag::clazz[]
@Controller
export class SessionConstructorBean {

    constructor(private readonly session: Session) {
    }

    getSession(): Session {
        return this.session;
    }
}
// end::clazz[]
