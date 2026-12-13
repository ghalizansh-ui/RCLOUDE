package com.roblox.continueapp;

import android.Manifest;
import android.app.*;
import android.os.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.widget.*;
import android.net.*;
import android.provider.Settings;

public class MainActivity extends Activity {

    LinearLayout root;
    TextView internetStatus, robloxStatus, monitorStatus;
    Handler handler = new Handler();

    int bg = Color.rgb(12,17,32);
    int card = Color.rgb(25,33,53);
    int blue = Color.rgb(70,130,255);

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg);

        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                new String[]{Manifest.permission.POST_NOTIFICATIONS}, 10
            );
        }

        buildUI();
    }

    GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        return d;
    }

    TextView text(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        return t;
    }

    void buildUI() {
        ScrollView scroll = new ScrollView(this);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(20,24,20,30);
        root.setBackgroundColor(bg);
        scroll.addView(root);
        setContentView(scroll);

        TextView logo = text("RCLOUDE", 32, Color.WHITE);
        logo.setTypeface(null, Typeface.BOLD);
        root.addView(logo);

        TextView subtitle = text(
            "ROBLOX BACKGROUND MONITOR", 12,
            Color.rgb(130,160,220)
        );
        root.addView(subtitle);

        addSpace(24);

        LinearLayout welcome = panel();
        welcome.addView(text("Welcome to RCLOUDE V3", 20, Color.WHITE));
        welcome.addView(text(
            "Monitor your connection and check Roblox status.",
            13, Color.LTGRAY
        ));
        root.addView(welcome);

        addSpace(16);

        internetStatus = text("● Internet: Checking...", 15, Color.WHITE);
        robloxStatus = text("● Roblox: Checking...", 15, Color.WHITE);
        monitorStatus = text("● Monitoring: OFF", 15, Color.WHITE);

        LinearLayout status = panel();
        status.addView(text("DEVICE STATUS", 13, blue));
        status.addView(internetStatus);
        status.addView(robloxStatus);
        status.addView(monitorStatus);
        root.addView(status);

        addSpace(16);

        addButton("START MONITORING", blue, v -> startMonitor());
        addButton("STOP MONITORING", Color.rgb(180,55,65), v -> stopMonitor());
        addButton("OPEN ROBLOX", Color.rgb(35,145,100), v -> openRoblox());
        addButton("BATTERY SETTINGS", card, v -> batterySettings());
        addButton("HOW TO USE", card, v -> showGuide());

        addSpace(18);

        TextView note = text(
            "RCLOUDE cannot guarantee that Roblox stays connected " +
            "when Android suspends the game. Keep Roblox and RCLOUDE " +
            "configured appropriately in your phone's battery settings.",
            12, Color.LTGRAY
        );
        root.addView(note);

        refresh();
    }

    LinearLayout panel() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(18,18,18,18);
        box.setBackground(shape(card, 20));
        box.setSpacing(12);
        return box;
    }

    void addSpace(int h) {
        Space s = new Space(this);
        root.addView(s, new LinearLayout.LayoutParams(1,h));
    }

    void addButton(String label, int color,
                   android.view.View.OnClickListener click) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(Color.WHITE);
        b.setAllCaps(false);
        b.setBackground(shape(color, 18));
        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1,58);
        p.bottomMargin = 10;
        root.addView(b,p);
        b.setOnClickListener(click);
    }

    boolean internet() {
        try {
            ConnectivityManager cm =
                (ConnectivityManager)getSystemService(CONNECTIVITY_SERVICE);
            Network n = cm.getActiveNetwork();
            if (n == null) return false;
            NetworkCapabilities c = cm.getNetworkCapabilities(n);
            return c != null &&
                c.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
        } catch (Exception e) {
            return false;
        }
    }

    boolean hasRoblox() {
        try {
            getPackageManager().getPackageInfo("com.roblox.client",0);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    void refresh() {
        internetStatus.setText(
            internet() ? "● Internet: Connected" : "● Internet: Not connected"
        );
        robloxStatus.setText(
            hasRoblox() ? "● Roblox: Installed" : "● Roblox: Not found"
        );

        boolean running = getSharedPreferences("rc",0)
            .getBoolean("monitor",false);
        monitorStatus.setText(
            running ? "● Monitoring: ON" : "● Monitoring: OFF"
        );
    }

    void startMonitor() {
        Intent i = new Intent(this, MonitoringService.class);
        if (Build.VERSION.SDK_INT >= 26) startForegroundService(i);
        else startService(i);

        getSharedPreferences("rc",0).edit()
            .putBoolean("monitor",true).apply();
        refresh();
        Toast.makeText(this,"Monitoring started",Toast.LENGTH_SHORT).show();
    }

    void stopMonitor() {
        stopService(new Intent(this, MonitoringService.class));
        getSharedPreferences("rc",0).edit()
            .putBoolean("monitor",false).apply();
        refresh();
        Toast.makeText(this,"Monitoring stopped",Toast.LENGTH_SHORT).show();
    }

    void openRoblox() {
        Intent i = getPackageManager()
            .getLaunchIntentForPackage("com.roblox.client");
        if (i != null) startActivity(i);
        else Toast.makeText(this,
            "Roblox belum terpasang.",Toast.LENGTH_LONG).show();
    }

    void batterySettings() {
        try {
            startActivity(new Intent(
                Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS
            ));
        } catch (Exception e) {
            startActivity(new Intent(Settings.ACTION_SETTINGS));
        }
    }

    void showGuide() {
        new AlertDialog.Builder(this)
            .setTitle("RCLOUDE Guide")
            .setMessage(
                "1. Install and login to Roblox through the official app.\n\n" +
                "2. Open Roblox and enter your game.\n\n" +
                "3. Return to RCLOUDE and press START MONITORING.\n\n" +
                "4. Check battery settings for RCLOUDE and Roblox.\n\n" +
                "5. Android or Roblox may still pause or disconnect the game."
            )
            .setPositiveButton("OK",null)
            .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (internetStatus != null) refresh();
    }
}
