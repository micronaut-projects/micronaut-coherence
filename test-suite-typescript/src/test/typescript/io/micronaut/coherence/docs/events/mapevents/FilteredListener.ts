// tag::imports[]
import { MapEvent } from "java:com.tangosol.util";
import { CoherenceEventListener, MapName, WhereFilter } from "java:io.micronaut.coherence.annotation";
import { Singleton } from "java:jakarta.inject";
import { Person } from "../../model/Person";
// end::imports[]
import { Requires } from "java:io.micronaut.context.annotation";
import { OneObject } from "java:io.micronaut.context.typescript";

@Requires({ property: "spec.name", value: "MapEventsTest" })
@OneObject
@Singleton
export class FilteredListener {
    private readonly adults: MapEvent<string, Person>[] = [];

    getAdults(): MapEvent<string, Person>[] {
        return this.adults;
    }

    // tag::filtered[]
    @WhereFilter("age >= 18")     // <1>
    @CoherenceEventListener
    @MapName("people")
    onAdult(people: MapEvent<string, Person>): void {
        this.adults.push(people);  // process event...
    }
    // end::filtered[]
}
