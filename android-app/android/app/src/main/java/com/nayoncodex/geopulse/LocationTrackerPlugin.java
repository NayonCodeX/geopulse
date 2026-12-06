package com.nayoncodex.geopulse;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import androidx.core.content.ContextCompat;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

/**
 * GeoPulse — Capacitor bridge to the foreground LocationService.
 * JS usage: Capacitor.Plugins.LocationTracker.startTracking()
 */
@CapacitorPlugin(name = "LocationTracker")
public class LocationTrackerPlugin extends Plugin {

    public static final String PREFS = "geopulse";
    public static final String KEY_TRACKING = "tracking_enabled";

    @PluginMethod
    public void startTracking(PluginCall call) {
        Context ctx = getContext();
        SharedPreferences prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        prefs.edit().putBoolean(KEY_TRACKING, true).apply();
        Intent i = new Intent(ctx, LocationService.class);
        i.setAction(LocationService.ACTION_START);
        ContextCompat.startForegroundService(ctx, i);
        call.resolve();
    }

    @PluginMethod
    public void stopTracking(PluginCall call) {
        Context ctx = getContext();
        SharedPreferences prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        prefs.edit().putBoolean(KEY_TRACKING, false).apply();
        Intent i = new Intent(ctx, LocationService.class);
        i.setAction(LocationService.ACTION_STOP);
        ctx.startService(i);
        call.resolve();
    }

    @PluginMethod
    public void isTracking(PluginCall call) {
        JSObject ret = new JSObject();
        ret.put("tracking", LocationService.isRunning);
        call.resolve(ret);
    }

    /** Save the home zone (JSON: {"lat":..,"lng":..,"radiusM":..}) for local geofence checks. */
    @PluginMethod
    public void saveGeofence(PluginCall call) {
        String zone = call.getString("zone", "");
        Context ctx = getContext();
        SharedPreferences prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        if (zone == null || zone.isEmpty()) {
            prefs.edit().remove(LocationService.KEY_GEOFENCE).remove(LocationService.KEY_GEOFENCE_LAST).apply();
        } else {
            prefs.edit().putString(LocationService.KEY_GEOFENCE, zone).remove(LocationService.KEY_GEOFENCE_LAST).apply();
        }
        call.resolve();
    }

    /** Read the saved home zone ("" when none is set). */
    @PluginMethod
    public void getGeofence(PluginCall call) {
        Context ctx = getContext();
        SharedPreferences prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        JSObject ret = new JSObject();
        ret.put("zone", prefs.getString(LocationService.KEY_GEOFENCE, ""));
        call.resolve(ret);
    }

    /** How many GPS points are waiting in the offline queue right now. */
    @PluginMethod
    public void getQueueCount(PluginCall call) {
        Context ctx = getContext();
        java.io.File queueFile = new java.io.File(ctx.getFilesDir(), "location-queue.jsonl");
        JSObject ret = new JSObject();
        ret.put("queued", LocationQueue.count(queueFile));
        call.resolve(ret);
    }
}
