package com.nayoncodex.geopulse;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import androidx.core.content.ContextCompat;

/**
 * GeoPulse — restarts tracking after a phone reboot, but ONLY if the user
 * had left tracking ON. Never starts tracking on its own otherwise.
 */
public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null || !Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) return;
        SharedPreferences prefs = context.getSharedPreferences(LocationTrackerPlugin.PREFS, Context.MODE_PRIVATE);
        if (prefs.getBoolean(LocationTrackerPlugin.KEY_TRACKING, false)) {
            Intent i = new Intent(context, LocationService.class);
            i.setAction(LocationService.ACTION_START);
            ContextCompat.startForegroundService(context, i);
        }
    }
}
