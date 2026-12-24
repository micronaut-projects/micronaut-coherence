import { NamedMap } from "java:com.tangosol.net";
import { Name } from "java:io.micronaut.coherence.annotation";
import { Property } from "java:io.micronaut.context.annotation";
import { MicronautTest } from "java:io.micronaut.test.extensions.junit5.annotation";
import { Inject } from "java:jakarta.inject";
import { Assertions, Test } from "java:org.junit.jupiter.api";
import { Person } from "../model/Person";
import { PersonAgeView } from "./PersonAgeView";

@Property({ name: "spec.name", value: "ExtractorBindingTest" })
@MicronautTest
export class ExtractorBindingTest {

    @Inject
    @Name("people")
    private people!: NamedMap<string, Person>;

    @Inject
    private view!: PersonAgeView;

    @Test
    async testCustomExtractorBinding(): Promise<void> {
        const people = this.people.async();
        await people.put("homer", new Person("Homer", "Simpson", 39, "male"));
        await people.put("bart", new Person("Bart", "Simpson", 10, "male"));

        // a view is held in memory, so reading it does not block
        const { ages } = this.view;
        Assertions.assertEquals("bart,homer", [...ages.keySet()].sort().join());
        Assertions.assertEquals(39, ages.get("homer"));
        Assertions.assertEquals(10, ages.get("bart"));
    }
}
