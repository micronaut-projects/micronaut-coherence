package io.micronaut.coherence.docs.model

import scala.beans.BeanProperty

/**
 * A person stored in the `people` map of the examples. Coherence reads the properties with their getters.
 */
case class Person(
  @BeanProperty firstName: String,
  @BeanProperty lastName: String,
  @BeanProperty age: Int,
  @BeanProperty gender: String
)
