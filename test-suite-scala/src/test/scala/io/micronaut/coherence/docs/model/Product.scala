package io.micronaut.coherence.docs.model

import scala.beans.BeanProperty

/**
 * A product published to the topics of the messaging examples. Coherence reads the properties with their getters.
 */
case class Product(
  @BeanProperty name: String,
  @BeanProperty brand: String,
  @BeanProperty quantity: Int
)
