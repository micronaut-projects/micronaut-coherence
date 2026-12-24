package io.micronaut.coherence.docs.injection.session

// tag::imports[]
import com.tangosol.net.Session
import io.micronaut.http.annotation.Controller
import jakarta.inject.Inject

import scala.compiletime.uninitialized
// end::imports[]
import io.micronaut.context.annotation.Requires

@Requires(property = "spec.name", value = "SessionInjectionTest")
// tag::clazz[]
@Controller
class SessionBean:

  @Inject
  var session: Session = uninitialized
// end::clazz[]
