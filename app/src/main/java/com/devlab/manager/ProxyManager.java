package com.devlab.manager;

import android.annotation.SuppressLint;

import androidx.webkit.ProxyConfig;
import androidx.webkit.ProxyController;
import androidx.webkit.WebViewFeature;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class ProxyManager {

    // Send all WebView traffic through the proxy, then run onReady
    @SuppressLint("RequiresFeature")
    public void enable(String host, int port, Runnable onReady) {
        if (!WebViewFeature.isFeatureSupported(WebViewFeature.PROXY_OVERRIDE)) {
            onReady.run(); // proxy not supported, continue without it
            return;
        }
        // Else
        ProxyConfig config = new ProxyConfig.Builder().addProxyRule(host + ":" + port).build();
        ProxyController.getInstance().setProxyOverride(config, Runnable::run, onReady);
    }

    // Go back to normal (no proxy)
    public void disable(Runnable onDone) {
        if (!WebViewFeature.isFeatureSupported(WebViewFeature.PROXY_OVERRIDE)) {
            onDone.run();
            return;
        }
        ProxyController.getInstance().clearProxyOverride(Runnable::run, onDone);
    }
}
