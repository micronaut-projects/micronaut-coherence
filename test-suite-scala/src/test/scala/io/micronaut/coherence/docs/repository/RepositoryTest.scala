package io.micronaut.coherence.docs.repository

import com.tangosol.util.Extractors
import com.tangosol.util.Filters
import io.micronaut.coherence.docs.model.Book
import io.micronaut.test.extensions.junit5.annotation.MicronautTest
import jakarta.inject.Inject
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

import java.util.concurrent.TimeUnit
import scala.compiletime.uninitialized
import scala.jdk.CollectionConverters.*

@MicronautTest
class RepositoryTest:

  @Inject
  var bookRepository: BookRepository = uninitialized

  @Inject
  var coherenceBookRepository: CoherenceBookRepository = uninitialized

  @Inject
  var coherenceAsyncBookRepository: CoherenceAsyncBookRepository = uninitialized

  @Test
  def testRepositories(): Unit =
    val book = bookRepository.save(new Book("Micronaut in Action", 400))

    assertEquals(1, bookRepository.count())
    assertTrue(bookRepository.findById(book.uuid).isPresent)
    assertEquals(List("Micronaut in Action"), bookRepository.findByTitleStartingWith("Micronaut").asScala.map(_.title).toList)

    // the Coherence repositories expose the Coherence API, for example filters, on the same "book" cache
    assertEquals(1, coherenceBookRepository.count())
    val longBooks = coherenceBookRepository.getAll(Filters.greater(Extractors.extract[Book, Integer]("pages"), 100))
    assertEquals(List(book.uuid), longBooks.asScala.map(_.uuid).toList)
    assertEquals(1L, coherenceAsyncBookRepository.count().get(1, TimeUnit.MINUTES))

    bookRepository.deleteAll()
    assertEquals(0, coherenceBookRepository.count())
