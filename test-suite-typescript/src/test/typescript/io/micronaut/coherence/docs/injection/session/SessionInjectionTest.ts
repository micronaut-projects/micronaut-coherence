import { Coherence } from "java:com.tangosol.net";
import { Property } from "java:io.micronaut.context.annotation";
import { MicronautTest } from "java:io.micronaut.test.extensions.junit5.annotation";
import { Inject } from "java:jakarta.inject";
import { Assertions, Test } from "java:org.junit.jupiter.api";
import { NamedSessionBean } from "./NamedSessionBean";
import { NamedSessionConstructorBean } from "./NamedSessionConstructorBean";
import { SessionBean } from "./SessionBean";
import { SessionConstructorBean } from "./SessionConstructorBean";

@Property({ name: "spec.name", value: "SessionInjectionTest" })
@MicronautTest
export class SessionInjectionTest {
    @Inject private sessionBean!: SessionBean;
    @Inject private sessionConstructorBean!: SessionConstructorBean;
    @Inject private namedSessionBean!: NamedSessionBean;
    @Inject private namedSessionConstructorBean!: NamedSessionConstructorBean;

    @Test
    testInjectDefaultSession(): void {
        Assertions.assertEquals(Coherence.DEFAULT_NAME, this.sessionBean.getSession().getName());
        Assertions.assertEquals(Coherence.DEFAULT_NAME, this.sessionConstructorBean.getSession().getName());
        Assertions.assertEquals("people", this.sessionBean.getSession().getMap("people").getName());
    }

    @Test
    testInjectNamedSession(): void {
        Assertions.assertEquals("Catalog", this.namedSessionBean.getSession().getName());
        Assertions.assertEquals("Catalog", this.namedSessionConstructorBean.getSession().getName());
        Assertions.assertEquals("Catalog", this.namedSessionBean.getSession().getScopeName());
    }
}
