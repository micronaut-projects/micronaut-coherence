// tag::imports[]
import { Extractors, ValueExtractor } from "java:com.tangosol.util";
import { ExtractorFactory } from "java:io.micronaut.coherence";
import { Singleton } from "java:jakarta.inject";
import type { int } from "micronaut";
import { Person } from "../model/Person";
import { PersonAge } from "./PersonAge";
// end::imports[]
import { Requires } from "java:io.micronaut.context.annotation";

@Requires({ property: "spec.name", value: "ExtractorBindingTest" })
// tag::clazz[]
@PersonAge     // <1>
@Singleton     // <2>
export class PersonAgeExtractorFactory implements ExtractorFactory<typeof PersonAge, Person, int> {

    create(annotation: typeof PersonAge): ValueExtractor<Person, int> {  // <3>
        return Extractors.extract("age");
    }
}
// end::clazz[]
