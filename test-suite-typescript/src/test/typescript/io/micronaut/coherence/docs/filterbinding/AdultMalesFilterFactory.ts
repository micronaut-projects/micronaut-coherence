// tag::imports[]
import { Extractors, Filter, Filters } from "java:com.tangosol.util";
import { FilterFactory } from "java:io.micronaut.coherence";
import { Singleton } from "java:jakarta.inject";
import type { AnnotationOf } from "micronaut";
import { Person } from "../model/Person";
import { AdultMales } from "./AdultMales";
// end::imports[]
import { Requires } from "java:io.micronaut.context.annotation";

@Requires({ property: "spec.name", pattern: "NamedMapInjectionTest|FilterBindingTest" })
// tag::clazz[]
@AdultMales    // <1>
@Singleton     // <2>
export class AdultMalesFilterFactory implements FilterFactory<AnnotationOf<typeof AdultMales>, Person> {

    create(annotation: AnnotationOf<typeof AdultMales>): Filter<Person> {  // <3>
        const male = Filters.equal("gender", "male");
        const adult = Filters.greaterEqual(Extractors.extract("age"), 18);
        return Filters.all(male, adult);
    }
}
// end::clazz[]
