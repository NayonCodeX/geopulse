package com.nayoncodex.geopulse;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.AssetManager;
import android.location.Location;
import android.os.BatteryManager;
import android.os.Build;
import android.os.IBinder;
import android.os.Looper;
import androidx.core.app.NotificationCompat;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * GeoPulse — foreground service that reads GPS and posts it to Firebase
 * Realtime Database via REST.
 *
 * Visible by design: a persistent notification ("লোকেশন শেয়ার চালু আছে")
 * is shown while tracking — Android requires this for background location,
 * and this is NOT a hidden/spy tool. Location only: no SMS, calls, photos
 * or any other data is read or sent.
 *
 * Writes (exact paths the dashboard reads):
 *   POST {db}/devices/main/locations/{YYYY-MM-DD}.json
 *     {"lat":..,"lng":..,"accuracy":..,"battery":..,"timestamp":..,"speed":..}
 *   PUT  {db}/devices/main/status.json  (same payload)
 *   POST {db}/devices/main/geofence-events.json {"type":"in"|"out","timestamp":..,"lat":..,"lng":..}
 *
 * OFFLINE: GPS works without internet — when a POST fails, the point is
 * appended to a local queue file (LocationQueue) and auto-synced to
 * Firebase as soon as the internet returns. No point is ever lost to a
 * dead network, and nothing is ever faked.
 * GEOFENCE: the home zone (saved from the app UI) is checked locally on
 * every fix; on enter/leave an event is posted to Firebase.
 * SPEED: GPS speed (km/h) rides along in the payload when available.
 *
 * Config: www/firebase-config.json -> bundled at assets/public/firebase-config.json
 * (Capacitor copies www/ there on `npx cap sync android`).
 */
public class LocationService extends Service {

    public static final String ACTION_START = "com.nayoncodex.geopulse.START";
    public static final String ACTION_STOP = "com.nayoncodex.geopulse.STOP";
    public static final String KEY_GEOFENCE = "geofence_zone";        // JSON: {"lat":..,"lng":..,"radiusM":..}
    public static final String KEY_GEOFENCE_LAST = "geofence_last_inside";
    public static volatile boolean isRunning = false;

    private static final String CHANNEL_ID = "geopulse_tracking";
    private static final int NOTIF_ID = 1001;

    private FusedLocationProviderClient fusedClient;
    private LocationCallback locationCallback;
    private ExecutorService netPool;
    private String databaseUrl = "";

