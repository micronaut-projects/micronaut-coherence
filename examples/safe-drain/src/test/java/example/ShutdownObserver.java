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

import com.tangosol.net.Coherence;
import com.tangosol.net.DrainStatus;
import io.micronaut.context.annotation.Requires;
import io.micronaut.runtime.event.annotation.EventListener;
import io.micronaut.runtime.graceful.GracefulShutdownCapable;
import io.micronaut.runtime.server.event.ServerStartupEvent;
import jakarta.annotation.PreDestroy;
import jakarta.inject.Singleton;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.TimeUnit;
import java.util.function.BooleanSupplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Test-only participant in the real server shutdown, including operator intervention. */
@Singleton
@Requires(property = "test.directory")
class ShutdownObserver implements GracefulShutdownCapable {
    private final Coherence member;
    private Thread administrator;
    private final Path directory = Path.of(System.getProperty("test.directory"));

    ShutdownObserver(Coherence member) {
        this.member = member;
    }

    @EventListener
    void ready(ServerStartupEvent event) throws IOException {
        String role = System.getProperty("coherence.member");
        if ("target".equals(role)) {
            assertEquals(Duration.ofSeconds(2), member.getConfiguration().getDrainTimeout().orElseThrow());
            assertFalse(member.getConfiguration().isShutdownHookEnabled());
        }
        var file = Files.writeString(directory.resolve(role + ".tmp"), Integer.toString(event.getSource().getPort()));
        Files.move(file, directory.resolve(role + ".port"));
    }

    @Override
    public CompletionStage<?> shutdownGracefully() {
        assertTrue(member.isStarted());
        assertTrue(member.getCluster().getLocalMember().getCurrentDrain().isEmpty());
        var work = new CompletableFuture<Void>();
        administrator = Thread.ofPlatform().name("test-administrator").start(() -> recover(work));
        return work;
    }

    private void recover(CompletableFuture<Void> work) {
        try {
            var cluster = member.getCluster();
            var local = cluster.getLocalMember();
            Files.createFile(directory.resolve("work-started"));
            await(() -> Files.exists(directory.resolve("finish-work")));
            assertTrue(member.isStarted());
            assertTrue(local.getCurrentDrain().isEmpty());
            work.complete(null);

            await(() -> local.getCurrentDrain()
                    .map(d -> d.getStatus().getState() == DrainStatus.State.TIMED_OUT).orElse(false));
            var drain = local.getCurrentDrain().orElseThrow();
            assertTrue(member.isStarted());
            assertEquals("pending", member.getSession().getMap("orders").get(42));
            Files.createFile(directory.resolve("timed-out"));

            await(() -> cluster.getMemberSet().size() == 3);
            assertEquals(1, drain.getStatus().getAttempt());
            var result = drain.resume(Duration.ofSeconds(45)).toCompletableFuture().get(50, TimeUnit.SECONDS);
            assertTrue(result.isReadyToStop());
            assertEquals(2, result.getAttempt());
            Files.createFile(directory.resolve("resumed"));
        } catch (Exception | AssertionError failure) {
            work.completeExceptionally(failure);
            // The parent must also see failures after graceful work has completed.
            try {
                var file = Files.writeString(directory.resolve("failure.tmp"), failure.toString());
                Files.move(file, directory.resolve("failure"));
            } catch (IOException e) {
                failure.addSuppressed(e);
            }
            throw new IllegalStateException(failure);
        }
    }

    @PreDestroy
    void destroyed() throws IOException, InterruptedException {
        assertTrue(member.isClosed());
        // Keep the JVM hook alive until the test administrator records the resume result.
        assertTrue(administrator.join(Duration.ofSeconds(5)));
        Files.createFile(directory.resolve("destroyed"));
    }

    static void await(BooleanSupplier condition) throws InterruptedException {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(75);
        while (!condition.getAsBoolean()) {
            assertTrue(System.nanoTime() < deadline, "Timed out waiting for member state");
            Thread.sleep(100);
        }
    }
}
