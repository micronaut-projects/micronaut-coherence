package io.micronaut.coherence.docs.messaging

// tag::imports[]
import io.micronaut.coherence.annotation.CoherencePublisher
import io.micronaut.coherence.annotation.Topic
// end::imports[]
import io.micronaut.context.annotation.Requires

@Requires(property = "spec.name", value = "MessagingTest")
// tag::clazz[]
@CoherencePublisher // <1>
trait ProductClient:

  @Topic(Array("my-products")) // <2>
  def sendProduct(message: String): Unit // <3>

  def sendProduct(@Topic topic: String, message: String): Unit // <4>
// end::clazz[]
