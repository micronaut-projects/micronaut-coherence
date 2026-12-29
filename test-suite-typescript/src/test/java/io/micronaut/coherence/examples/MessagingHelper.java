package io.micronaut.coherence.examples;

import io.micronaut.context.ApplicationContext;

import java.lang.reflect.Method;

/**
 * A helper for the messaging tests: the subscribers of the {@code @CoherenceTopicListener} methods are created
 * asynchronously when Coherence starts, so the tests wait for them before publishing messages.
 */
public final class MessagingHelper {

    private MessagingHelper() {
    }

    public static boolean isSubscribed(ApplicationContext context) {
        try {
            Class<?> type = Class.forName("io.micronaut.coherence.messaging.CoherenceTopicListenerProcessor");
            Method method = type.getMethod("isSubscribed");
            method.setAccessible(true);
            return Boolean.TRUE.equals(method.invoke(context.getBean(type)));
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
