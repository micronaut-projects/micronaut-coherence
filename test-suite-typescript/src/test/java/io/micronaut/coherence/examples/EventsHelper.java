package io.micronaut.coherence.examples;

import com.tangosol.coherence.component.util.daemon.queueProcessor.service.grid.partitionedService.PartitionedCache;
import com.tangosol.coherence.component.util.daemon.queueProcessor.service.grid.partitionedService.partitionedCache.Storage;
import com.tangosol.coherence.component.util.safeService.SafeCacheService;
import com.tangosol.net.CacheService;
import com.tangosol.net.NamedMap;

import java.util.Map;

/**
 * A helper for the event tests: the {@code @CoherenceEventListener} map listeners are registered
 * asynchronously when a cache is created, so the tests wait until they are counted here before mutating the caches.
 */
public final class EventsHelper {

    private EventsHelper() {
    }

    public static int getListenerCount(NamedMap<?, ?> map) {
        CacheService service = map.getService();
        if (service instanceof SafeCacheService safeCacheService) {
            service = safeCacheService.getRunningCacheService();
        }
        Storage storage = service instanceof PartitionedCache partitionedCache
                ? partitionedCache.getStorage(map.getName())
                : null;
        if (storage == null) {
            return 0;
        }
        Map<?, ?> listeners = storage.getListenerMap();
        return listeners != null ? listeners.size() : 0;
    }
}
