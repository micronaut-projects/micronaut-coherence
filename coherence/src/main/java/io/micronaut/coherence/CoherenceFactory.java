/*
 * Copyright 2017-2026 original authors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package io.micronaut.coherence;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import io.micronaut.coherence.annotation.Name;

import com.tangosol.net.CacheFactory;
import com.tangosol.net.Cluster;
import com.tangosol.net.Coherence;
import com.tangosol.net.CoherenceConfiguration;
import com.tangosol.net.Session;
import com.tangosol.net.SessionConfiguration;

import io.micronaut.coherence.config.MicronautSystemPropertyResolver;
import io.micronaut.coherence.event.CoherenceEventListenerProcessor;
import io.micronaut.context.ApplicationContext;
import io.micronaut.context.BeanContext;
import io.micronaut.context.annotation.Bean;
import io.micronaut.context.annotation.Factory;
import io.micronaut.context.annotation.Parameter;
import io.micronaut.context.annotation.Property;
import io.micronaut.context.annotation.Prototype;
import io.micronaut.context.event.ShutdownEvent;
import io.micronaut.context.event.StartupEvent;
import io.micronaut.core.annotation.Nullable;
import io.micronaut.core.annotation.Order;
import io.micronaut.core.order.Ordered;
import io.micronaut.core.util.StringUtils;
import io.micronaut.inject.InjectionPoint;
import io.micronaut.inject.qualifiers.Qualifiers;
import io.micronaut.runtime.event.annotation.EventListener;
import jakarta.annotation.PreDestroy;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.inject.Singleton;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * A factory to provide Coherence resources as Micronaut beans.
 *
 * @author Jonathan Knight
 * @since 1.0
 */
@Factory
class CoherenceFactory {
    private static final Logger LOG = LoggerFactory.getLogger(CoherenceFactory.class);

    /**
     * Property controlling the overall {@code mode} of the Coherence instance.
     * Defaults to {@code ClusterMember}. Remote modes never apply the server drain policy.
     */
    @Property(name = "coherence.type", defaultValue = "ClusterMember")
    protected String mode;

    /**
     * The micronaut bean context.
     */
    private final BeanContext beanContext;

    // Retain the actual owner through shutdown, even if it has already left the registry.
    private volatile Coherence drainingMember;

    /**
     * Create the factory after the Coherence property resolver has been initialized.
     *
     * @param beanContext the Micronaut bean context
     * @param resolver the resolver that exposes this context's environment to Coherence
     */
    @Inject
    CoherenceFactory(BeanContext beanContext, MicronautSystemPropertyResolver resolver) {
        this.beanContext = beanContext;
    }

    /**
     * Initialise the Coherence instance on start-up.
     *
     * @param event  the {@link StartupEvent}
     */
    @EventListener
    void onStartupEvent(StartupEvent event) {
        beanContext.getBean(Coherence.class, Qualifiers.byName(Coherence.DEFAULT_NAME));
    }

    /**
     * Creates the default {@link com.tangosol.net.Coherence} instance used by the Micronaut
     * Coherence server.
     * <p>The {@link com.tangosol.net.Coherence} instance is a Micronaut bean and may be injected
     * into application code.</p>
     * <p>The Coherence {@link com.tangosol.net.Session Sessions} created by the Coherence instance
     * will include the default session using the default cache configuration
     * and any other sessions configured from any {@link com.tangosol.net.SessionConfiguration}
     * beans.</p>
     *
     * @param configurations     zero or more {@link com.tangosol.net.SessionConfiguration} beans
     * @param providers          zero or more {@link SessionConfigurationProvider} beans
     * @param lifecycleListeners zero or more {@link com.tangosol.net.Coherence.LifecycleListener} beans
     * @param listenerProcessor  the CoherenceEventListenerProcessor that discovers event interceptor methods
     *
     * @return the default {@link com.tangosol.net.Coherence} instance used by the Micronaut
     */
    @Singleton
    @Bean(preDestroy = "shutdownManaged")
    @Named()
    Coherence getCoherence(SessionConfiguration[] configurations,
                           SessionConfigurationProvider[] providers,
                           Coherence.LifecycleListener[] lifecycleListeners,
                           CoherenceEventListenerProcessor listenerProcessor) {

        LOG.info("Creating default Coherence instance.");

        Coherence coherence;
        synchronized (this) {
            coherence = Coherence.getInstance(Coherence.DEFAULT_NAME);
            if (coherence == null) {
                Coherence.Mode cohMode = getMode();
                CoherenceConfiguration.Builder builder = CoherenceConfiguration.builder()
                        .withSessions(collectConfigurations(cohMode, configurations, providers))
                        .withEventInterceptors(lifecycleListeners)
                        .withEventInterceptors(listenerProcessor.getInterceptors());

                if (cohMode.isClusterMember()) {
                    coherence = Coherence.clusterMember(builder.buildForManagedServer());
                } else if (cohMode == Coherence.Mode.Client) {
                    // Preserve Coherence's own selection via the coherence.client property.
                    coherence = Coherence.client(builder.build());
                } else {
                    coherence = Coherence.clientBuilder(builder.build(), cohMode).build();
                }
            } else if (coherence.getMode().isClusterMember()) {
                // An existing member cannot change policy. Let core parse the application's
                // request without rediscovering sessions or overriding a programmatic default.
                var requested = CoherenceConfiguration.builder().discoverSessions(false)
                        .buildForManagedServer().getDrainTimeout();
                var existing = coherence.getConfiguration().getDrainTimeout();
                if (requested.isPresent() && !requested.equals(existing)) {
                    throw new IllegalStateException("The existing default member has drain timeout "
                            + existing.map(Object::toString).orElse("disabled") + " but "
                            + Coherence.PROP_DRAIN_TIMEOUT + " requests " + requested.get()
                            + ". Let Micronaut create the member or configure the same timeout.");
                }
            }
            if (drainsOnShutdown(coherence)) {
                if (coherence.getConfiguration().isShutdownHookEnabled()) {
                    throw new IllegalStateException("Use buildForManagedServer() for a Micronaut-managed draining member");
                }
                drainingMember = coherence;
            }
        }

        try {
            coherence.start().join();
            return coherence;
        } catch (RuntimeException failure) {
            // A failed factory method has no bean destruction callback.
            if (drainingMember == coherence) {
                try {
                    coherence.shutdownManaged();
                } catch (RuntimeException cleanupFailure) {
                    failure.addSuppressed(cleanupFailure);
                }
            }
            throw failure;
        }
    }

