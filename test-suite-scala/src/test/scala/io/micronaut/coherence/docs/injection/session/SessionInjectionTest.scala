package io.micronaut.coherence.docs.injection.session

import com.tangosol.net.Coherence
import io.micronaut.context.annotation.Property
import io.micronaut.test.extensions.junit5.annotation.MicronautTest
import jakarta.inject.Inject
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

import scala.compiletime.uninitialized

@Property(name = "spec.name", value = "SessionInjectionTest")
@MicronautTest
class SessionInjectionTest:

  @Inject
  var sessionBean: SessionBean = uninitialized

  @Inject
  var sessionConstructorBean: SessionConstructorBean = uninitialized

  @Inject
  var namedSessionBean: NamedSessionBean = uninitialized

  @Inject
  var namedSessionConstructorBean: NamedSessionConstructorBean = uninitialized

  @Test
  def testInjectDefaultSession(): Unit =
    assertEquals(Coherence.DEFAULT_NAME, sessionBean.session.getName)
    assertEquals(Coherence.DEFAULT_NAME, sessionConstructorBean.session.getName)
    assertEquals("people", sessionBean.session.getMap("people").getName)

  @Test
  def testInjectNamedSession(): Unit =
    assertEquals("Catalog", namedSessionBean.session.getName)
    assertEquals("Catalog", namedSessionConstructorBean.session.getName)
    assertEquals("Catalog", namedSessionBean.session.getScopeName)
