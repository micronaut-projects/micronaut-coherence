// tag::imports[]
import { NamedMap } from "java:com.tangosol.net";
import { Name } from "java:io.micronaut.coherence.annotation";
import { Singleton } from "java:jakarta.inject";
import { Person } from "../../model/Person";
// end::imports[]
import { Requires } from "java:io.micronaut.context.annotation";

@Requires({ property: "spec.name", value: "NamedMapInjectionTest" })
// tag::clazz[]
@Singleton
export class SomeBean {

    constructor(@Name("people") private readonly map: NamedMap<string, Person>) {
    }

    getMap(): NamedMap<string, Person> {
        return this.map;
    }
}
// end::clazz[]
