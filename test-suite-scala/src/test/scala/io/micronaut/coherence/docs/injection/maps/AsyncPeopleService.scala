package io.micronaut.coherence.docs.injection.maps

// tag::imports[]
import com.tangosol.net.AsyncNamedMap
import io.micronaut.coherence.annotation.Name
import io.micronaut.coherence.docs.model.Person
import jakarta.inject.Inject
import jakarta.inject.Singleton

import scala.compiletime.uninitialized
// end::imports[]
import io.micronaut.context.annotation.Requires

@Requires(property = "spec.name", value = "NamedMapInjectionTest")
@Singleton
class AsyncPeopleService:

  // tag::inject[]
  @Inject
  @Name("people")
  var map: AsyncNamedMap[String, Person] = uninitialized
  // end::inject[]
