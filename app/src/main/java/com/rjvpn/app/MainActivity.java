package com.rjvpn.app;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.VpnService;
import android.os.Bundle;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.JavascriptInterface;
import android.os.Build;
import android.Manifest;
import android.content.pm.PackageManager;

public class MainActivity extends Activity {
    private static final int VPN_REQUEST = 7001;
    private WebView web;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        web = new WebView(this);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.setWebViewClient(new WebViewClient());
        web.setWebChromeClient(new WebChromeClient());
        web.addJavascriptInterface(new Bridge(), "Android");
        setContentView(web);
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 7002);
        }
        web.loadUrl("file:///android_asset/index.html");
    }

    private void jsStatus(String status, String message) {
        String safe = message.replace("\\", "\\\\").replace("'", "\\'");
        runOnUiThread(() -> {
            if (web != null) web.evaluateJavascript("onVpnStatus('" + status + "','" + safe + "')", null);
        });
    }

    private class Bridge {
        @JavascriptInterface public void saveLimits(String down, String downUnit, String up, String upUnit) {
            try {
                double d = Double.parseDouble(down);
                double u = Double.parseDouble(up);
                if (d <= 0 || u <= 0 || !Double.isFinite(d) || !Double.isFinite(u)) return;
                SharedPreferences p = getSharedPreferences("speed_limiter", MODE_PRIVATE);
                p.edit().putFloat("download_value", (float)d).putString("download_unit", downUnit)
                    .putFloat("upload_value", (float)u).putString("upload_unit", upUnit).apply();
            } catch (Exception ignored) { }
        }

        @JavascriptInterface public void startVpn() {
            runOnUiThread(() -> {
                Intent prepare = VpnService.prepare(MainActivity.this);
                if (prepare != null) startActivityForResult(prepare, VPN_REQUEST);
                else reportEngineUnavailable();
            });
        }
    }

    private void reportEngineUnavailable() {
        jsStatus("permission", "Android VPN permission is available, but the packet-forwarding and traffic-shaping engine is not implemented yet. No VPN tunnel was started and no speed limit is being applied.");
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request == VPN_REQUEST) {
            if (result == RESULT_OK) jsStatus("permission", "VPN permission granted. The packet-forwarding engine is not installed yet, so no VPN tunnel or system-wide speed limit is active.");
            else jsStatus("denied", "VPN permission was not granted. The limiter is not running.");
        }
    }

    @Override public void onBackPressed() {
        if (web != null && web.canGoBack()) web.goBack(); else super.onBackPressed();
    }
}