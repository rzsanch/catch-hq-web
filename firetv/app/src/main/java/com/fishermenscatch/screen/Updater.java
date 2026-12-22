package com.fishermenscatch.screen;

import android.app.Activity;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInstaller;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.MessageDigest;

/**
 * "Update available" (Rick, Dec 22 2026): checks hq.fishermenscatch.com/tv/catch-screen.json every few hours. When a newer
 * signed build is out, a small banner shows in the corner; pressing OK on the remote downloads it, checks its fingerprint
 * (sha256 from the same file) and hands it to Fire OS, which asks once more ("Install"). Back hides the banner for 6 hours.
 */
class Updater {
    static final String META = "https://" + MainActivity.HOST + "/tv/catch-screen.json";
    static final String APK = "https://" + MainActivity.HOST + "/tv/catch-screen.apk";
    private final Activity a; private final FrameLayout root; private final Handler h = new Handler(Looper.getMainLooper());
    private TextView banner; private String newVer, newSha; private boolean busy; private long hiddenUntil = 0;

    Updater(Activity a, FrameLayout root) { this.a = a; this.root = root; }

    boolean showing() { return banner != null && banner.getParent() != null; }

    void startChecks() { h.postDelayed(check, 2 * 60_000L); }
    private final Runnable check = new Runnable() { @Override public void run() {
        new Thread(() -> {
            try {
                String j = new String(get(META), "UTF-8");
                String v = field(j, "version"), kind = field(j, "kind"), sha = field(j, "sha");
                if ("release".equals(kind) && v != null && build(v) > build(myVersion())) { newVer = v; newSha = sha; h.post(() -> showBanner()); }
            } catch (Exception ignored) { }
        }).start();
        h.postDelayed(this, 6 * 3600_000L);
    }};

    private void showBanner() {
        if (System.currentTimeMillis() < hiddenUntil || busy) return;
        if (banner == null) {
            banner = new TextView(a); banner.setTextColor(Color.WHITE); banner.setTextSize(15); banner.setPadding(28, 18, 28, 18);
            banner.setBackgroundColor(0xE60E2142);
        }
        banner.setText("Catch HQ Screen " + newVer + " is ready — press OK on the remote to update  (Back = later)");
        if (banner.getParent() == null) {
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM | Gravity.END);
            lp.setMargins(0, 0, 30, 30); root.addView(banner, lp);
        }
    }
    void later() { hiddenUntil = System.currentTimeMillis() + 6 * 3600_000L; hide(); }
    private void hide() { if (banner != null && banner.getParent() != null) root.removeView(banner); }
    private void say(String s) { h.post(() -> { if (banner != null) banner.setText(s); }); }

    void install() {
        if (busy || newVer == null) return;
        if (Build.VERSION.SDK_INT >= 26 && !a.getPackageManager().canRequestPackageInstalls()) {
            say("Allow \"Install unknown apps\" for Catch HQ Screen, then press Back and OK again");
            try { a.startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:" + a.getPackageName()))); } catch (Exception ignored) { }
            return;
        }
        busy = true; say("Downloading update…");
        new Thread(() -> {
            try {
                byte[] apk = get(APK);
                if (newSha != null && !newSha.equalsIgnoreCase(sha256(apk))) throw new Exception("download check failed");
                PackageInstaller pi = a.getPackageManager().getPackageInstaller();
                PackageInstaller.SessionParams sp = new PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL);
                int id = pi.createSession(sp);
                try (PackageInstaller.Session s = pi.openSession(id)) {
                    try (OutputStream o = s.openWrite("catch-screen", 0, apk.length)) { o.write(apk); s.fsync(o); }
                    Intent cb = new Intent(a, Result.class);
                    int fl = PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 31 ? PendingIntent.FLAG_MUTABLE : 0);
                    s.commit(PendingIntent.getBroadcast(a, 9, cb, fl).getIntentSender());
                }
                say("Installing… press Install if Fire TV asks");
            } catch (Exception e) { busy = false; say("Update didn't download (" + e.getMessage() + "). Press OK to try again"); }
        }).start();
    }

    /** Fire OS reports back here; if it needs the person to confirm, show its Install screen. */
    public static class Result extends BroadcastReceiver {
        @Override public void onReceive(Context c, Intent in) {
            int st = in.getIntExtra(PackageInstaller.EXTRA_STATUS, -999);
            if (st == PackageInstaller.STATUS_PENDING_USER_ACTION) {
                Intent confirm = in.getParcelableExtra(Intent.EXTRA_INTENT);
                if (confirm != null) { confirm.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); c.startActivity(confirm); }
            }
        }
    }

    private String myVersion() { try { return a.getPackageManager().getPackageInfo(a.getPackageName(), 0).versionName; } catch (Exception e) { return "0"; } }
    private static int build(String v) { try { String[] p = v.split("\\."); return Integer.parseInt(p[p.length - 1].trim()); } catch (Exception e) { return 0; } }
    private static String field(String j, String k) {
        int i = j.indexOf("\"" + k + "\""); if (i < 0) return null; i = j.indexOf(':', i); int q1 = j.indexOf('"', i + 1), q2 = j.indexOf('"', q1 + 1);
        return (q1 < 0 || q2 < 0) ? null : j.substring(q1 + 1, q2);
    }
    private static byte[] get(String u) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(u + (u.contains("?") ? "&" : "?") + "t=" + System.currentTimeMillis()).openConnection();
        c.setConnectTimeout(20000); c.setReadTimeout(60000); c.setUseCaches(false);
        try (InputStream in = c.getInputStream(); ByteArrayOutputStream b = new ByteArrayOutputStream()) {
            byte[] buf = new byte[65536]; int n; while ((n = in.read(buf)) > 0) b.write(buf, 0, n); return b.toByteArray();
        } finally { c.disconnect(); }
    }
    private static String sha256(byte[] d) throws Exception {
        byte[] x = MessageDigest.getInstance("SHA-256").digest(d); StringBuilder s = new StringBuilder();
        for (byte b : x) s.append(String.format("%02x", b)); return s.toString();
    }
}
