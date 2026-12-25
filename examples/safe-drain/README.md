# Safe member drain in Micronaut

This example runs three local Micronaut HTTP servers backed by the same Coherence `orders`
cache. The [cache configuration](src/main/resources/orders-cache-config.xml) keeps one
synchronous backup. Only the member with the [drain environment](src/main/resources/application-drain.yml)
enabled drains on shutdown. The two survivors can retain both copies.

Use JDK 25 and a POSIX shell. Run all commands in the same shell from the repository root.
The example requires Coherence CE 27.01 or later.

## Start the members

```sh
./gradlew :test-suite-safe-drain:installDist
orders=examples/safe-drain/build/install/orders/bin/orders
MICRONAUT_SERVER_PORT=8081 "$orders" >first.log 2>&1 &
first=$!
MICRONAUT_SERVER_PORT=8082 "$orders" >second.log 2>&1 &
second=$!
MICRONAUT_SERVER_PORT=8083 MICRONAUT_ENVIRONMENTS=drain "$orders" >target.log 2>&1 &
target=$!
```

Wait for `Startup completed` in all three logs. Each process joins the same loopback
cluster on port 37574. Choose free HTTP ports if these are already in use.

## Write, remove, and read

```sh
curl -fsS -X PUT http://127.0.0.1:8083/orders/42/pending
curl -fsS http://127.0.0.1:8081/orders/42
kill -TERM "$target"
wait "$target" || test "$?" -eq 143
curl -fsS http://127.0.0.1:8082/orders/42
```

All three requests should return `pending`. The target stops accepting requests and
waits for Coherence to evacuate its partitions before exiting. A JVM terminated by
`SIGTERM` normally returns status 143. Check `target.log` for shutdown progress.

After the target exits, stop the remaining demo processes. This discards the in-memory data.

```sh
kill -TERM "$first" "$second"
```

## Exercise a timeout

Run `./gradlew :test-suite-safe-drain:test` on macOS or Linux. The test starts just one
survivor and the target, overrides the target timeout with `COHERENCE_SERVER_DRAIN_TIMEOUT=2s`,
and sends `SIGTERM`. It verifies that storage stays available and bean destruction waits.
After a replacement starts, a test-only administrator resumes the same operation. The
test verifies that shutdown finishes and the survivor can still read the order.

In a deployment, keep an independent management connection available for recovery.
The [guide](../../src/main/docs/guide/bootstrap/safeDrain.adoc) explains capacity
requirements, timeout handling and termination deadlines.
