package com.roblox.continueapp;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

public class MainActivity extends Activity {

    LinearLayout content;
    TextView robloxStatus, internetStatus, monitorStatus;

    int bg = Color.rgb(10, 17, 32);
    int card = Color.rgb(25, 39, 63);
    int blue = Color.rgb(48, 112, 210);
    int white = Color.WHITE;
    int muted = Color.rgb(165, 184, 211);

    int dp(float value) {
        return (int)(value * getResources()
            .getDisplayMetrics().density);
    }

    GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    TextView text(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        return t;
    }

    TextView heading(String value) {
        TextView t = text(value, 17, white);
        t.setTypeface(null, Typeface.BOLD);
        return t;
    }

    LinearLayout section() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(17), dp(16), dp(17), dp(16));
        box.setBackground(shape(card, 18));

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, -2);
        p.bottomMargin = dp(14);
        content.addView(box, p);
        return box;
    }

    Button makeButton(String label, int color) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(white);
        b.setTextSize(13);
        b.setAllCaps(false);
        b.setBackground(shape(color, 13));
        b.setPadding(dp(8), dp(10), dp(8), dp(10));
        return b;
    }

    void gap(LinearLayout box, int height) {
        View v = new View(this);
        box.addView(v, new LinearLayout.LayoutParams(1, dp(height)));
    }

    boolean isRobloxInstalled() {
        try {
            getPackageManager().getPackageInfo(
                "com.roblox.client", 0
            );
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    boolean hasInternet() {
        ConnectivityManager cm =
            (ConnectivityManager)getSystemService(
                Context.CONNECTIVITY_SERVICE
            );

        if (cm == null) return false;

        Network network = cm.getActiveNetwork();
        if (network == null) return false;

        NetworkCapabilities caps =
            cm.getNetworkCapabilities(network);

        return caps != null &&
            caps.hasCapability(
                NetworkCapabilities.NET_CAPABILITY_INTERNET
            );
    }

    void refreshStatus() {
        boolean installed = isRobloxInstalled();
        boolean internet = hasInternet();

        robloxStatus.setText(installed
            ? "Terpasang"
            : "Belum terpasang");

        robloxStatus.setTextColor(installed
            ? Color.rgb(90, 220, 150)
            : Color.rgb(255, 170, 90));

        internetStatus.setText(internet
            ? "Tersedia"
            : "Tidak tersedia");

        internetStatus.setTextColor(internet
            ? Color.rgb(90, 220, 150)
            : Color.rgb(255, 110, 110));
    }

    void openRoblox() {
        Intent launch = getPackageManager()
            .getLaunchIntentForPackage("com.roblox.client");

        if (launch != null) {
            startActivity(launch);
        } else {
            Toast.makeText(this,
                "Roblox belum terpasang",
                Toast.LENGTH_SHORT).show();
        }
    }

    void startMonitoring() {
        Intent i = new Intent(this, MonitoringService.class);

        if (android.os.Build.VERSION.SDK_INT >= 26) {
            startForegroundService(i);
        } else {
            startService(i);
        }

        monitorStatus.setText("MONITORING AKTIF");
        monitorStatus.setTextColor(
            Color.rgb(90, 220, 150)
        );
    }

    void stopMonitoring() {
        stopService(new Intent(this, MonitoringService.class));

        monitorStatus.setText("MONITORING BERHENTI");
        monitorStatus.setTextColor(
            Color.rgb(255, 170, 90)
        );
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(bg);

        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(20), dp(35), dp(20), dp(25));

        scroll.addView(content);
        setContentView(scroll);

        TextView logo = text("RCLOUDE", 34, white);
        logo.setTypeface(null, Typeface.BOLD);
        content.addView(logo);

        TextView sub = text(
            "ROBLOX BACKGROUND ASSISTANT",
            11, muted
        );
        content.addView(sub);

        gap(content, 25);

        LinearLayout hero = section();
        hero.setBackground(shape(
            Color.rgb(31, 65, 112), 20
        ));

        hero.addView(text("WELCOME BACK", 11,
            Color.rgb(195, 220, 255)));

        gap(hero, 8);

        TextView title = text("Your game companion", 22, white);
        title.setTypeface(null, Typeface.BOLD);
        hero.addView(title);

        gap(hero, 5);

        hero.addView(text(
            "Pantau Roblox dan koneksi perangkatmu.",
            12, Color.rgb(215, 228, 247)
        ));

        gap(content, 2);

        LinearLayout monitor = section();
        monitor.addView(heading("MONITORING"));

        gap(monitor, 10);

        monitorStatus = text(
            "MONITORING BELUM DIMULAI", 13,
            Color.rgb(255, 190, 100)
        );
        monitorStatus.setTypeface(null, Typeface.BOLD);
        monitor.addView(monitorStatus);

        gap(monitor, 12);

        Button start = makeButton(
            "START MONITORING",
            blue
        );
        monitor.addView(start);

        gap(monitor, 5);

        Button stop = makeButton(
            "STOP MONITORING",
            Color.rgb(75, 85, 105)
        );
        monitor.addView(stop);

        start.setOnClickListener(v -> startMonitoring());
        stop.setOnClickListener(v -> stopMonitoring());

        LinearLayout status = section();
        status.addView(heading("DEVICE STATUS"));
        gap(status, 12);

        robloxStatus = text("Memeriksa...", 14, white);
        internetStatus = text("Memeriksa...", 14, white);

        status.addView(text("Roblox", 11, muted));
        status.addView(robloxStatus);
        gap(status, 12);

        status.addView(text("Internet", 11, muted));
        status.addView(internetStatus);
        gap(status, 12);

        Button refresh = makeButton(
            "REFRESH STATUS",
            Color.rgb(45, 65, 95)
        );
        status.addView(refresh);
        refresh.setOnClickListener(v -> refreshStatus());

        LinearLayout tools = section();
        tools.addView(heading("QUICK TOOLS"));
        gap(tools, 12);

        Button open = makeButton(
            "OPEN ROBLOX",
            blue
        );
        tools.addView(open);
        open.setOnClickListener(v -> openRoblox());

        gap(tools, 8);

        Button battery = makeButton(
            "BATTERY SETTINGS",
            Color.rgb(45, 65, 95)
        );
        tools.addView(battery);

        battery.setOnClickListener(v -> {
            try {
                startActivity(new Intent(
                    android.provider.Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS
                ));
            } catch (Exception e) {
                startActivity(new Intent(
                    android.provider.Settings.ACTION_SETTINGS
                ));
            }
        });

        LinearLayout info = section();
        info.addView(heading("ABOUT RCLOUDE"));
        gap(info, 8);
        info.addView(text(
            "Version 2.0\n"
            + "Roblox Background Assistant\n\n"
            + "RCLOUDE memantau status aplikasi dan "
            + "koneksi internet. Aplikasi ini tidak "
            + "menjamin Roblox tetap tersambung ketika "
            + "Android membatasi aplikasi.",
            12, muted
        ));

        refreshStatus();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (robloxStatus != null) {
            refreshStatus();
        }
    }
}
