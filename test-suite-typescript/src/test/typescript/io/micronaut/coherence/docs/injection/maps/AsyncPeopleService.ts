// tag::imports[]
import { AsyncNamedMap } from "java:com.tangosol.net";
import { Name } from "java:io.micronaut.coherence.annotation";
import { Inject, Singleton } from "java:jakarta.inject";
import { Person } from "../../model/Person";
// end::imports[]
import { Requires } from "java:io.micronaut.context.annotation";

@Requires({ property: "spec.name", value: "NamedMapInjectionTest" })
@Singleton
export class AsyncPeopleService {

    // tag::inject[]
    @Inject
    @Name("people")
    map!: AsyncNamedMap<string, Person>;
    // end::inject[]
}
