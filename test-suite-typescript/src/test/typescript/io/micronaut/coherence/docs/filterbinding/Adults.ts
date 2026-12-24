// tag::imports[]
import { FilterBinding } from "java:io.micronaut.coherence.annotation";
import { annotation } from "micronaut";
// end::imports[]

// tag::clazz[]
export const Adults = annotation<{ value: string }>(FilterBinding);
// end::clazz[]
