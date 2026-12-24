package io.micronaut.coherence.docs.xmlinjection

// tag::imports[]
import com.tangosol.net.events.EventInterceptor
import com.tangosol.net.events.annotation.EntryEvents
import com.tangosol.net.events.annotation.Interceptor
import com.tangosol.net.events.partition.cache.EntryEvent
import jakarta.inject.Named
import jakarta.inject.Singleton

import java.util.concurrent.CopyOnWriteArrayList
// end::imports[]

// tag::clazz[]
@Singleton
@Named("Foo") // <1>
@Interceptor
@EntryEvents(Array(EntryEvent.Type.INSERTED, EntryEvent.Type.UPDATED, EntryEvent.Type.REMOVED))
class MyInterceptor extends EventInterceptor[EntryEvent[?, ?]]:

  val events = CopyOnWriteArrayList[String]()

  override def onEvent(event: EntryEvent[?, ?]): Unit =
    events.add(s"${event.getType}:${event.getKey}") // process the event.
// end::clazz[]
