import { DefaultSerializer } from "java:com.tangosol.io";
import { ExternalizableHelper } from "java:com.tangosol.util";
import { InjectableBean } from "java:io.micronaut.coherence.examples";
import { MicronautTest } from "java:io.micronaut.test.extensions.junit5.annotation";
import { Assertions, Test } from "java:org.junit.jupiter.api";

@MicronautTest
export class TransientInjectionTest {

    @Test
    testInjectionOnDeserialization(): void {
        const serializer = new DefaultSerializer();
        const binary = ExternalizableHelper.toBinary(new InjectableBean("hello"), serializer);
        const bean: InjectableBean = ExternalizableHelper.fromBinary(binary, serializer);
        Assertions.assertEquals("HELLO", bean.getConvertedText());
    }
}
