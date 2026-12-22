package com.fishermenscatch.screen;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;

/**
 * Keep-alive (Rick, Dec 22 2026): like OptiSigns, check every few minutes that the player is on screen and reopen it if
 * Fire OS closed it (low memory), it crashed without restarting, or the stick dropped back to the home screen.
 * Pressing Back 5 times (to get into Fire TV settings) pauses this for 30 minutes.
 */
public class KeepAlive extends BroadcastReceiver {
    static final long EVERY_MS = 3 * 60_000L;
    static volatile long lastResumedAt = 0;   // set by MainActivity while it is on screen
    static volatile boolean onScreen = false;

    static void schedule(Context c) {
        try {
            AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
            Intent i = new Intent(c, KeepAlive.class);
            int fl = PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0);
            PendingIntent pi = PendingIntent.getBroadcast(c, 7, i, fl);
            am.set(AlarmManager.RTC, System.currentTimeMillis() + EVERY_MS, pi);
        } catch (Exception ignored) { }
    }

    static void pause(Context c, long ms) {
        c.getSharedPreferences("screen", Context.MODE_PRIVATE).edit().putLong("keepAlivePausedUntil", System.currentTimeMillis() + ms).apply();
    }

    @Override
    public void onReceive(Context c, Intent in) {
        schedule(c); // always re-arm first
        SharedPreferences p = c.getSharedPreferences("screen", Context.MODE_PRIVATE);
        if (System.currentTimeMillis() < p.getLong("keepAlivePausedUntil", 0)) return;
        if (onScreen) return;
        try {
            Intent i = new Intent(c, MainActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            c.startActivity(i);
        } catch (Exception ignored) { }
    }
}
