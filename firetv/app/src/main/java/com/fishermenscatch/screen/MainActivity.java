package com.fishermenscatch.screen;

import android.app.Activity;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.webkit.RenderProcessGoneDetail;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;

/**
 * Catch HQ Screen for Fire TV (The Fishermen's Catch, Dec 2026).
 * A full-screen shell around hq.fishermenscatch.com/tv: the player, playlists and schedules all live on the website,
 * so this app rarely needs updating. It keeps the screen awake, reloads if the page stops answering or the
 * internet drops, restarts itself after a crash, and opens when the Fire Stick powers on (BootReceiver).
 */
public class MainActivity extends Activity {
    static final String HOST = "hq.fishermenscatch.com";
    static final String URL = "https://" + HOST + "/tv/";

    private FrameLayout root;
    private WebView web;
    private final Handler h = new Handler(Looper.getMainLooper());
    private int misses = 0;
    private Updater updater;
    private long[] backTimes = new long[5];
    private int backIdx = 0;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        installCrashRestart();
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
                | WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
                | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON);
        root = new FrameLayout(this);
        root.setBackgroundColor(Color.BLACK);
        setContentView(root);
        makeWeb();
        askOverlayOnce();
        h.postDelayed(watchdog, 90_000);
        KeepAlive.schedule(this);
        updater = new Updater(this, root); updater.startChecks();
        // Fresh start (Rick, Dec 22 2026): the old Fire Sticks ran out of memory after a few hours. Reloading the page wasn't
        // enough, so the whole app restarts itself on a timer (every 2 h on old Fire OS, every 4 h on newer) and comes back in ~3 s.
        h.postDelayed(freshStart, Build.VERSION.SDK_INT < 26 ? 2 * 3600_000L : 4 * 3600_000L);
    }

    private final Runnable freshStart = () -> restartApp(3000);

    /** Called from the player page (only our own site is ever loaded in this web view). */
    class Bridge {
        @android.webkit.JavascriptInterface public void restart() { h.post(() -> restartApp(1500)); }
        @android.webkit.JavascriptInterface public String version() { return BuildConfigVersion(); }
    }

    private void restartApp(long inMs) {
        try {
            Intent i = new Intent(getApplicationContext(), MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            PendingIntent pi = PendingIntent.getActivity(getApplicationContext(), 2, i, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_CANCEL_CURRENT);
            AlarmManager am = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            am.set(AlarmManager.RTC, System.currentTimeMillis() + inMs, pi);
        } catch (Exception ignored) {}
        finishAndRemoveTask();
        h.postDelayed(() -> { android.os.Process.killProcess(android.os.Process.myPid()); System.exit(0); }, 500);
    }

    // Fire OS warns before it kills an app for memory: start fresh ourselves first.
    @Override public void onTrimMemory(int level) {
        super.onTrimMemory(level);
        if (level == TRIM_MEMORY_RUNNING_CRITICAL || level == TRIM_MEMORY_COMPLETE) restartApp(2000);
        else if (level == TRIM_MEMORY_RUNNING_LOW && web != null) web.clearCache(false);
    }

    private void makeWeb() {
        if (web != null) { root.removeView(web); web.destroy(); }
        web = new WebView(this);
        web.setBackgroundColor(Color.BLACK);
        web.setFocusable(false);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        s.setCacheMode(WebSettings.LOAD_DEFAULT);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        s.setUserAgentString(s.getUserAgentString() + " CatchHQScreen/" + BuildConfigVersion());
        web.setWebChromeClient(new WebChromeClient());
        web.addJavascriptInterface(new Bridge(), "CatchApp"); // page can ask for a full restart (Catch HQ Restart button)
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                Uri u = r.getUrl();
                return !(u != null && HOST.equals(u.getHost())); // stay on our site only
            }
            @Override public void onReceivedError(WebView v, WebResourceRequest r, WebResourceError e) {
                if (r.isForMainFrame()) retrySoon(20_000); // no internet at power-on: keep trying
            }
            @Override public boolean onRenderProcessGone(WebView v, RenderProcessGoneDetail d) {
                h.post(() -> { makeWeb(); }); // page crashed: build a fresh one
                return true;
            }
        });
        root.addView(web, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        web.loadUrl(URL + "?app=" + BuildConfigVersion());
        immersive();
    }

    private String BuildConfigVersion() {
        try { return getPackageManager().getPackageInfo(getPackageName(), 0).versionName; } catch (Exception e) { return "1"; }
    }

    private void retrySoon(long ms) {
        h.removeCallbacks(reload);
        h.postDelayed(reload, ms);
    }
    private final Runnable reload = () -> { if (web != null) web.loadUrl(URL + "?app=" + BuildConfigVersion()); };

    // Every minute, ask the player if it's alive. Three missed answers in a row: reload; six: rebuild the page.
    private final Runnable watchdog = new Runnable() {
        @Override public void run() {
            final boolean[] answered = {false};
            try {
                web.evaluateJavascript("(window.__sig?'ok':'no')", v -> {
                    answered[0] = true;
                    if (v != null && v.contains("ok")) misses = 0; else misses++;
                });
            } catch (Exception e) { misses++; }
            h.postDelayed(() -> {
                if (!answered[0]) misses++;
                if (misses >= 6) { misses = 0; makeWeb(); }
                else if (misses >= 3) { reload.run(); }
            }, 10_000);
            h.postDelayed(this, 60_000);
        }
    };

    private void immersive() {
        View d = getWindow().getDecorView();
        d.setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
    }

    @Override public void onWindowFocusChanged(boolean f) { super.onWindowFocusChanged(f); if (f) immersive(); }
    @Override protected void onResume() { super.onResume(); KeepAlive.onScreen = true; KeepAlive.lastResumedAt = System.currentTimeMillis(); immersive(); if (web != null) web.onResume(); }
    @Override protected void onPause() { KeepAlive.onScreen = false; super.onPause(); }

    // Remote: Back is ignored so a stray press doesn't close the screen. Press Back 5 times within 3 seconds to exit.
    @Override public boolean onKeyDown(int code, KeyEvent e) {
        if (updater != null && updater.showing()) {
            if (code == KeyEvent.KEYCODE_DPAD_CENTER || code == KeyEvent.KEYCODE_ENTER || code == KeyEvent.KEYCODE_BUTTON_A) { updater.install(); return true; }
            if (code == KeyEvent.KEYCODE_BACK) { updater.later(); return true; }
        }
        if (code == KeyEvent.KEYCODE_BACK) {
            long now = System.currentTimeMillis();
            backTimes[backIdx % 5] = now; backIdx++;
            long oldest = Long.MAX_VALUE; for (long t : backTimes) oldest = Math.min(oldest, t);
            if (backIdx >= 5 && now - oldest < 3000) { KeepAlive.pause(this, 30 * 60_000L); finish(); } // 30 min to use Fire TV settings
            return true;
        }
        if (code == KeyEvent.KEYCODE_MENU) { reload.run(); return true; } // Menu button = refresh
        return super.onKeyDown(code, e);
    }

    // Newer Fire OS only lets an app open itself at power-on with "Display over other apps". Ask once per install.
    private void askOverlayOnce() {
        if (Build.VERSION.SDK_INT < 23 || Settings.canDrawOverlays(this)) return;
        SharedPreferences p = getSharedPreferences("screen", MODE_PRIVATE);
        if (p.getBoolean("askedOverlay", false)) return;
        p.edit().putBoolean("askedOverlay", true).apply();
        try {
            startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName())));
        } catch (Exception ignored) { /* some Fire OS builds hide this screen */ }
    }

    // If the app ever crashes, bring it back in 3 seconds.
    private void installCrashRestart() {
        final Thread.UncaughtExceptionHandler prev = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((t, ex) -> {
            try {
                Intent i = new Intent(getApplicationContext(), MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                PendingIntent pi = PendingIntent.getActivity(getApplicationContext(), 1, i, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_CANCEL_CURRENT);
                AlarmManager am = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
                am.set(AlarmManager.RTC, System.currentTimeMillis() + 3000, pi);
            } catch (Exception ignored) {}
            if (prev != null) prev.uncaughtException(t, ex); else System.exit(2);
        });
    }

    @Override protected void onDestroy() { KeepAlive.onScreen = false; h.removeCallbacksAndMessages(null); if (web != null) web.destroy(); super.onDestroy(); }
}
