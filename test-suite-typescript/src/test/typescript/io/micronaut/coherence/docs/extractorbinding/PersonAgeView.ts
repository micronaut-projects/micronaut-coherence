import { NamedMap } from "java:com.tangosol.net";
import { Name, View } from "java:io.micronaut.coherence.annotation";
import { Requires } from "java:io.micronaut.context.annotation";
import { Inject, Singleton } from "java:jakarta.inject";
import type { int } from "micronaut";
import { PersonAge } from "./PersonAge";

@Requires({ property: "spec.name", value: "ExtractorBindingTest" })
@Singleton
export class PersonAgeView {

    // tag::inject[]
    @Inject
    @View               // <1>
    @PersonAge          // <2>
    @Name("people")     // <3>
    ages!: NamedMap<string, int>;   // <4>
    // end::inject[]
}
