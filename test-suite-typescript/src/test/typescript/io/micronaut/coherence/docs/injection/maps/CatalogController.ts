// tag::imports[]
import { NamedMap } from "java:com.tangosol.net";
import { Name, SessionName } from "java:io.micronaut.coherence.annotation";
import { Controller } from "java:io.micronaut.http.annotation";
import { Product } from "../../model/Product";
// end::imports[]
import { Requires } from "java:io.micronaut.context.annotation";

@Requires({ property: "spec.name", value: "NamedMapInjectionTest" })
// tag::clazz[]
@Controller
export class CatalogController {

    constructor(@SessionName("Catalog") @Name("products") private readonly products: NamedMap<string, Product>) {
    }

    getProducts(): NamedMap<string, Product> {
        return this.products;
    }
}
// end::clazz[]
