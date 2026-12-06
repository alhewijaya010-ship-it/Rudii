package com.rudii.app;

import android.app.*;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.os.*;
import android.view.*;
import android.widget.*;

public class FloatingService extends Service {
    private WindowManager wm;
    private LinearLayout toolbar;
    private WindowManager.LayoutParams params;
    private int initX, initY, touchX, touchY;

    static final String CHANNEL_ID = "rudii_channel";

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
        Notification notif = new Notification.Builder(this, CHANNEL_ID)
            .setContentTitle("RUDII aktif")
            .setContentText("Floating toolbar berjalan")
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .build();
        startForeground(1, notif);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        buildToolbar();
        return START_STICKY;
    }

    void buildToolbar() {
        toolbar = new LinearLayout(this);
        toolbar.setOrientation(LinearLayout.VERTICAL);
        toolbar.setBackgroundColor(0xDD1A2A4A);
        toolbar.setPadding(8, 16, 8, 16);

        // Rounded corners via background drawable
        android.graphics.drawable.GradientDrawable bg =
            new android.graphics.drawable.GradientDrawable();
        bg.setColor(0xDD1A2A4A);
        bg.setCornerRadius(32f);
        toolbar.setBackground(bg);

        String[] labels = {"🔍", "+", "🌐", "✏️", "🖼️"};
        String[] actions = {"search", "plus", "browser", "draw", "gallery"};

        for (int i = 0; i < labels.length; i++) {
            final String action = actions[i];
            Button btn = new Button(this);
            btn.setText(labels[i]);
            btn.setTextSize(22);
            btn.setBackgroundColor(0x00000000);
            btn.setTextColor(0xFF5BAAFF);
            btn.setMinHeight(0);
            btn.setMinimumHeight(0);
            btn.setPadding(16, 16, 16, 16);
            btn.setOnClickListener(v -> handleAction(action));
            toolbar.addView(btn);
        }

        toolbar.setOnTouchListener((v, e) -> {
            switch (e.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    initX = params.x; initY = params.y;
                    touchX = (int) e.getRawX(); touchY = (int) e.getRawY();
                    break;
                case MotionEvent.ACTION_MOVE:
                    params.x = initX + (int)(e.getRawX() - touchX);
                    params.y = initY + (int)(e.getRawY() - touchY);
                    wm.updateViewLayout(toolbar, params);
                    break;
            }
            return false;
        });

        params = new WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        );
        params.gravity = Gravity.TOP | Gravity.START;
        params.x = 20;
        params.y = 300;

        wm.addView(toolbar, params);
    }

    void handleAction(String action) {
        switch (action) {
            case "search":
                Intent si = new Intent(Intent.ACTION_WEB_SEARCH);
                si.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(si);
                break;
            case "browser":
                startActivity(new Intent(this, BrowserActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
                break;
            case "draw":
                startActivity(new Intent(this, DrawActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
                break;
            case "gallery":
                startActivity(new Intent(Intent.ACTION_VIEW)
                    .setType("image/*")
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
                break;
        }
    }

    void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel ch = new NotificationChannel(
                CHANNEL_ID, "RUDII Service", NotificationManager.IMPORTANCE_LOW);
            getSystemService(NotificationManager.class).createNotificationChannel(ch);
        }
    }

    @Override
    public IBinder onBind(Intent i) { return null; }

    @Override
    public void onDestroy() {
        if (toolbar != null) wm.removeView(toolbar);
    }
  }
