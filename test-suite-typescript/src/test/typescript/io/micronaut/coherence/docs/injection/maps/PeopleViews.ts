// tag::imports[]
import { NamedMap } from "java:com.tangosol.net";
import { Name, PropertyExtractor, View, WhereFilter } from "java:io.micronaut.coherence.annotation";
import { Inject, Singleton } from "java:jakarta.inject";
import type { int } from "micronaut";
import { AdultMales } from "../../filterbinding/AdultMales";
import { Person } from "../../model/Person";
// end::imports[]
import { Requires } from "java:io.micronaut.context.annotation";

@Requires({ property: "spec.name", value: "NamedMapInjectionTest" })
@Singleton
export class PeopleViews {

    // tag::view[]
    @Inject
    @Name("people")
    @View                                    // <1>
    map!: NamedMap<string, Person>;
    // end::view[]

    // tag::filter[]
    @Inject
    @Name("people")
    @View
    @WhereFilter("lastName = 'Simpson'")
    simpsons!: NamedMap<string, Person>;
    // end::filter[]

    // tag::filters[]
    @Inject
    @Name("people")
    @View
    @WhereFilter("lastName = 'Simpson'")
    @AdultMales
    adultMaleSimpsons!: NamedMap<string, Person>;
    // end::filters[]

    // tag::extractor[]
    @Inject
    @View                                       // <1>
    @Name("people")                             // <2>
    @PropertyExtractor("age")                   // <3>
    ages!: NamedMap<string, int>;             // <4>
    // end::extractor[]
}
