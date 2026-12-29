package io.micronaut.coherence.docs.filterbinding

// tag::imports[]
import com.tangosol.util.Extractors
import com.tangosol.util.Filter
import com.tangosol.util.Filters
import io.micronaut.coherence.FilterFactory
import io.micronaut.coherence.docs.model.Person
import jakarta.inject.Singleton
// end::imports[]
import io.micronaut.context.annotation.Requires

@Requires(property = "spec.name", pattern = "NamedMapInjectionTest|FilterBindingTest")
// tag::clazz[]
@AdultMales // <1>
@Singleton // <2>
class AdultMalesFilterFactory extends FilterFactory[AdultMales, Person]:

  override def create(annotation: AdultMales): Filter[Person] = // <3>
    val male: Filter[Person] = Filters.equal("gender", "male")
    val adult: Filter[Person] = Filters.greaterEqual(Extractors.extract[Person, Integer]("age"), 18)
    Filters.all(male, adult).asInstanceOf[Filter[Person]]
// end::clazz[]
