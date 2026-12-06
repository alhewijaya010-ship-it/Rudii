package com.rudii.app;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.*;

public class SettingsActivity extends Activity {
    SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("rudii_prefs", MODE_PRIVATE);

        ScrollView sv = new ScrollView(this);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(32, 32, 32, 32);
        layout.setBackgroundColor(0xFF0D1B2A);

        TextView title = new TextView(this);
        title.setText("Settings");
        title.setTextSize(24);
        title.setTextColor(0xFF5BAAFF);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        layout.addView(title);

        addSlider(layout, "Ukuran Tombol", "btn_size", 30, 80, 48);
        addSlider(layout, "Transparansi", "transparency", 0, 100, 80);

        String[] toggles = {"Dark Mode", "Google", "AI Assistant", "Browser",
                            "Translate", "Gallery", "Draw", "Notes", "Calculator"};
        for (String t : toggles) {
            Switch sw = new Switch(this);
            sw.setText(t);
            sw.setTextColor(0xFFFFFFFF);
            sw.setChecked(prefs.getBoolean("toggle_" + t, true));
            sw.setOnCheckedChangeListener((b, checked) ->
                prefs.edit().putBoolean("toggle_" + t, checked).apply());
            layout.addView(sw);
        }

        sv.addView(layout);
        setContentView(sv);
    }

    void addSlider(LinearLayout parent, String label, String key, int min, int max, int def) {
        TextView tv = new TextView(this);
        tv.setText(label);
        tv.setTextColor(0xFFFFFFFF);
        tv.setPadding(0, 16, 0, 4);

        SeekBar sb = new SeekBar(this);
        sb.setMax(max - min);
        sb.setProgress(prefs.getInt(key, def) - min);
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean u) {
                prefs.edit().putInt(key, p + min).apply();
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });
        parent.addView(tv);
        parent.addView(sb);
    }
}
