package com.roblox.continueapp;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(1);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(30, 30, 30, 30);
        layout.setBackgroundColor(Color.rgb(12,17,32));

        TextView title = new TextView(this);
        title.setText("RCLOUDE");
        title.setTextSize(36);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);

        TextView subtitle = new TextView(this);
        subtitle.setText("ROBLOX BACKGROUND MONITOR");
        subtitle.setTextColor(Color.LTGRAY);
        subtitle.setGravity(Gravity.CENTER);

        TextView status = new TextView(this);
        status.setText("Monitoring belum aktif");
        status.setTextColor(Color.WHITE);
        status.setTextSize(16);
        status.setGravity(Gravity.CENTER);

        Button start = new Button(this);
        start.setText("START MONITORING");

        Button stop = new Button(this);
        stop.setText("STOP MONITORING");

        start.setOnClickListener(v -> {
            Intent i = new Intent(this, MonitoringService.class);
            if (android.os.Build.VERSION.SDK_INT >= 26) {
                startForegroundService(i);
            } else {
                startService(i);
            }
            status.setText("Monitoring aktif");
        });

        stop.setOnClickListener(v -> {
            stopService(new Intent(this, MonitoringService.class));
            status.setText("Monitoring dihentikan");
        });

        layout.addView(title);
        layout.addView(subtitle);
        layout.addView(status);
        layout.addView(start);
        layout.addView(stop);

        setContentView(layout);
    }
}
