package com.devlab.utils.browser;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Bitmap;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import com.devlab.preference.SettingsPreference;

public class Browser {
    private final WebView webView;
    private final SearchEngine searchEngine;
//    private String currentSearchEngine = "Bing";
    private final SettingsPreference settingsPreference;
    public Browser(WebView webView, Context context) {
        this.webView = webView;
        this.searchEngine = new SearchEngine();
        this.settingsPreference = new SettingsPreference(context);

        initialize();
    }
    // Initialize browser settings
    @SuppressLint("SetJavaScriptEnabled")
    private void initialize() {
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        // Browser clients
//        webView.setWebViewClient(new BrowserClient());
        webView.setWebChromeClient(new WebChromeClient());
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                if (listener != null) listener.onPageStarted(url);
            }
            @Override
            public void onPageFinished(WebView view, String url) {
                if (listener != null) listener.onPageFinished(url);
            }
            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                if (request.isForMainFrame() && listener != null) listener.onError(error.getDescription().toString());
            }
        });
        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int progress) {if (listener != null) listener.onProgressChanged(progress);}
        });
    }


    // Set preferred search engine
//    public void setSearchEngine(String engine) {
//        if (engine != null && !engine.trim().isEmpty()) currentSearchEngine = engine;
//    }

    public interface BrowserListener {
        void onPageStarted(String url);
        void onPageFinished(String url);
        void onProgressChanged(int progress);
        void onError(String message);
    }
    private BrowserListener listener;
    public void setListener(BrowserListener listener) {
        this.listener = listener;
    }


    // Load a URL or search query
    public void load(String input) {
        if (input == null || input.trim().isEmpty()) return;
        String selectedEngine = settingsPreference.getSearchType();
        String url = searchEngine.getSearchUrl(input, selectedEngine);
        webView.loadUrl(url);
    }
    // Load an already resolved URL
    public void loadUrl(String url) {
        if (url == null || url.trim().isEmpty()) return;
        webView.loadUrl(url);
    }

    // Device back button navigation
    public boolean goBack() {
        if (webView.canGoBack()) {
            webView.goBack();
            return true;
        }
        return false;
    }

    // Get current URL
    public String getCurrentUrl() {
        return webView.getUrl();
    }

    // Get current page title
    public String getTitle() {
        return webView.getTitle();
    }

    // Check whether page is loading
    public boolean isLoading() {
        return webView.getProgress() < 100;
    }

    // Get loading progress
    public int getProgress() {
        return webView.getProgress();
    }

    // Reload current page
    public void reload() {
        webView.reload();
    }

    // Stop current page loading
    public void stopLoading() {
        webView.stopLoading();
    }

    // Get WebView instance if needed
    public WebView getWebView() {
        return webView;
    }

    // Handle browser navigation and page events
//    private class BrowserClient extends WebViewClient {
//        @Override
//        public void onPageStarted(WebView view, String url, Bitmap favicon) {
//            super.onPageStarted(view, url, favicon);
//        }
//
//        @Override
//        public void onPageFinished(WebView view, String url) {
//            super.onPageFinished(view, url);
//        }
//
//        @Override
//        public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
//            super.onReceivedError(view, request, error);
//            if (request.isForMainFrame()) {
//                // Main page loading error
//            }
//        }
//    }

    // Destroy browser resources
    public void destroy() {

        webView.stopLoading();
        webView.setWebViewClient(null);
        webView.setWebChromeClient(null);
        webView.destroy();
    }
}
