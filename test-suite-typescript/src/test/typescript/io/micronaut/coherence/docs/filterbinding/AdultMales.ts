// tag::imports[]
import { FilterBinding } from "java:io.micronaut.coherence.annotation";
import { annotation } from "micronaut";
// end::imports[]

// tag::clazz[]
export const AdultMales = annotation(FilterBinding);  // <1> <2>
// end::clazz[]
