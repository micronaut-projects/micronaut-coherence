import { Subscriber } from "java:com.tangosol.net.topic";

/** Receives the next message of a topic, and fails if none arrives in time. */
export async function receive<T>(subscriber: Subscriber<T>, seconds = 60): Promise<T> {
    let timer: ReturnType<typeof setTimeout> | undefined;
    const late = new Promise<never>((_, reject) => {
        timer = setTimeout(() => reject(new Error("No message arrived in time")), seconds * 1000);
    });
    try {
        return (await Promise.race([subscriber.receive(), late])).getValue();
    } finally {
        clearTimeout(timer);
    }
}
