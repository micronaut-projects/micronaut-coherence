package io.micronaut.coherence.docs.events.mapevents

// tag::imports[]
import com.tangosol.util.MapEvent
import io.micronaut.coherence.annotation.CoherenceEventListener
import io.micronaut.coherence.annotation.Inserted
import io.micronaut.coherence.annotation.MapName
import io.micronaut.coherence.annotation.PropertyExtractor
import jakarta.inject.Singleton

import java.util
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList
// end::imports[]
import io.micronaut.context.annotation.Requires

@Requires(property = "spec.name", value = "MapEventsTest")
@Singleton
class TransformedListener:

  val customerIds = CopyOnWriteArrayList[String]()
  val newOrders = ConcurrentHashMap[Long, String]()

  // tag::extractor[]
  @CoherenceEventListener
  @PropertyExtractor("customerId") // <1>
  def onOrder(
    @MapName("orders") // <2>
    event: MapEvent[String, String] // <3>
  ): Unit =
    customerIds.add(event.getNewValue) // process event...
  // end::extractor[]

  // tag::extractors[]
  @CoherenceEventListener
  @PropertyExtractor("customerId") // <1>
  @PropertyExtractor("orderId")
  def onNewOrder(
    @Inserted // <2>
    @MapName("orders")
    event: MapEvent[String, util.List[Object]] // <3>
  ): Unit =
    val values = event.getNewValue
    val customerId = values.get(0).asInstanceOf[String] // <4>
    val orderId = values.get(1).asInstanceOf[Long]
    newOrders.put(orderId, customerId)
  // end::extractors[]
