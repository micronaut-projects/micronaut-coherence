import { Session } from "java:com.tangosol.net";
import { Name } from "java:io.micronaut.coherence.annotation";
import { Property } from "java:io.micronaut.context.annotation";
import { MicronautTest } from "java:io.micronaut.test.extensions.junit5.annotation";
import { Inject } from "java:jakarta.inject";
import { Assertions, Test } from "java:org.junit.jupiter.api";
import { eventually } from "../Eventually";
import { MyInterceptor } from "./MyInterceptor";

@Property({ name: "coherence.sessions.interceptors.config", value: "interceptor-cache-config.xml" })
@Property({ name: "coherence.sessions.interceptors.scope-name", value: "Interceptors" })
@MicronautTest
export class XmlInjectionTest {

    @Inject
    @Name("interceptors")
    private session!: Session;

    @Inject
    private interceptor!: MyInterceptor;

    @Test
    async testInjectedInterceptor(): Promise<void> {
        const { interceptor } = this;
        const map = this.session.getMap<string, string>("foo").async();
        await map.put("a", "1");
        await map.put("a", "2");
        await map.remove("a");

        await eventually(() => interceptor.getEvents().length >= 3);
        Assertions.assertEquals("INSERTED:a,UPDATED:a,REMOVED:a", interceptor.getEvents().join());
    }
}
