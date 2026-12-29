package io.micronaut.coherence.docs.transientinjection

// tag::imports[]
import com.oracle.coherence.inject.Injectable
import jakarta.inject.Inject

import scala.compiletime.uninitialized
// end::imports[]

// tag::clazz[]
class InjectableBean(text: String) extends Injectable, Serializable:

  @transient
  @Inject
  var converter: Converter[String, String] = uninitialized

  def getConvertedText: String = converter.convert(text)
// end::clazz[]
