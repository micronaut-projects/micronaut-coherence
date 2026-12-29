package io.micronaut.coherence.docs.injection.topics

// tag::imports[]
import com.tangosol.net.topic.NamedTopic
import io.micronaut.coherence.annotation.Name
import io.micronaut.coherence.annotation.SessionName
import io.micronaut.coherence.docs.model.Order
import io.micronaut.coherence.docs.model.Person
import jakarta.inject.Inject
import jakarta.inject.Singleton

import scala.compiletime.uninitialized
// end::imports[]
import io.micronaut.context.annotation.Requires

@Requires(property = "spec.name", value = "TopicInjectionTest")
@Singleton
class TopicsBean:

  // tag::inject[]
  @Inject
  @Name("people")
  var people: NamedTopic[Person] = uninitialized
  // end::inject[]

  // tag::name[]
  @Inject
  @Name("orders")
  var orders: NamedTopic[Order] = uninitialized
  // end::name[]

  // tag::session[]
  @Inject
  @SessionName("Customers")
  @Name("orders")
  var topic: NamedTopic[Order] = uninitialized
  // end::session[]
