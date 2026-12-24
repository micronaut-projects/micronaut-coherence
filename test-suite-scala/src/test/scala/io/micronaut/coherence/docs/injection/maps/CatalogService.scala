package io.micronaut.coherence.docs.injection.maps

// tag::imports[]
import com.tangosol.net.NamedMap
import io.micronaut.coherence.annotation.Name
import io.micronaut.coherence.annotation.SessionName
import io.micronaut.coherence.docs.model.Product
import jakarta.inject.Inject
import jakarta.inject.Singleton

import scala.compiletime.uninitialized
// end::imports[]
import io.micronaut.context.annotation.Requires

@Requires(property = "spec.name", value = "NamedMapInjectionTest")
@Singleton
class CatalogService:

  // tag::session[]
  @Inject
  @SessionName("Catalog")
  @Name("products")
  var map: NamedMap[String, Product] = uninitialized
  // end::session[]
