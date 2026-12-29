package io.micronaut.coherence.docs.messaging

import io.micronaut.context.ApplicationContext
import io.micronaut.coherence.docs.Waiting.awaitTrue
import org.junit.jupiter.api.Assertions.assertTrue

import scala.concurrent.duration.*

/**
 * A helper for the messaging tests: the subscribers of the `@CoherenceTopicListener` methods are created
 * asynchronously when Coherence starts, so the tests wait for them before publishing messages.
 */
object MessagingHelper:

  def awaitSubscribed(context: ApplicationContext): Unit =
    val processorType = Class.forName("io.micronaut.coherence.messaging.CoherenceTopicListenerProcessor")
    val processor = context.getBean(processorType)
    val isSubscribed = processorType.getMethod("isSubscribed")
    isSubscribed.setAccessible(true)
    assertTrue(awaitTrue(isSubscribed.invoke(processor) == true, 60.seconds), "The topic listeners were not subscribed in time")
