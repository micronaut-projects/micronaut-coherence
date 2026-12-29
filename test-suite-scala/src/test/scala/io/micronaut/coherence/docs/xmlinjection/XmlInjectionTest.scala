package io.micronaut.coherence.docs.xmlinjection

import com.tangosol.net.Session
import io.micronaut.coherence.annotation.Name
import io.micronaut.coherence.docs.Waiting.awaitEquals
import io.micronaut.context.annotation.Property
import io.micronaut.test.extensions.junit5.annotation.MicronautTest
import jakarta.inject.Inject
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

import java.util
import scala.compiletime.uninitialized

@Property(name = "coherence.sessions.interceptors.config", value = "interceptor-cache-config.xml")
@Property(name = "coherence.sessions.interceptors.scope-name", value = "Interceptors")
@MicronautTest
class XmlInjectionTest:

  @Inject
  @Name("interceptors")
  var session: Session = uninitialized

  @Inject
  var interceptor: MyInterceptor = uninitialized

  @Test
  def testInjectedInterceptor(): Unit =
    val map = session.getMap[String, String]("foo")
    map.put("a", "1")
    map.put("a", "2")
    map.remove("a")

    awaitEquals(util.List.of("INSERTED:a", "UPDATED:a", "REMOVED:a"))(interceptor.events)
