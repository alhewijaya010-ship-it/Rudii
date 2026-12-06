package com.rudii.app;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.*;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(32, 64, 32, 32);
        root.setBackgroundColor(0xFF0D1B2A);

        TextView title = new TextView(this);
        title.setText("RUDII.");
        title.setTextSize(32);
        title.setTextColor(0xFF5BAAFF);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        root.addView(title);

        TextView sub = new TextView(this);
        sub.setText("AI FLOATING ASSISTANT");
        sub.setTextSize(12);
        sub.setTextColor(0xFF8899AA);
        root.addView(sub);

        TextView status = new TextView(this);
        status.setText("● SYSTEM READY");
        status.setTextColor(0xFF44FF88);
        status.setPadding(0, 32, 0, 0);
        root.addView(status);

        Button startBtn = new Button(this);
        startBtn.setText("▶  START FLOATING");
        startBtn.setTextColor(0xFFFFFFFF);
        startBtn.setBackgroundColor(0xFF2255FF);
        startBtn.setTextSize(16);
        startBtn.setPadding(0, 32, 0, 32);
        startBtn.setOnClickListener(v -> requestOverlayAndStart());
        root.addView(startBtn);

        // Smart Tools grid label
        TextView toolsLabel = new TextView(this);
        toolsLabel.setText("\nSMART TOOLS");
        toolsLabel.setTextColor(0xFFFFFFFF);
        toolsLabel.setTypeface(null, android.graphics.Typeface.BOLD);
        root.addView(toolsLabel);

        // Tools grid
        String[][] tools = {
            {"Google", "AI Assistant", "Browser"},
            {"Translate", "OCR Scan", "Gallery"},
            {"Draw", "Notes", "Calculator"}
        };

        for (String[] row : tools) {
            LinearLayout rowLayout = new LinearLayout(this);
            rowLayout.setOrientation(LinearLayout.HORIZONTAL);
            for (String tool : row) {
                Button tb = new Button(this);
                tb.setText(tool);
                tb.setTextColor(0xFF5BAAFF);
                tb.setBackgroundColor(0xFF1A2A4A);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
                lp.setMargins(4, 4, 4, 4);
                tb.setLayoutParams(lp);
                tb.setOnClickListener(v -> handleTool(tool));
                rowLayout.addView(tb);
            }
            root.addView(rowLayout);
        }

        // Settings button
        Button settingsBtn = new Button(this);
        settingsBtn.setText("⚙ Settings");
        settingsBtn.setTextColor(0xFFFFFFFF);
        settingsBtn.setBackgroundColor(0xFF223344);
        settingsBtn.setOnClickListener(v ->
            startActivity(new Intent(this, SettingsActivity.class)));
        root.addView(settingsBtn);

        ScrollView sv = new ScrollView(this);
        sv.addView(root);
        setContentView(sv);
    }

    void requestOverlayAndStart() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M
                && !Settings.canDrawOverlays(this)) {
            Intent i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:" + getPackageName()));
            startActivityForResult(i, 1001);
        } else {
            startFloating();
        }
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        if (req == 1001) startFloating();
    }

    void startFloating() {
        Intent i = new Intent(this, FloatingService.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(i);
        } else {
            startService(i);
        }
        Toast.makeText(this, "Floating toolbar aktif", Toast.LENGTH_SHORT).show();
    }

    void handleTool(String tool) {
        switch (tool) {
            case "Google":
                startActivity(new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://google.com"))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
                break;
            case "Browser":
                startActivity(new Intent(this, BrowserActivity.class));
                break;
            case "Draw":
                startActivity(new Intent(this, DrawActivity.class));
                break;
            case "Gallery":
                startActivity(new Intent(Intent.ACTION_VIEW)
                    .setType("image/*"));
                break;
            case "Calculator":
                try {
                    startActivity(getPackageManager()
                        .getLaunchIntentForPackage("com.google.android.calculator"));
                } catch (Exception e) {
                    Toast.makeText(this, "Calculator tidak ditemukan", Toast.LENGTH_SHORT).show();
                }
                break;
        }
    }
    }
