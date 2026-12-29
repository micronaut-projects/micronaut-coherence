package io.micronaut.coherence.docs.injection.subscriber

import com.tangosol.net.topic.Subscriber
import io.micronaut.coherence.docs.injection.publisher
import io.micronaut.coherence.docs.injection.topics
import io.micronaut.coherence.docs.model.Order
import io.micronaut.context.annotation.Property
import io.micronaut.test.extensions.junit5.annotation.MicronautTest
import jakarta.inject.Inject
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Test

import java.util.concurrent.TimeUnit
import scala.compiletime.uninitialized

@Property(name = "spec.name", value = "TopicInjectionTest")
@MicronautTest
class TopicInjectionTest:

  @Inject
  var topicsBean: topics.TopicsBean = uninitialized

  @Inject
  var someBean: topics.SomeBean = uninitialized

  @Inject
  var orderProcessor: topics.OrderProcessor = uninitialized

  @Inject
  var orderPublishers: publisher.OrderPublishers = uninitialized

  @Inject
  var orderController: publisher.OrderController = uninitialized

  @Inject
  var orderSubscribers: OrderSubscribers = uninitialized

  @Inject
  var orderSubscriberController: OrderController = uninitialized

  @Inject
  var filteredOrderController: FilteredOrderController = uninitialized

  @Inject
  var groupOrderController: GroupOrderController = uninitialized

  @Inject
  var transformedOrderController: TransformedOrderController = uninitialized

  @Test
  def testInjectNamedTopic(): Unit =
    assertEquals("people", topicsBean.people.getName)
    assertEquals("orders", topicsBean.orders.getName)
    assertEquals("orders", someBean.topic.getName)
    assertEquals("orders", topicsBean.topic.getName)
    assertEquals("orders", orderProcessor.orders.getName)
    // the "Customers" session owns a different topic named "orders"
    assertNotEquals(topicsBean.orders.getService, topicsBean.topic.getService)
    assertEquals(topicsBean.topic.getService, orderProcessor.orders.getService)

  @Test
  def testPublishAndSubscribe(): Unit =
    orderPublishers.orders.publish(Order(1, "homer", "AB1234")).join()

    assertEquals("AB1234", receive(orderSubscribers.orders).productId)
    assertEquals("AB1234", receive(orderSubscribers.subscriber).productId)
    assertEquals("AB1234", receive(orderSubscriberController.topic).productId)
    assertEquals("AB1234", receive(orderSubscribers.filteredOrders).productId)
    assertEquals("AB1234", receive(filteredOrderController.topic).productId)
    assertEquals("AB1234", receive(orderSubscribers.productIds))
    assertEquals("AB1234", receive(transformedOrderController.topic))

    // the two subscribers of the "accounts" group share the messages of the topic: one of them receives the order
    val received = orderSubscribers.accountOrders.receive()
      .applyToEither(groupOrderController.topic.receive(), _.getValue)
      .get(1, TimeUnit.MINUTES)
    assertEquals("AB1234", received.productId)

    orderPublishers.publisher.publish(Order(2, "marge", "XY9999")).join()
    orderController.topic.publish(Order(3, "bart", "AB1234")).join()

    // the filtered subscribers only receive the orders of product AB1234
    assertEquals(3, receive(orderSubscribers.filteredOrders).orderId)
    assertEquals(3, receive(filteredOrderController.topic).orderId)
    assertEquals(2, receive(orderSubscribers.orders).orderId)
    assertEquals(3, receive(orderSubscribers.orders).orderId)

  @Test
  def testPublishAndSubscribeInSession(): Unit =
    orderPublishers.customerOrders.publish(Order(4, "lisa", "AB1234")).join()

    assertEquals(4, receive(orderSubscribers.customerOrders).orderId)

  private def receive[T](subscriber: Subscriber[T]): T = subscriber.receive().get(1, TimeUnit.MINUTES).getValue
