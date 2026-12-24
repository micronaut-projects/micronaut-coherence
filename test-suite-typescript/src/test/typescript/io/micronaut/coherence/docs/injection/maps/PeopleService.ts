// tag::imports[]
import { NamedMap } from "java:com.tangosol.net";
import { Name } from "java:io.micronaut.coherence.annotation";
import { Inject, Singleton } from "java:jakarta.inject";
import { Person } from "../../model/Person";
// end::imports[]
import { Requires } from "java:io.micronaut.context.annotation";

@Requires({ property: "spec.name", value: "NamedMapInjectionTest" })
@Singleton
export class PeopleService {

    // tag::inject[]
    @Inject
    people!: NamedMap<string, Person>;
    // end::inject[]

    // tag::name[]
    @Inject
    @Name("people")
    map!: NamedMap<string, Person>;
    // end::name[]
}
