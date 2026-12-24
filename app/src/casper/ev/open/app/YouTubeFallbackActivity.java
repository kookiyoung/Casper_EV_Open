package casper.ev.open.app;

import android.app.Activity;
import android.os.Bundle;
import android.view.ViewGroup;
import android.webkit.CookieManager;
import android.webkit.CookieSyncManager;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.LinearLayout;

/**
 * Lightweight WebView fallback when SmartTube / YouTube APK is not installed.
 * Reserves left margin so the overlay dock never obscures controls.
 */
public class YouTubeFallbackActivity extends Activity {

    private WebView webView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        float d = getResources().getDisplayMetrics().density;

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFF0B111A);
        root.setPadding((int) ((OverlayDockService.DOCK_WIDTH_DP + 6) * d), 0, 0, 0);

        webView = new WebView(this);
        webView.setBackgroundColor(0xFF0F0F0F);
        WebSettings ws = webView.getSettings();
        ws.setJavaScriptEnabled(true);
        ws.setDomStorageEnabled(true);
        ws.setMediaPlaybackRequiresUserGesture(false);
        try {
            CookieSyncManager.createInstance(this);
            CookieManager cm = CookieManager.getInstance();
            cm.setAcceptCookie(true);
            cm.setCookie("https://m.youtube.com", "PREF=f6=400; path=/; domain=.youtube.com");
            CookieSyncManager.getInstance().sync();
        } catch (Throwable ignored) {
        }
        webView.setWebChromeClient(new WebChromeClient());
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onReceivedError(WebView view, int errorCode, String description, String failingUrl) {
                android.util.Log.e("YouTubeFallback", "onReceivedError code=" + errorCode + " desc=" + description + " url=" + failingUrl);
            }

            @Override
            public void onReceivedSslError(WebView view, android.webkit.SslErrorHandler handler, android.net.http.SslError error) {
                android.util.Log.e("YouTubeFallback", "onReceivedSslError: " + error);
                handler.cancel();
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                android.util.Log.i("YouTubeFallback", "onPageFinished: " + url);
                try {
                    view.loadUrl("javascript:(function(){try{document.documentElement.setAttribute('dark','');document.documentElement.style.backgroundColor='#0f0f0f';if(document.body){document.body.style.backgroundColor='#0f0f0f';document.body.style.color='#f1f1f1';}}catch(e){}})()");
                } catch (Throwable ignored) {
                }
            }
        });
        webView.loadUrl("https://m.youtube.com");
        root.addView(webView, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.0f));

        setContentView(root);
    }

    @Override
    protected void onPause() {
        if (webView != null) {
            try { webView.onPause(); } catch (Throwable ignored) {}
        }
        try { CookieSyncManager.getInstance().sync(); } catch (Throwable ignored) {}
        super.onPause();
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (!isFinishing()) {
            finish();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (webView != null) {
            try { webView.onResume(); } catch (Throwable ignored) {}
        }
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            try {
                if (webView.getParent() instanceof ViewGroup) {
                    ((ViewGroup) webView.getParent()).removeView(webView);
                }
                webView.stopLoading();
                webView.setWebChromeClient(null);
                webView.setWebViewClient(null);
                webView.loadUrl("about:blank");
                webView.removeAllViews();
                webView.destroy();
            } catch (Throwable ignored) {
            }
            webView = null;
        }
        super.onDestroy();
    }
}
