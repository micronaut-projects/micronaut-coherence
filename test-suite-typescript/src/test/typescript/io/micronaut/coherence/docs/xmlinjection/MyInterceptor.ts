// tag::imports[]
import { EventInterceptor } from "java:com.tangosol.net.events";
import { EntryEvents, Interceptor } from "java:com.tangosol.net.events.annotation";
import { EntryEvent } from "java:com.tangosol.net.events.partition.cache";
import { OneObject } from "java:io.micronaut.context.typescript";
import { AllowsReflection } from "java:io.micronaut.core.annotation";
import { Named, Singleton } from "java:jakarta.inject";
// end::imports[]

// tag::clazz[]
@OneObject
@Singleton
@Named("Foo")   // <1>
@AllowsReflection
@Interceptor
@EntryEvents([EntryEvent.Type.INSERTED, EntryEvent.Type.UPDATED, EntryEvent.Type.REMOVED])
export class MyInterceptor implements EventInterceptor<EntryEvent<any, any>> {

    private readonly events: string[] = [];

    onEvent(event: EntryEvent<any, any>): void {
        this.events.push(`${event.getType()}:${event.getKey()}`);  // process the event.
    }
    // end::clazz[]

    getEvents(): string[] {
        return this.events;
    }
    // tag::clazz[]
}
// end::clazz[]
