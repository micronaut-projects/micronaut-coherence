/** Waits until a condition holds: events and messages arrive some time after they are sent. */
export async function eventually(condition: () => boolean, seconds = 30): Promise<void> {
    const deadline = Date.now() + seconds * 1000;
    while (!condition()) {
        if (Date.now() > deadline) {
            throw new Error("The condition did not hold in time");
        }
        await new Promise<void>(resolve => setTimeout(resolve, 50));
    }
}
