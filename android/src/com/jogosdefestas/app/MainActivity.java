package com.jogosdefestas.app;

import android.app.Activity;
import android.graphics.Color;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Collections;
import java.util.Locale;

/** Mostra o jogo, que vai inteiro dentro do APK, numa WebView. */
public class MainActivity extends Activity implements SensorEventListener {
    // Domínio reservado pelo Android para arquivos do próprio app. Com https, o sensor de movimento funciona.
    private static final String HOST = "appassets.androidplatform.net";
    private static final int LIGHT_BARS = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | 0x10; // 0x10: barra de navegação clara
    private static final int FULLSCREEN = View.SYSTEM_UI_FLAG_FULLSCREEN
            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
            | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;

    private WebView web;
    private SensorManager sensors;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        FrameLayout root = new FrameLayout(this);
        // No Android 15+, o app ocupa a tela toda: afasta o jogo das barras e do teclado.
        root.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override
            public WindowInsets onApplyWindowInsets(View v, WindowInsets in) {
                v.setPadding(in.getSystemWindowInsetLeft(), in.getSystemWindowInsetTop(),
                        in.getSystemWindowInsetRight(), in.getSystemWindowInsetBottom());
                return in.consumeSystemWindowInsets();
            }
        });
        web = new WebView(this);
        web.setBackgroundColor(Color.parseColor("#ffd02e"));
        web.setOverScrollMode(View.OVER_SCROLL_NEVER);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true); // nomes e placar
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        web.setWebViewClient(new Client());
        web.addJavascriptInterface(new Bridge(), "App");
        root.addView(web, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        setContentView(root);
        root.setSystemUiVisibility(LIGHT_BARS);
        sensors = (SensorManager) getSystemService(SENSOR_SERVICE);
        web.loadUrl("https://" + HOST + "/index.html");
    }

    @Override
    public void onBackPressed() {
        web.evaluateJavascript("!!(window.appBack&&appBack())", new ValueCallback<String>() {
            @Override
            public void onReceiveValue(String handled) {
                if (!"true".equals(handled)) moveTaskToBack(true);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        Sensor sensor = sensors.getDefaultSensor(Sensor.TYPE_GRAVITY);
        if (sensor == null) sensor = sensors.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        if (sensor != null) sensors.registerListener(this, sensor, SensorManager.SENSOR_DELAY_UI);
    }

    @Override
    protected void onPause() {
        sensors.unregisterListener(this);
        super.onPause();
    }

    @Override
    public void onSensorChanged(SensorEvent e) {
        float x = e.values[0], y = e.values[1], z = e.values[2];
        double m = Math.sqrt(x * x + y * y + z * z);
        if (m < 6 || m > 14) return; // tranco forte: a direção não é confiável
        web.evaluateJavascript(String.format(Locale.US, "window.appTilt&&appTilt(%.3f,%.3f,%.3f)", x / m, y / m, z / m), null);
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}

    @Override
    protected void onDestroy() {
        web.destroy();
        super.onDestroy();
    }

    private class Bridge {
        @JavascriptInterface
        public void playing(final boolean on) {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    int keep = WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON;
                    if (on) getWindow().addFlags(keep); else getWindow().clearFlags(keep);
                    ((View) web.getParent()).setSystemUiVisibility(on ? FULLSCREEN : LIGHT_BARS);
                }
            });
        }
    }

    private class Client extends WebViewClient {
        @Override
        public boolean shouldOverrideUrlLoading(WebView view, String url) {
            return !HOST.equals(Uri.parse(url).getHost());
        }

        @Override
        public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
            Uri url = request.getUrl();
            if (!HOST.equals(url.getHost())) return null;
            String path = url.getPath().substring(1);
            try {
                return new WebResourceResponse(mime(path), "utf-8", getAssets().open(path));
            } catch (IOException e) {
                return new WebResourceResponse("text/plain", "utf-8", 404, "Not Found",
                        Collections.<String, String>emptyMap(), new ByteArrayInputStream(new byte[0]));
            }
        }

        private String mime(String path) {
            if (path.endsWith(".html")) return "text/html";
            if (path.endsWith(".css")) return "text/css";
            if (path.endsWith(".js")) return "text/javascript";
            if (path.endsWith(".svg")) return "image/svg+xml";
            if (path.endsWith(".woff2")) return "font/woff2";
            return "application/octet-stream";
        }
    }
}
