import { ContinuousQueryCache } from "java:com.tangosol.net.cache";
import { Property } from "java:io.micronaut.context.annotation";
import { MicronautTest } from "java:io.micronaut.test.extensions.junit5.annotation";
import { Inject } from "java:jakarta.inject";
import { Assertions, Test } from "java:org.junit.jupiter.api";
import { Person } from "../../model/Person";
import { AsyncPeopleService } from "./AsyncPeopleService";
import { CatalogController } from "./CatalogController";
import { CatalogService } from "./CatalogService";
import { PeopleService } from "./PeopleService";
import { PeopleViews } from "./PeopleViews";
import { SomeBean } from "./SomeBean";

@Property({ name: "spec.name", value: "NamedMapInjectionTest" })
@MicronautTest
export class NamedMapInjectionTest {
    @Inject private peopleService!: PeopleService;
    @Inject private someBean!: SomeBean;
    @Inject private catalogService!: CatalogService;
    @Inject private catalogController!: CatalogController;
    @Inject private asyncPeopleService!: AsyncPeopleService;
    @Inject private peopleViews!: PeopleViews;

    @Test
    async testInjectNamedMap(): Promise<void> {
        Assertions.assertEquals("people", this.peopleService.people.getName());
        Assertions.assertEquals("people", this.peopleService.map.getName());
        Assertions.assertEquals("people", this.someBean.getMap().getName());
        Assertions.assertEquals("people", this.asyncPeopleService.map.getNamedMap().getName());

        await this.peopleService.people.async().put("homer", new Person("Homer", "Simpson", 39, "male"));
        const homer = await this.peopleService.map.async().get("homer");
        Assertions.assertTrue(homer instanceof Person);
        Assertions.assertEquals("Homer", homer!.firstName);
        Assertions.assertEquals(39, homer!.age);
        Assertions.assertEquals("Homer", (await this.someBean.getMap().async().get("homer"))!.firstName);
        Assertions.assertEquals("Homer", (await this.asyncPeopleService.map.get("homer"))!.firstName);
    }

    @Test
    testInjectNamedMapFromSession(): void {
        const products = this.catalogService.map;
        Assertions.assertEquals("products", products.getName());
        Assertions.assertEquals("products", this.catalogController.getProducts().getName());
        Assertions.assertEquals("Catalog", products.getService().getBackingMapManager().getCacheFactory().getScopeName());
        Assertions.assertNotEquals(this.peopleService.people.getService(), products.getService());
    }

    @Test
    async testInjectViews(): Promise<void> {
        const people = this.peopleService.people.async();
        await people.put("homer", new Person("Homer", "Simpson", 39, "male"));
        await people.put("marge", new Person("Marge", "Simpson", 36, "female"));
        await people.put("maggie", new Person("Maggie", "Simpson", 1, "female"));
        await people.put("ned", new Person("Ned", "Flanders", 60, "male"));

        const views = this.peopleViews;
        Assertions.assertInstanceOf(ContinuousQueryCache, views.map);
        Assertions.assertEquals("homer,maggie,marge,ned", [...views.map.keySet()].sort().join());
        Assertions.assertEquals("homer,maggie,marge", [...views.simpsons.keySet()].sort().join());
        Assertions.assertEquals("homer", [...views.adultMaleSimpsons.keySet()].join());
        Assertions.assertEquals("1,36,39,60", [...views.ages.values()].sort((a, b) => a - b).join());
    }
}
