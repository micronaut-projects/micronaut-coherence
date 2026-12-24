// tag::imports[]
import { Extractors, Filter, Filters } from "java:com.tangosol.util";
import { FilterFactory } from "java:io.micronaut.coherence";
import { Singleton } from "java:jakarta.inject";
import type { AnnotationOf } from "micronaut";
import { Person } from "../model/Person";
import { Adults } from "./Adults";
// end::imports[]
import { Requires } from "java:io.micronaut.context.annotation";

@Requires({ property: "spec.name", value: "FilterBindingTest" })
// tag::clazz[]
@Adults("")
@Singleton
export class AdultsFilterFactory implements FilterFactory<AnnotationOf<typeof Adults>, Person> {

    create(annotation: AnnotationOf<typeof Adults>): Filter<Person> {
        const gender = Filters.equal("gender", annotation.value());
        const adult = Filters.greaterEqual(Extractors.extract("age"), 18);
        return Filters.all(gender, adult);
    }
}
// end::clazz[]
