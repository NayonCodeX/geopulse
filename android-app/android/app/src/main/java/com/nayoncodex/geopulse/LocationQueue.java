package com.nayoncodex.geopulse;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * GeoPulse — offline queue for GPS points (pure Java, no Android APIs).
 *
 * When the phone has no internet, LocationService appends each GPS point
 * (one JSON object per line) to a local queue file instead of losing it.
 * As soon as the internet returns, flush() POSTs the queued points to
 * Firebase in order and deletes them from the file. Nothing is faked:
 * a point is only removed after Firebase accepts it (HTTP 2xx).
 *
 * Testable without Android: see tests/QueueTest.java — it runs this class
 * against a local HTTP server with plain javac/java.
 */
public class LocationQueue {

    /** Append one JSON point (single line) to the queue file. */
    public static synchronized void enqueue(File queueFile, String jsonLine) {
        try {
            File parent = queueFile.getParentFile();
            if (parent != null) parent.mkdirs();
            try (FileOutputStream os = new FileOutputStream(queueFile, true)) {
                os.write((jsonLine + "\n").getBytes(StandardCharsets.UTF_8));
            }
        } catch (Exception ignored) {
            // Queue write failed (disk full etc.) — the live POST already
            // failed too; the point is lost, but nothing is faked.
        }
    }

    /** Number of points currently waiting in the queue file. */
    public static synchronized int count(File queueFile) {
        if (queueFile == null || !queueFile.exists()) return 0;
        int n = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(queueFile, StandardCharsets.UTF_8))) {
            while (br.readLine() != null) n++;
        } catch (Exception ignored) {
            return 0;
        }
        return n;
    }

    /** Read all queued lines (oldest first). */
    public static synchronized List<String> readAll(File queueFile) {
        List<String> out = new ArrayList<>();
        if (queueFile == null || !queueFile.exists()) return out;
        try (BufferedReader br = new BufferedReader(new FileReader(queueFile, StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty()) out.add(line);
            }
        } catch (Exception ignored) {
            return out;
        }
        return out;
    }

    /**
     * POST every queued point to postUrl, in order. A point is removed
     * only after the server accepts it (HTTP 2xx). Stops at the first
     * failure and keeps the rest for the next flush attempt.
     * Returns the number of points successfully sent.
     */
    public static synchronized int flush(File queueFile, String postUrl) {
        List<String> lines = readAll(queueFile);
        if (lines.isEmpty()) return 0;
        int sent = 0;
        for (String line : lines) {
            if (!postJson(postUrl, line)) break;
            sent++;
        }
        if (sent > 0) {
            List<String> rest = lines.subList(sent, lines.size());
            try {
                if (rest.isEmpty()) {
                    queueFile.delete();
                } else {
                    try (FileOutputStream os = new FileOutputStream(queueFile, false)) {
                        for (String l : rest) os.write((l + "\n").getBytes(StandardCharsets.UTF_8));
                    }
                }
            } catch (Exception ignored) {
                // The points were already sent; a stale file just means the
                // next flush may retry them (duplicates are harmless —
                // Firebase push-ids make each POST a separate point).
            }
        }
        return sent;
    }

    /** POST one JSON body; true only on HTTP 2xx. */
    public static boolean postJson(String urlStr, String body) {
        HttpURLConnection c = null;
        try {
            c = (HttpURLConnection) new URL(urlStr).openConnection();
            c.setRequestMethod("POST");
            c.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            c.setConnectTimeout(10000);
            c.setReadTimeout(10000);
            c.setDoOutput(true);
            try (OutputStream os = c.getOutputStream()) {
                os.write(body.getBytes(StandardCharsets.UTF_8));
            }
            int code = c.getResponseCode();
            return code >= 200 && code < 300;
        } catch (Exception e) {
            return false;
        } finally {
            if (c != null) c.disconnect();
        }
    }
}
