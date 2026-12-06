package com.nayoncodex.geopulse;

import com.sun.net.httpserver.HttpServer;
import java.io.File;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * QueueTest — standalone test for LocationQueue (offline GPS queue).
 * Runs with plain javac/java (Temurin JDK 17) against a local HTTP server —
 * no Android needed:
 *
 *   javac -d /tmp/queue-test-classes \
 *     android/app/src/main/java/com/nayoncodex/geopulse/LocationQueue.java \
 *     tests/QueueTest.java
 *   java -cp /tmp/queue-test-classes com.nayoncodex.geopulse.QueueTest
 *
 * Scenario: server down (HTTP 500) -> flush sends nothing, queue keeps all
 * 3 points. Server up (HTTP 200) -> flush sends all 3 in order, queue empties.
 */
public class QueueTest {

    static int checks = 0;

    static void check(String name, boolean cond) {
        checks++;
        if (!cond) throw new AssertionError("FAIL - " + name);
        System.out.println("  ok - " + name);
    }

    public static void main(String[] args) throws Exception {
        final List<String> received = new ArrayList<>();
        // AtomicBoolean: the flag is written on the main thread and read on
        // the server's handler thread — a plain boolean[] is NOT visible
        // across threads (that visibility bug made the first version fail
        // "flush with server up sends 3" and hang the JVM).
        final AtomicBoolean serverOk = new AtomicBoolean(false);

        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/post", ex -> {
            byte[] body = ex.getRequestBody().readAllBytes();
            int code;
            if (serverOk.get()) {
                received.add(new String(body, StandardCharsets.UTF_8));
                code = 200;
            } else {
                code = 500;
            }
            byte[] resp = "{\"ok\":true}".getBytes(StandardCharsets.UTF_8);
            ex.sendResponseHeaders(code, resp.length);
            try (OutputStream os = ex.getResponseBody()) { os.write(resp); }
        });
        server.start();
        String url = "http://127.0.0.1:" + server.getAddress().getPort() + "/post";

        File dir = Files.createTempDirectory("geopulse-queue-test").toFile();
        File queueFile = new File(dir, "location-queue.jsonl");

        try {
            runChecks(queueFile, url, received, serverOk);
            System.out.println("\n" + checks + "/" + checks + " queue tests passed.");
        } finally {
            // Always stop the server: its non-daemon threads would otherwise
            // keep the JVM alive forever if a check throws.
            server.stop(0);
        }
        System.exit(0);
    }

    static void runChecks(File queueFile, String url, List<String> received, AtomicBoolean serverOk) {
        System.out.println("GeoPulse offline queue tests:");
        check("empty queue counts 0", LocationQueue.count(queueFile) == 0);

        String p1 = "{\"lat\":23.75,\"lng\":90.375,\"accuracy\":10,\"battery\":80,\"timestamp\":1000}";
        String p2 = "{\"lat\":23.78,\"lng\":90.4145,\"accuracy\":12,\"battery\":79,\"timestamp\":2000}";
        String p3 = "{\"lat\":23.79,\"lng\":90.4043,\"accuracy\":11,\"battery\":78,\"timestamp\":3000}";

        LocationQueue.enqueue(queueFile, p1);
        LocationQueue.enqueue(queueFile, p2);
        LocationQueue.enqueue(queueFile, p3);
        check("3 points queued while offline", LocationQueue.count(queueFile) == 3);

        // Server is "down" (500): flush must send nothing and keep the queue.
        check("flush with server down sends 0", LocationQueue.flush(queueFile, url) == 0);
        check("queue still holds all 3 after failed flush", LocationQueue.count(queueFile) == 3);
        check("postJson to a failing server returns false", !LocationQueue.postJson(url, p1));

        // Server back up: flush sends all 3 in order and empties the queue.
        serverOk.set(true);
        check("flush with server up sends 3", LocationQueue.flush(queueFile, url) == 3);
        check("queue is empty after successful flush", LocationQueue.count(queueFile) == 0);
        check("server received all 3 in order",
                received.size() == 3 && received.get(0).equals(p1) && received.get(1).equals(p2) && received.get(2).equals(p3));
        check("flush on an empty queue sends 0", LocationQueue.flush(queueFile, url) == 0);
        check("postJson to a healthy server returns true", LocationQueue.postJson(url, p1));
    }
}
