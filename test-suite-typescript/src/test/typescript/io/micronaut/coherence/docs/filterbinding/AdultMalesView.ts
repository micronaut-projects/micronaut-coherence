import { NamedMap } from "java:com.tangosol.net";
import { Name, View } from "java:io.micronaut.coherence.annotation";
import { Requires } from "java:io.micronaut.context.annotation";
import { Inject, Singleton } from "java:jakarta.inject";
import { Person } from "../model/Person";
import { AdultMales } from "./AdultMales";
import { Adults } from "./Adults";

@Requires({ property: "spec.name", value: "FilterBindingTest" })
@Singleton
export class AdultMalesView {

    // tag::inject[]
    @Inject
    @View               // <1>
    @AdultMales         // <2>
    @Name("people")     // <3>
    adultMales!: NamedMap<string, Person>;
    // end::inject[]

    // tag::adults[]
    @Inject
    @View
    @Adults("female")
    @Name("people")
    adultFemales!: NamedMap<string, Person>;
    // end::adults[]
}
