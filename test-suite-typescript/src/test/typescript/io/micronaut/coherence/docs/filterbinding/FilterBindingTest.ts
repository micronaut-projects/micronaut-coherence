import { NamedMap } from "java:com.tangosol.net";
import { Name } from "java:io.micronaut.coherence.annotation";
import { Property } from "java:io.micronaut.context.annotation";
import { MicronautTest } from "java:io.micronaut.test.extensions.junit5.annotation";
import { Inject } from "java:jakarta.inject";
import { Assertions, Test } from "java:org.junit.jupiter.api";
import { Person } from "../model/Person";
import { AdultMalesView } from "./AdultMalesView";

@Property({ name: "spec.name", value: "FilterBindingTest" })
@MicronautTest
export class FilterBindingTest {

    @Inject
    @Name("people")
    private people!: NamedMap<string, Person>;

    @Inject
    private view!: AdultMalesView;

    @Test
    async testCustomFilterBinding(): Promise<void> {
        const people = this.people.async();
        await people.put("homer", new Person("Homer", "Simpson", 39, "male"));
        await people.put("marge", new Person("Marge", "Simpson", 36, "female"));
        await people.put("bart", new Person("Bart", "Simpson", 10, "male"));
        await people.put("lisa", new Person("Lisa", "Simpson", 8, "female"));

        Assertions.assertEquals("homer", [...this.view.adultMales.keySet()].join());
        Assertions.assertEquals("marge", [...this.view.adultFemales.keySet()].join());
    }
}
