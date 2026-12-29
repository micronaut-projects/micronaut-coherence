package io.micronaut.coherence.docs.transientinjection

/**
 * A service that converts values.
 *
 * @tparam F the type to convert from
 * @tparam T the type to convert to
 */
trait Converter[F, T]:

  def convert(value: F): T
