package io.micronaut.coherence.docs.messaging

// tag::imports[]
import io.micronaut.coherence.annotation.CoherenceTopicListener
import io.micronaut.coherence.annotation.Topic
import io.micronaut.coherence.docs.model.Product
import io.micronaut.messaging.annotation.SendTo
// end::imports[]
import io.micronaut.context.annotation.Requires

@Requires(property = "spec.name", value = "MessagingTest")
// tag::clazz[]
@CoherenceTopicListener
class ProductQuantityListener:

  @Topic(Array("awesome-products")) // <1>
  @SendTo(Array("product-quantities")) // <2>
  def receive(product: Product): Int =
    println(s"Got Product - ${product.name} by ${product.brand}")
    product.quantity // <3>
// end::clazz[]
