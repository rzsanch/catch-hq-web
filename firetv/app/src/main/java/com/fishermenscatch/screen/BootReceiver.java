package com.fishermenscatch.screen;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Opens Catch HQ Screen when the Fire Stick powers on (and right after the app is updated). */
public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent in) {
        KeepAlive.schedule(c);
        try {
            Intent i = new Intent(c, MainActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            c.startActivity(i);
        } catch (Exception ignored) { }
    }
}
