package io.micronaut.coherence.docs.repository

// tag::imports[]
import com.tangosol.util.UUID
import io.micronaut.coherence.data.annotation.CoherenceRepository
import io.micronaut.coherence.docs.model.Book
import io.micronaut.data.repository.CrudRepository

import java.util
// end::imports[]

// tag::clazz[]
@CoherenceRepository("book")
trait BookRepository extends CrudRepository[Book, UUID]:

  def findByTitleStartingWith(keyword: String): util.List[Book]
// end::clazz[]
