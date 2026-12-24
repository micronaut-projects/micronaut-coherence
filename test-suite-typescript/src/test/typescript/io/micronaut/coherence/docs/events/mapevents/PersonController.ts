// tag::imports[]
import { MapEvent } from "java:com.tangosol.util";
import { CoherenceEventListener, Inserted, MapName } from "java:io.micronaut.coherence.annotation";
import { OneObject } from "java:io.micronaut.context.typescript";
import { Controller } from "java:io.micronaut.http.annotation";
import { Person } from "../../model/Person";
// end::imports[]
import { Requires } from "java:io.micronaut.context.annotation";

@Requires({ property: "spec.name", value: "MapEventsTest" })
// tag::clazz[]
@OneObject
@Controller                                                    // <1>
export class PersonController {
    private readonly newPeople: Person[] = [];

    @CoherenceEventListener                                    // <2>
    onNewPerson(
        @MapName("people")                 // <3>
        @Inserted                          // <4>
        event: MapEvent<string, Person>): void {
        this.newPeople.push(event.getNewValue());                   // process the event
    }
    // end::clazz[]

    getNewPeople(): Person[] {
        return this.newPeople;
    }
    // tag::clazz[]
}
// end::clazz[]