    @Override
    public void onCreate() {
        super.onCreate();
        netPool = Executors.newSingleThreadExecutor();
        fusedClient = LocationServices.getFusedLocationProviderClient(this);
        databaseUrl = readDatabaseUrl();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent == null) return START_STICKY;
        String action = intent.getAction();
        if (ACTION_STOP.equals(action)) {
            stopTracking();
            return START_NOT_STICKY;
        }
        if (ACTION_START.equals(action)) {
            startTracking();
        }
        return START_STICKY;
    }

    private void startTracking() {
        if (isRunning) return;
        createChannel();
        startForeground(NOTIF_ID, buildNotification("লোকেশন শেয়ার চালু আছে", "GeoPulse — নিজের ফোনের লোকেশন শেয়ার হচ্ছে"));
        isRunning = true;

        LocationRequest req = new LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 30_000)
                .setMinUpdateIntervalMillis(15_000)
                .setMinUpdateDistanceMeters(20f)
                .build();

        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(LocationResult result) {
                Location loc = result.getLastLocation();
                if (loc != null) onNewLocation(loc);
            }
        };
        try {
            fusedClient.requestLocationUpdates(req, locationCallback, Looper.getMainLooper());
        } catch (SecurityException e) {
            stopTracking();
        }
    }

    private void stopTracking() {
        if (locationCallback != null) {
            try { fusedClient.removeLocationUpdates(locationCallback); } catch (Exception ignored) {}
            locationCallback = null;
        }
        isRunning = false;
        stopForeground(true);
        stopSelf();
    }

    private void onNewLocation(Location loc) {
        final double lat = loc.getLatitude();
        final double lng = loc.getLongitude();
        final float accuracy = loc.hasAccuracy() ? loc.getAccuracy() : -1f;
        final int battery = readBatteryPct();
        final long ts = System.currentTimeMillis();
        final float speedKmh = loc.hasSpeed() ? loc.getSpeed() * 3.6f : -1f;
        netPool.execute(() -> postLocation(lat, lng, accuracy, battery, ts, speedKmh));
        updateNotification("লোকেশন শেয়ার চালু আছে",
                "শেষ আপডেট: " + new SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(new Date(ts)) + " · ব্যাটারি " + battery + "%");
    }

    /** Exact REST payload the dashboard expects (speed in km/h, when GPS has it). */
    private void postLocation(double lat, double lng, float accuracy, int battery, long ts, float speedKmh) {
        if (databaseUrl == null || databaseUrl.isEmpty()) return;
        try {
            JSONObject payload = new JSONObject();
            payload.put("lat", lat);
            payload.put("lng", lng);
            payload.put("accuracy", accuracy);
            payload.put("battery", battery);
            payload.put("timestamp", ts);
            if (speedKmh >= 0) payload.put("speed", Math.round(speedKmh * 10) / 10.0);
            String body = payload.toString();

            String day = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date(ts));
            String locUrl = databaseUrl + "/devices/main/locations/" + day + ".json";
            // Offline queue: first flush anything saved while offline, then
            // send this point; if it fails, save it locally instead of losing it.
            File queueFile = new File(getFilesDir(), "location-queue.jsonl");
            LocationQueue.flush(queueFile, locUrl);
            if (!LocationQueue.postJson(locUrl, body)) {
                LocationQueue.enqueue(queueFile, body);
            }
            try { httpPut(databaseUrl + "/devices/main/status.json", body); } catch (Exception ignored) {}
            checkGeofence(lat, lng, ts);
        } catch (Exception ignored) {
            // Nothing is faked: a failed point is queued above, never invented.
        }
    }

    /** Check the home zone locally; on enter/leave, record the event in Firebase. */
    private void checkGeofence(double lat, double lng, long ts) {
        if (databaseUrl == null || databaseUrl.isEmpty()) return;
        try {
            SharedPreferences prefs = getSharedPreferences(LocationTrackerPlugin.PREFS, Context.MODE_PRIVATE);
            String zoneJson = prefs.getString(KEY_GEOFENCE, null);
            if (zoneJson == null || zoneJson.isEmpty()) return;
            JSONObject zone = new JSONObject(zoneJson);
            double clat = zone.getDouble("lat"), clng = zone.getDouble("lng");
            double radiusM = zone.optDouble("radiusM", 200);
            boolean inside = haversineM(lat, lng, clat, clng) <= radiusM;
            boolean hadLast = prefs.contains(KEY_GEOFENCE_LAST);
            boolean lastInside = prefs.getBoolean(KEY_GEOFENCE_LAST, false);
            prefs.edit().putBoolean(KEY_GEOFENCE_LAST, inside).apply();
            if (!hadLast || lastInside == inside) return;   // no crossing yet
            JSONObject ev = new JSONObject();
            ev.put("type", inside ? "in" : "out");
            ev.put("timestamp", ts);
            ev.put("lat", lat);
            ev.put("lng", lng);
            LocationQueue.postJson(databaseUrl + "/devices/main/geofence-events.json", ev.toString());
        } catch (Exception ignored) {}
    }

    private static double haversineM(double lat1, double lng1, double lat2, double lng2) {
        double r = Math.PI / 180, dLat = (lat2 - lat1) * r, dLng = (lng2 - lng1) * r;
        double h = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(lat1 * r) * Math.cos(lat2 * r) * Math.sin(dLng / 2) * Math.sin(dLng / 2);
        return 2 * 6371000 * Math.asin(Math.sqrt(h));
    }

    private void httpPost(String urlStr, String body) throws Exception {
        httpWrite(urlStr, "POST", body);
    }

    private void httpPut(String urlStr, String body) throws Exception {
        httpWrite(urlStr, "PUT", body);
    }

    private void httpWrite(String urlStr, String method, String body) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(urlStr).openConnection();
        try {
            c.setRequestMethod(method);
            c.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            c.setConnectTimeout(10000);
            c.setReadTimeout(10000);
            c.setDoOutput(true);
            try (OutputStream os = c.getOutputStream()) {
                os.write(body.getBytes(StandardCharsets.UTF_8));
            }
            int code = c.getResponseCode();
            if (code < 200 || code >= 300) throw new RuntimeException("Firebase HTTP " + code);
        } finally {
            c.disconnect();
        }
    }

    private String readDatabaseUrl() {
        try {
            AssetManager am = getAssets();
            InputStream is = am.open("public/firebase-config.json");
            BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) sb.append(line);
            br.close();
            JSONObject cfg = new JSONObject(sb.toString());
            String url = cfg.optString("databaseURL", "");
            return url.replaceAll("/+$", "");
        } catch (Exception e) {
            return "";
        }
    }

    private int readBatteryPct() {
        try {
            BatteryManager bm = (BatteryManager) getSystemService(Context.BATTERY_SERVICE);
            int pct = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
            return pct >= 0 ? pct : -1;
        } catch (Exception e) {
            return -1;
        }
    }

    private void createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel ch = new NotificationChannel(CHANNEL_ID, "লোকেশন শেয়ার", NotificationManager.IMPORTANCE_LOW);
            ch.setDescription("GeoPulse চালু থাকলে এই নোটিফিকেশন দেখায়");
            NotificationManager nm = getSystemService(NotificationManager.class);
            if (nm != null) nm.createNotificationChannel(ch);
        }
    }

    private Notification buildNotification(String title, String text) {
        Intent open = new Intent(this, MainActivity.class);
        PendingIntent pi = PendingIntent.getActivity(this, 0, open,
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.M ? PendingIntent.FLAG_IMMUTABLE : 0);
        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle(title)
                .setContentText(text)
                .setSmallIcon(android.R.drawable.ic_menu_mylocation)
                .setContentIntent(pi)
                .setOngoing(true)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .build();
    }

    private void updateNotification(String title, String text) {
        NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm != null) nm.notify(NOTIF_ID, buildNotification(title, text));
    }

    @Override
    public void onDestroy() {
        if (locationCallback != null) {
            try { fusedClient.removeLocationUpdates(locationCallback); } catch (Exception ignored) {}
        }
        if (netPool != null) netPool.shutdownNow();
        isRunning = false;
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
