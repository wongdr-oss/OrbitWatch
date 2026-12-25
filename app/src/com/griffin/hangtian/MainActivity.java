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

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashSet;
import java.util.Set;

public class MainActivity extends Activity {

    private WebView webView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Window window = getWindow();
        if (window != null) {
            window.setStatusBarColor(Color.parseColor("#131314"));
            window.setNavigationBarColor(Color.parseColor("#131314"));
        }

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
        public void setBarTheme(final boolean dark) {
            runOnUiThread(() -> {
                try {
                    Window window = getWindow();
                    if (window == null) return;
                    int color = Color.parseColor(dark ? "#101114" : "#F3F4F6");
                    window.setStatusBarColor(color);
                    window.setNavigationBarColor(color);
                    View decor = window.getDecorView();
                    int flags = decor.getSystemUiVisibility();
                    if (dark) flags &= ~(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
                            | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
                    else flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
                            | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                    decor.setSystemUiVisibility(flags);
                    if (webView != null) webView.setBackgroundColor(color);
                } catch (Exception ignored) { }
            });
        }

        /** Bridge: fetch article HTML natively (no CORS) for the in-app reader.
            Result returns via window.__owArticle(id, ok, base64Utf8). */
        @JavascriptInterface
        public void fetchArticle(final String url, final String id) {
            new Thread(() -> {
                String b64 = "";
                boolean ok = false;
                try {
                    String html = httpGet(url);
                    if (html != null && html.length() > 200) {
                        b64 = Base64.getEncoder().encodeToString(
                                html.getBytes(StandardCharsets.UTF_8));
                        ok = true;
                    }
                } catch (Exception ignored) { }
                final String js = "window.__owArticle&&window.__owArticle("
                        + JSONObject.quote(id == null ? "" : id) + "," + ok + ","
                        + JSONObject.quote(b64) + ")";
                runOnUiThread(() -> {
                    try { if (webView != null) webView.evaluateJavascript(js, null); }
                    catch (Exception ignored) { }
                });
            }).start();
        }

        private String httpGet(String url) throws Exception {
            String current = url;
            for (int hop = 0; hop < 5; hop++) {
                HttpURLConnection conn = (HttpURLConnection) new URL(current).openConnection();
                conn.setInstanceFollowRedirects(false);
                conn.setConnectTimeout(12000);
                conn.setReadTimeout(20000);
                conn.setRequestProperty("User-Agent",
                        "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36 "
                        + "(KHTML, like Gecko) Chrome/126.0 Mobile Safari/537.36");
                conn.setRequestProperty("Accept", "text/html,application/xhtml+xml,application/json;q=0.9,*/*;q=0.8");
                conn.setRequestProperty("Accept-Language", "en-US,en;q=0.9,zh-CN;q=0.8");
                int code = conn.getResponseCode();
                if (code >= 300 && code < 400) {
                    String loc = conn.getHeaderField("Location");
                    conn.disconnect();
                    if (loc == null) return null;
                    current = new URL(new URL(current), loc).toString();
                    continue;
                }
                if (code < 200 || code >= 300) { conn.disconnect(); return null; }
                String type = conn.getContentType();
                String charset = "UTF-8";
                if (type != null) {
                    for (String part : type.split(";")) {
                        part = part.trim();
                        if (part.toLowerCase().startsWith("charset=")) {
                            charset = part.substring(8).replace("\"", "");
                        }
                    }
                }
                try (InputStream in = conn.getInputStream()) {
                    ByteArrayOutputStream out = new ByteArrayOutputStream();
                    byte[] buf = new byte[16384];
                    int n;
                    while ((n = in.read(buf)) > 0) {
                        out.write(buf, 0, n);
                        if (out.size() > 3000000) break;
                    }
                    return new String(out.toByteArray(), charset);
                } finally {
                    conn.disconnect();
                }
            }
            return null;
        }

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
