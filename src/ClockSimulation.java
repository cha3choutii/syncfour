import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class ClockSimulation {

    private static class Node implements AutoCloseable {
        private final String name;
        private final LamportClock clock = new LamportClock();
        private final ExecutorService worker;

        Node(String name) {
            this.name = name;

            worker = Executors.newSingleThreadExecutor(
                task -> new Thread(task, "Node-" + name)
            );
        }

        CompletableFuture<Void> localEvent(String description) {
            return CompletableFuture.runAsync(() -> {
                long timestamp = clock.tick();
                log(timestamp, "LOCAL: " + description);
            }, worker);
        }

        CompletableFuture<Void> sendTo(
                Node destination, String message) {

            // The send event runs on this node's thread.
            CompletableFuture<Long> sent =
                CompletableFuture.supplyAsync(() -> {
                    long timestamp = clock.tick();

                    log(
                        timestamp,
                        "SEND to " + destination.name
                            + ": " + message
                    );

                    return timestamp;
                }, worker);

            // Queue reception on the destination's own thread.
            return sent.thenCompose(sentTime ->
                destination.receiveFrom(
                    name, message, sentTime
                ).thenAccept(receiveTime -> {
                    if (receiveTime <= sentTime) {
                        throw new AssertionError(
                            "Receive timestamp must exceed send timestamp."
                        );
                    }
                })
            );
        }

        private CompletableFuture<Long> receiveFrom(
                String sender,
                String message,
                long sentTime) {

            return CompletableFuture.supplyAsync(() -> {
                long timestamp = clock.receive(sentTime);

                log(
                    timestamp,
                    "RECEIVE from " + sender
                        + " [sent at " + sentTime + "]: "
                        + message
                );

                return timestamp;
            }, worker);
        }

        private void log(long timestamp, String event) {
            System.out.printf(
                "[%s] clock=%d | %s | thread=%s%n",
                name,
                timestamp,
                event,
                Thread.currentThread().getName()
            );
        }

        @Override
        public void close() {
            worker.shutdown();

            try {
                if (!worker.awaitTermination(5, TimeUnit.SECONDS)) {
                    worker.shutdownNow();
                }
            } catch (InterruptedException exception) {
                worker.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
    }

    public static void main(String[] args) {
        try (
            Node a = new Node("A");
            Node b = new Node("B");
            Node c = new Node("C")
        ) {
            System.out.println("=== Initial local events ===");

            CompletableFuture.allOf(
                a.localEvent("Prepare a move"),
                b.localEvent("Prepare a move"),
                c.localEvent("Prepare a move")
            ).join();

            System.out.println("\n=== Concurrent message exchanges ===");

            CompletableFuture<Void> first =
                a.sendTo(b, "Move request");

            CompletableFuture<Void> second =
                b.sendTo(c, "State update");

            CompletableFuture<Void> third =
                c.sendTo(a, "Acknowledgement");

            CompletableFuture.allOf(
                first, second, third
            ).join();

            System.out.println("\n=== Later local event ===");

            a.localEvent("Process the received information").join();

            System.out.println(
                "\nPASS: all three receive timestamps "
                    + "exceeded their send timestamps."
            );
        }
    }
}