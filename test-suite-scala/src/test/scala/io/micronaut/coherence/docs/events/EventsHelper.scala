package io.micronaut.coherence.docs.events

import com.tangosol.coherence.component.util.daemon.queueProcessor.service.grid.partitionedService.PartitionedCache
import com.tangosol.coherence.component.util.safeService.SafeCacheService
import com.tangosol.net.NamedMap
import io.micronaut.coherence.docs.Waiting.awaitTrue
import org.junit.jupiter.api.Assertions.assertTrue

/**
 * A helper for the event tests: the `@CoherenceEventListener` map listeners are registered
 * asynchronously when a cache is created, so the tests wait for the registration before mutating the caches.
 */
object EventsHelper:

  /**
   * Wait until at least `count` listener registrations exist for the specified map.
   */
  def awaitListeners(map: NamedMap[?, ?], count: Int): Unit =
    assertTrue(awaitTrue(listenerCount(map) >= count), s"Expected at least $count listeners on map ${map.getName}")
    // the remaining listeners of the cache are registered by the same asynchronous task, so wait until no more arrive
    def registered: Boolean =
      val before = listenerCount(map)
      Thread.sleep(500)
      listenerCount(map) == before
    assertTrue(awaitTrue(registered), s"The listeners on map ${map.getName} keep changing")

  private def listenerCount(map: NamedMap[?, ?]): Int =
    val service = map.getService match
      case safe: SafeCacheService => safe.getRunningCacheService
      case other => other
    val listeners = service match
      case cache: PartitionedCache => Option(cache.getStorage(map.getName)).flatMap(storage => Option(storage.getListenerMap))
      case _ => None
    listeners.fold(0)(_.size)