    /**
     * Create a {@link com.tangosol.net.Session} from the qualifiers on the specified
     * injection point.
     *
     * @param injectionPoint the optional injection point that the {@link com.tangosol.net.Session}
     *                       will be injected into
     * @param name           the optional name of the session to return
     *
     * @return a {@link com.tangosol.net.Session}
     */
    @Prototype
    Session getSession(@Nullable InjectionPoint<?> injectionPoint, @Parameter @Nullable String name) {
        String sessionName;
        if (injectionPoint != null) {
            sessionName = injectionPoint.findAnnotation(Name.class)
                    .flatMap(value -> value.getValue(String.class))
                    .orElse(Coherence.DEFAULT_NAME);
        } else if (StringUtils.isNotEmpty(name)) {
            sessionName = name;
        } else {
            sessionName = Coherence.DEFAULT_NAME;
        }

        // ensure that Coherence is started before attempting to get a session
        beanContext.getBean(Coherence.class, Qualifiers.byName(Coherence.DEFAULT_NAME));

        return Coherence.findSession(sessionName)
                .orElseThrow(() -> new IllegalStateException("No Session has been configured with the name " + sessionName));
    }

    /**
     * Return the Coherence {@link Cluster}.
     *
     * @return the Coherence {@link Cluster} (which may or may not be running)
     */
    @Prototype
    Cluster getCluster() {
        return CacheFactory.getCluster();
    }

    /**
     * Collect all of the {@link SessionConfiguration} and {@link SessionConfigurationProvider} beans into
     * a definitive collection of configurations.
     * <p>If two configurations with the same {@link com.tangosol.net.SessionConfiguration#getName() name} are found
     * the first one discovered wins.</p>
     *
     * @param mode           the {@link Coherence.Mode mode} the {@link Coherence} instance is for
     * @param configurations the {@link com.tangosol.net.SessionConfiguration} beans
     * @param providers      the {@link SessionConfigurationProvider} beans
     *
     * @return the definitive collection of configurations to use
     */
    static Collection<SessionConfiguration> collectConfigurations(Coherence.Mode mode,
                                                                  SessionConfiguration[] configurations,
                                                                  SessionConfigurationProvider[] providers) {

        List<SessionConfiguration> allConfigs = new ArrayList<>(Arrays.asList(configurations));
        boolean filterServerSessions = !mode.isClusterMember();

        Arrays.stream(providers)
                .filter(p -> {
                    if (p instanceof AbstractSessionConfigurationBean b) {
                        return !filterServerSessions || !b.getType().equals(SessionType.server);
                    }
                    return false;
                })
                .map(SessionConfigurationProvider::getConfiguration)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .forEach(allConfigs::add);

        // sort the configurations by priority - highest first
        allConfigs.sort(Comparator.reverseOrder());

        Map<String, SessionConfiguration> configMap = new HashMap<>();
        for (SessionConfiguration cfg : allConfigs) {
            if (cfg.isEnabled()) {
                configMap.putIfAbsent(cfg.getName(), cfg);
            }
        }

        return configMap.values();
    }

    private static boolean drainsOnShutdown(Coherence coherence) {
        return coherence.getMode().isClusterMember() && coherence.getConfiguration().getDrainTimeout().isPresent();
    }

    /**
     * Wait for graceful shutdown listeners, then drain before Micronaut destroys beans.
     * The bean destruction callback also covers destruction without a shutdown event.
     *
     * @param event the application context shutdown event
     */
    @EventListener
    @Order(Ordered.LOWEST_PRECEDENCE)
    void onShutdownEvent(ShutdownEvent event) {
        Coherence member = drainingMember;
        if (member != null) {
            member.shutdownManaged();
        }
    }

    /**
     * Release shared resources on ordinary shutdown. A draining member manages its own
     * cleanup and must never be retried by another context's global cleanup.
     * <p>This behaviour can be overridden by setting the configuration property
     * {@code coherence.micronaut.autoCleanup} to {@code false}.</p>
     *
     * @param ctx the application context
     */
    @PreDestroy
    public void shutdownCoherence(ApplicationContext ctx) {
        Boolean cleanUp = ctx.getEnvironment().getProperty("coherence.micronaut.autoCleanup", Boolean.class)
                .orElse(Boolean.TRUE);
        if (cleanUp && drainingMember == null
                && Coherence.getInstances().stream().noneMatch(CoherenceFactory::drainsOnShutdown)) {
            LOG.info("Stopping Coherence");
            Coherence.closeAll();
            LOG.info("Stopped Coherence");
        }
    }

    protected Coherence.Mode getMode() {
        try {
            return Coherence.Mode.valueOf(mode);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid Coherence mode configured: " + mode);
        }
    }
}
