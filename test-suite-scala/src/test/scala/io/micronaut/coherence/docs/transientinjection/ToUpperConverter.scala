package io.micronaut.coherence.docs.transientinjection

// tag::imports[]
import jakarta.inject.Singleton
// end::imports[]

// tag::clazz[]
@Singleton
class ToUpperConverter extends Converter[String, String]:

  override def convert(s: String): String = s.toUpperCase
// end::clazz[]
