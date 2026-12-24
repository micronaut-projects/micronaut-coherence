package io.micronaut.coherence.docs.model

import com.tangosol.util.UUID
import io.micronaut.data.annotation.Id
import io.micronaut.data.annotation.MappedEntity

import scala.beans.BeanProperty

/**
 * A book entity stored by the Micronaut Data repositories of the examples.
 */
@MappedEntity
case class Book(@Id @BeanProperty uuid: UUID, @BeanProperty title: String, @BeanProperty pages: Int):

  def this(title: String, pages: Int) = this(UUID(), title, pages)
