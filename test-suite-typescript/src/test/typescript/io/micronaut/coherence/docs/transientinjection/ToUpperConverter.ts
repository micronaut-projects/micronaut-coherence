// tag::imports[]
import { Converter } from "java:io.micronaut.coherence.examples";
import { Singleton } from "java:jakarta.inject";
// end::imports[]

// tag::clazz[]
@Singleton
export class ToUpperConverter implements Converter<string, string> {

    convert(value: string): string {
        return value.toUpperCase();
    }
}
// end::clazz[]
