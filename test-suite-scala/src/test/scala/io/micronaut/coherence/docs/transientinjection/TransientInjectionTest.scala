package io.micronaut.coherence.docs.transientinjection

import com.tangosol.io.DefaultSerializer
import com.tangosol.util.ExternalizableHelper
import io.micronaut.test.extensions.junit5.annotation.MicronautTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

@MicronautTest
class TransientInjectionTest:

  @Test
  def testInjectionOnDeserialization(): Unit =
    val serializer = DefaultSerializer()

    def roundTrip(bean: InjectableBean): InjectableBean =
      ExternalizableHelper.fromBinary[InjectableBean](ExternalizableHelper.toBinary(bean, serializer), serializer)

    val bean = roundTrip(InjectableBean("hello"))
    assertEquals("HELLO", bean.getConvertedText)

    // The injected converter is not part of the serialized form
    assertEquals("HELLO", roundTrip(bean).getConvertedText)
