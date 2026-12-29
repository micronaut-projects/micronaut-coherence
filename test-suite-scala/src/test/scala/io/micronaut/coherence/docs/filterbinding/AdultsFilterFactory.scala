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

@Requires(property = "spec.name", value = "FilterBindingTest")
// tag::clazz[]
@Adults("")
@Singleton
class AdultsFilterFactory extends FilterFactory[Adults, Person]:

  override def create(annotation: Adults): Filter[Person] = // <1>
    val gender: Filter[Person] = Filters.equal("gender", annotation.value)
    val adult: Filter[Person] = Filters.greaterEqual(Extractors.extract[Person, Integer]("age"), 18)
    Filters.all(gender, adult).asInstanceOf[Filter[Person]]
// end::clazz[]
