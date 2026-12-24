// tag::imports[]
import { NamedMap } from "java:com.tangosol.net";
import { Name, SessionName } from "java:io.micronaut.coherence.annotation";
import { Inject, Singleton } from "java:jakarta.inject";
import { Product } from "../../model/Product";
// end::imports[]
import { Requires } from "java:io.micronaut.context.annotation";

@Requires({ property: "spec.name", value: "NamedMapInjectionTest" })
@Singleton
export class CatalogService {

    // tag::session[]
    @Inject
    @SessionName("Catalog")
    @Name("products")
    map!: NamedMap<string, Product>;
    // end::session[]
}
