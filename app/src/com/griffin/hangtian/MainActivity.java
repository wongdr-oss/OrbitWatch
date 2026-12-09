package com.griffin.hangtian;

import android.Manifest;
import android.app.Activity;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.JavascriptInterface;
import android.webkit.WebViewClient;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.HashSet;
import java.util.Set;

public class MainActivity extends Activity {

    private WebView webView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Window window = getWindow();
        window.setStatusBarColor(Color.parseColor("#131314"));
        window.setNavigationBarColor(Color.parseColor("#131314"));

        webView = new WebView(this);
        webView.setBackgroundColor(Color.parseColor("#131314"));

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        settings.setSupportZoom(false);
        settings.setBuiltInZoomControls(false);
        settings.setMediaPlaybackRequiresUserGesture(true);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                String url = request.getUrl().toString();
                if (url.startsWith("file:///android_asset/")) {
                    return false;
                }
                // External links (e.g. news articles) open in the system browser.
                try {
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                    startActivity(intent);
                } catch (Exception ignored) {
                }
                return true;
            }
        });

        webView.addJavascriptInterface(new ReminderBridge(), "OrbitWatchNative");
        ReminderReceiver.ensureChannel(this);
        webView.setOverScrollMode(View.OVER_SCROLL_NEVER);
        setContentView(webView);

        if (savedInstanceState != null) {
            webView.restoreState(savedInstanceState);
        } else {
            webView.loadUrl("file:///android_asset/index.html");
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (webView != null) {
            webView.saveState(outState);
        }
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }


    /** Bridge: JS sends [{id, at(epoch ms), title, body}] for followed launches. */
    public class ReminderBridge {
        @JavascriptInterface
        public void syncReminders(final String json) {
            runOnUiThread(() -> {
                try { doSync(json); } catch (Exception ignored) { }
            });
        }
    }

    private PendingIntent reminderIntent(String id, String title, String body) {
        Intent intent = new Intent(this, ReminderReceiver.class);
        intent.setAction("com.griffin.hangtian.REMINDER." + id);
        intent.putExtra("title", title);
        intent.putExtra("body", body);
        intent.putExtra("nid", id.hashCode());
        return PendingIntent.getBroadcast(this, id.hashCode(), intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private void doSync(String json) throws Exception {
        AlarmManager am = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        SharedPreferences prefs = getSharedPreferences("reminders", MODE_PRIVATE);
        Set<String> old = prefs.getStringSet("ids", new HashSet<>());
        for (String id : old) {
            try { am.cancel(reminderIntent(id, "", "")); } catch (Exception ignored) { }
        }
        JSONArray arr = new JSONArray(json == null ? "[]" : json);
        Set<String> ids = new HashSet<>();
        long now = System.currentTimeMillis();
        boolean anyFuture = false;
        for (int i = 0; i < arr.length(); i++) {
            JSONObject o = arr.getJSONObject(i);
            String id = o.optString("id");
            long at = o.optLong("at", 0);
            if (id.isEmpty() || at <= now) continue;
            anyFuture = true;
            PendingIntent pi = reminderIntent(id, o.optString("title"), o.optString("body"));
            boolean exact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S
                    || am.canScheduleExactAlarms();
            try {
                if (exact) {
                    am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi);
                } else {
                    // No exact-alarm permission: fall back to inexact.
                    am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi);
                }
                ids.add(id);
            } catch (SecurityException e) {
                try {
                    am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi);
                    ids.add(id);
                } catch (Exception ignored) { }
            }
        }
        prefs.edit().putStringSet("ids", ids).apply();
        if (anyFuture && Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                        != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1001);
        }
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }
}
