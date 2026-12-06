package com.rudii.app;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.*;
import android.widget.*;

public class BrowserActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);

        EditText urlBar = new EditText(this);
        urlBar.setHint("Ketik URL...");
        urlBar.setText("https://google.com");
        layout.addView(urlBar);

        WebView wv = new WebView(this);
        wv.getSettings().setJavaScriptEnabled(true);
        wv.getSettings().setDomStorageEnabled(true);
        wv.setWebViewClient(new WebViewClient());
        wv.loadUrl("https://google.com");
        layout.addView(wv);

        urlBar.setOnEditorActionListener((v, action, event) -> {
            String url = urlBar.getText().toString();
            if (!url.startsWith("http")) url = "https://" + url;
            wv.loadUrl(url);
            return true;
        });

        setContentView(layout);
    }
}
