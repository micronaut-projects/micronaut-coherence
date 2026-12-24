package io.micronaut.coherence.docs

import org.junit.jupiter.api.Assertions.assertEquals

import scala.annotation.tailrec
import scala.concurrent.duration.*

/**
 * Coherence sends events and messages asynchronously, so the tests wait for them.
 */
object Waiting:

  def awaitEquals[T](expected: T)(actual: => T): Unit =
    awaitTrue(expected == actual)
    assertEquals(expected, actual)

  /**
   * Waits until the condition is true, or the time is over.
   */
  def awaitTrue(condition: => Boolean, timeout: FiniteDuration = 30.seconds): Boolean =
    val deadline = timeout.fromNow

    @tailrec
    def check(): Boolean =
      if condition then true
      else if deadline.isOverdue() then false
      else
        Thread.sleep(50)
        check()

    check()
