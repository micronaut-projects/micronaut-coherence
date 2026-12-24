package io.micronaut.coherence.docs.messaging

import com.tangosol.net.Session
import io.micronaut.coherence.docs.Waiting.awaitEquals
import io.micronaut.coherence.docs.model.Book
import io.micronaut.coherence.docs.model.Product
import io.micronaut.context.ApplicationContext
import io.micronaut.context.annotation.Property
import io.micronaut.test.extensions.junit5.annotation.MicronautTest
import jakarta.inject.Inject
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono

import java.util
import java.util.concurrent.TimeUnit
import scala.compiletime.uninitialized
import scala.jdk.CollectionConverters.*
import scala.util.Using

@Property(name = "spec.name", value = "MessagingTest")
@MicronautTest
class MessagingTest:

  @Inject
  var applicationContext: ApplicationContext = uninitialized

  @Inject
  var session: Session = uninitialized

  @Inject
  var bookClient: BookClient = uninitialized

  @Inject
  var productListener: ProductListener = uninitialized

  @Inject
  var productElementListener: ProductElementListener = uninitialized

  @Inject
  var syncCommitListener: SyncCommitListener = uninitialized

  @Inject
  var asyncCommitListener: AsyncCommitListener = uninitialized

  @Inject
  var manualCommitListener: ManualCommitListener = uninitialized

  @BeforeEach
  def awaitSubscribers(): Unit = MessagingHelper.awaitSubscribed(applicationContext)

  @Test
  def testPublisherAndListener(): Unit =
    // tag::usage[]
    val client = applicationContext.getBean(classOf[ProductClient])
    client.sendProduct("Blue Trainers")
    // end::usage[]
    client.sendProduct("my-products", "Red Trainers")

    awaitEquals(util.List.of("Blue Trainers", "Red Trainers"))(productListener.products)

  @Test
  def testReactivePublisher(): Unit =
    val subscriber = session.getTopic[Book]("books").createSubscriber()
    def receivedTitle = subscriber.receive().get(1, TimeUnit.MINUTES).getValue.title

    val sent = bookClient.sendBook(Mono.just(new Book("Micronaut in Action", 400))).block()
    assertEquals("Micronaut in Action", sent.title)
    assertEquals("Micronaut in Action", receivedTitle)

    val books = bookClient.sendBooks(Flux.just(new Book("One", 1), new Book("Two", 2))).collectList().block()
    assertEquals(List("One", "Two"), books.asScala.map(_.title).toList)
    assertEquals("One", receivedTitle)
    assertEquals("Two", receivedTitle)

  @Test
  def testCommitStrategies(): Unit =
    publish("products", Product("Trainers", "Acme", 3))

    awaitEquals(1)(productElementListener.elements.size)
    assertEquals("Trainers", productElementListener.elements.get(0).getValue.name)
    awaitEquals(1)(syncCommitListener.products.size)
    awaitEquals(1)(asyncCommitListener.products.size)
    awaitEquals(1)(manualCommitListener.products.size)

  @Test
  def testForwarding(): Unit =
    val quantities = session.getTopic[Int]("product-quantities").createSubscriber()

    publish("awesome-products", Product("Trainers", "Acme", 7))

    // both listeners forward the quantity of the product
    assertEquals(7, quantities.receive().get(1, TimeUnit.MINUTES).getValue)
    assertEquals(7, quantities.receive().get(1, TimeUnit.MINUTES).getValue)

  private def publish(topic: String, product: Product): Unit =
    Using.resource(session.getTopic[Product](topic).createPublisher()): publisher =>
      publisher.publish(product).get(1, TimeUnit.MINUTES)
