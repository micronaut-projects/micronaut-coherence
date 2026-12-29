package io.micronaut.coherence.docs.injection.publisher

// tag::imports[]
import com.tangosol.net.topic.Publisher
import io.micronaut.coherence.annotation.Name
import io.micronaut.coherence.annotation.SessionName
import io.micronaut.coherence.docs.model.Order
import jakarta.inject.Inject
import jakarta.inject.Singleton

import scala.compiletime.uninitialized
// end::imports[]
import io.micronaut.context.annotation.Requires

@Requires(property = "spec.name", value = "TopicInjectionTest")
@Singleton
class OrderPublishers:

  // tag::inject[]
  @Inject
  @Name("orders")
  var orders: Publisher[Order] = uninitialized
  // end::inject[]

  // tag::name[]
  @Inject
  @Name("orders")
  var publisher: Publisher[Order] = uninitialized
  // end::name[]

  // tag::session[]
  @Inject
  @Name("orders")
  @SessionName("Customers")
  var customerOrders: Publisher[Order] = uninitialized
  // end::session[]
