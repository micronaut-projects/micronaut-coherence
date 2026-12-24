package io.micronaut.coherence.docs.model

import scala.beans.BeanProperty

/**
 * An order stored in the `orders` map and published to the `orders` topic of the examples. Coherence reads the properties with their getters.
 */
case class Order(
  @BeanProperty orderId: Long,
  @BeanProperty customerId: String,
  @BeanProperty productId: String
)
