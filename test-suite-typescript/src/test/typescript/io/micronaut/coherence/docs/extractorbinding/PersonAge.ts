// tag::imports[]
import { ExtractorBinding } from "java:io.micronaut.coherence.annotation";
import { annotation } from "micronaut";
// end::imports[]

// tag::clazz[]
export const PersonAge = annotation(ExtractorBinding);  // <1> <2>
// end::clazz[]
