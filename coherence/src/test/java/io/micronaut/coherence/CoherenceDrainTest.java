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

import com.tangosol.net.Coherence;
import com.tangosol.net.CoherenceConfiguration;
import io.micronaut.context.ApplicationContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CoherenceDrainTest {

    @AfterEach
    void releaseSharedResources() {
        // Some cases deliberately leave global cleanup to the application.
        Coherence.closeAll();
    }

    private RuntimeException failedStart(Map<String, Object> settings) {
        // ApplicationContext.run cannot return a failed context for us to close.
        try (var context = ApplicationContext.builder(settings).build()) {
            return assertThrows(RuntimeException.class, context::start);
        }
    }

    @Test
    void invalidTimeoutFailsBeforeRegisteringAMember() {
        for (String timeout : new String[]{"bad", "0s", "8d"}) {
            RuntimeException error = failedStart(Map.of(Coherence.PROP_DRAIN_TIMEOUT, timeout));
            assertTrue(error.getMessage().contains(Coherence.PROP_DRAIN_TIMEOUT), error::getMessage);
            assertNull(Coherence.getInstance(Coherence.DEFAULT_NAME));
        }
    }

    @Test
    void failedMemberStartLeavesNoManagedInstance() {
        Map<String, Object> settings = Map.of(Coherence.PROP_DRAIN_TIMEOUT, "1s",
                "coherence.localhost", "127.0.0.1",
                "coherence.sessions.default.type", "server",
                "coherence.sessions.default.config", "missing-drain-config.xml");
        var failure = failedStart(settings);
        assertTrue(failure.getMessage().contains("missing-drain-config.xml"), failure::getMessage);
        assertNull(Coherence.getInstance(Coherence.DEFAULT_NAME));
    }

    @Test
    void rejectsAnExistingMemberThatWouldIgnoreTheConfiguredDrain() {
        try (var existing = Coherence.clusterMember()) {
            assertTrue(existing.getConfiguration().getDrainTimeout().isEmpty());
            RuntimeException error = failedStart(Map.of(Coherence.PROP_DRAIN_TIMEOUT, "2m"));
            assertTrue(error.getMessage().contains(Coherence.PROP_DRAIN_TIMEOUT), error::getMessage);
            assertFalse(existing.isStarted());
        }
    }

    @Test
    void rejectsAnExistingManagedMemberWithADifferentTimeout() {
        var config = CoherenceConfiguration.builder().withDrainOnShutdown(Duration.ofSeconds(10)).buildForManagedServer();
        try (var existing = Coherence.clusterMember(config)) {
            var failure = failedStart(Map.of(Coherence.PROP_DRAIN_TIMEOUT, "2m"));
            assertTrue(failure.getMessage().contains(Coherence.PROP_DRAIN_TIMEOUT), failure::getMessage);
            assertFalse(existing.isStarted());
            assertFalse(existing.isClosed());
        }
    }

    @Test
    void remoteModesNeverApplyTheServerDrainPolicy() {
        for (var mode : new Coherence.Mode[]{Coherence.Mode.ClientFixed, Coherence.Mode.Grpc, Coherence.Mode.GrpcFixed}) {
            try (var context = ApplicationContext.run(Map.of("coherence.type", mode.name(),
                    "coherence.sessions.default.type", "client", Coherence.PROP_DRAIN_TIMEOUT, "invalid-for-a-server"))) {
                var client = context.getBean(Coherence.class);
                assertEquals(mode, client.getMode());
                assertTrue(client.getConfiguration().getDrainTimeout().isEmpty());
            }
        }
    }

    @Test
    void rejectsAnExistingDrainingMemberWithAnIndependentShutdownHook() {
        var config = CoherenceConfiguration.builder().withDrainOnShutdown(Duration.ofSeconds(10)).build();
        try (var existing = Coherence.clusterMember(config)) {
            RuntimeException error = failedStart(Map.of());
            assertTrue(error.getMessage().contains("buildForManagedServer"), error::getMessage);
            assertFalse(existing.isStarted());
        }
    }

    @Test
    void disablingGlobalCleanupStillClosesTheManagedBean() {
        try (var other = Coherence.client(CoherenceConfiguration.builder().named("other").build())) {
            Coherence member;
            try (var context = ApplicationContext.run(Map.of("coherence.micronaut.autoCleanup", false,
                    "coherence.localhost", "127.0.0.1"))) {
                member = context.getBean(Coherence.class);
            }
            assertTrue(member.isClosed());
            assertFalse(other.isClosed());
        }
    }

    @Test
    void ordinaryShutdownDoesNotCloseAnUnrelatedDrainingMember() {
        var config = CoherenceConfiguration.builder().named("other")
                .withDrainOnShutdown(Duration.ofSeconds(10)).buildForManagedServer();
        try (var other = Coherence.clusterMember(config)) {
            Coherence member;
            try (var context = ApplicationContext.run(Map.of("coherence.ttl", 0, "coherence.localhost", "127.0.0.1"))) {
                member = context.getBean(Coherence.class);
                assertTrue(member.isStarted());
            }
            assertTrue(member.isClosed());
            assertFalse(other.isClosed());
        }
    }
}
