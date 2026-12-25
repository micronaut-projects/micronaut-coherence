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
package example;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledOnOs;
import org.junit.jupiter.api.condition.OS;
import org.junit.jupiter.api.io.CleanupMode;
import org.junit.jupiter.api.io.TempDir;

import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SafeDrainTest {
    @TempDir(cleanup = CleanupMode.ON_SUCCESS)
    Path directory;

    private final List<Process> children = new ArrayList<>();
    private final String cluster = "orders-" + UUID.randomUUID();
    private int clusterPort;

    @Test
    @DisabledOnOs(OS.WINDOWS) // Process.destroy() must deliver SIGTERM to the JVM.
    void sigtermWaitsForExplicitRecoveryBeforeDestroyingBeans() throws Exception {
        try (var socket = new ServerSocket(0, 1, InetAddress.getLoopbackAddress())) {
            clusterPort = socket.getLocalPort();
        }
        try (var client = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).build()) {
            launch("first");
            var target = launch("target");
            request(client, "target", true);
            target.destroy();
            awaitFile(target, "work-started");
            // Finish an independent request while the target still has graceful work in flight.
            request(client, "first", false);
            assertFalse(Files.exists(directory.resolve("destroyed")));
            Files.createFile(directory.resolve("finish-work"));
            awaitFile(target, "timed-out");
            assertTrue(target.isAlive());
            assertFalse(Files.exists(directory.resolve("destroyed")));

            launch("replacement");
            awaitFile(target, "resumed");
            assertTrue(target.waitFor(90, TimeUnit.SECONDS), directory::toString);
            assertTrue(Files.exists(directory.resolve("destroyed")), directory::toString);
            request(client, "first", false);
        } finally {
            children.stream().filter(Process::isAlive).forEach(Process::destroyForcibly);
            for (var child : children) {
                child.waitFor(10, TimeUnit.SECONDS);
            }
        }
    }

    private Process launch(String role) throws Exception {
        String classpath = System.getProperty("test.runtime.classpath", System.getProperty("java.class.path"));
        var builder = new ProcessBuilder(Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                "-Xmx256m", "-XX:ActiveProcessorCount=2", "-cp", classpath,
                "-Djava.net.preferIPv4Stack=true", "-Dtest.directory=" + directory,
                "-Dcoherence.cluster=" + cluster, "-Dcoherence.clusterport=" + clusterPort,
                "-Dcoherence.member=" + role, "-Dmicronaut.server.port=-1", Application.class.getName());
        builder.environment().remove("MICRONAUT_ENVIRONMENTS");
        builder.environment().remove("COHERENCE_SERVER_DRAIN_TIMEOUT");
        if ("target".equals(role)) {
            builder.environment().put("MICRONAUT_ENVIRONMENTS", "drain");
            builder.environment().put("COHERENCE_SERVER_DRAIN_TIMEOUT", "2s");
        }
        var child = builder.redirectErrorStream(true).redirectOutput(directory.resolve(role + ".log").toFile()).start();
        children.add(child);
        awaitFile(child, role + ".port");
        return child;
    }

    private void awaitFile(Process child, String name) throws Exception {
        Path marker = directory.resolve(name);
        Path failure = directory.resolve("failure");
        ShutdownObserver.await(() -> Files.exists(marker) || Files.exists(failure) || !child.isAlive());
        if (Files.exists(failure)) {
            throw new AssertionError(Files.readString(failure) + ", see logs in " + directory);
        }
        assertTrue(Files.exists(marker), () -> "Missing " + name + ", see logs in " + directory);
    }

    private void request(HttpClient client, String role, boolean write) throws Exception {
        String port = Files.readString(directory.resolve(role + ".port"));
        var uri = URI.create("http://127.0.0.1:" + port + "/orders/42" + (write ? "/pending" : ""));
        var request = HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(15));
        if (write) {
            request.PUT(HttpRequest.BodyPublishers.noBody());
        }
        var response = client.send(request.build(), HttpResponse.BodyHandlers.ofString());
        assertEquals(200, response.statusCode(), response::body);
        assertEquals("pending", response.body());
    }
}
