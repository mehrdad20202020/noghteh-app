package ir.noghteh.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Button;
import android.widget.Toast;

public class MainActivity extends Activity {
    private WebView webView;
    private String serverUrl;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        Button settings = new Button(this);
        settings.setText("تنظیم آدرس سرور");
        settings.setOnClickListener(view -> askServer());
        layout.addView(settings);
        webView = new WebView(this);
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);
        webView.setWebChromeClient(new WebChromeClient());
        webView.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                Uri base = Uri.parse(serverUrl);
                if (uri.getHost() != null && uri.getHost().equalsIgnoreCase(base.getHost()) && uri.getPort() == base.getPort() && uri.getScheme().equalsIgnoreCase(base.getScheme())) return false;
                if ("http".equalsIgnoreCase(uri.getScheme()) || "https".equalsIgnoreCase(uri.getScheme())) {
                    startActivity(new Intent(Intent.ACTION_VIEW, uri));
                }
                return true;
            }
        });
        layout.addView(webView, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(layout);
        serverUrl = getPreferences(MODE_PRIVATE).getString("server", "");
        if (serverUrl.isEmpty()) askServer(); else webView.loadUrl(serverUrl);
    }

    private void askServer() {
        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setText(serverUrl.isEmpty() ? "http://192.168.1.101/app/" : serverUrl);
        new AlertDialog.Builder(this).setTitle("آدرس برنامه روی سرور")
            .setMessage("آدرس کامل وب‌سایت را وارد کنید. برای محافظت از رمز عبور از HTTPS استفاده کنید.")
            .setView(input).setPositiveButton("اتصال", (dialog, which) -> {
                String value = input.getText().toString().trim();
                Uri uri = Uri.parse(value);
                if (uri.getHost() == null || !("https".equalsIgnoreCase(uri.getScheme()) || "http".equalsIgnoreCase(uri.getScheme()))) {
                    Toast.makeText(this, "آدرس معتبر با http یا https وارد کنید", Toast.LENGTH_LONG).show();
                    askServer();
                    return;
                }
                serverUrl = value;
                getPreferences(MODE_PRIVATE).edit().putString("server", value).apply();
                webView.loadUrl(value);
            }).setNegativeButton("انصراف", null).show();
    }

    @Override public void onBackPressed() {
        if (webView.canGoBack()) webView.goBack(); else super.onBackPressed();
    }
}
