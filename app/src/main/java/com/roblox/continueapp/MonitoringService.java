package com.roblox.continueapp;

import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.net.*;
import android.os.*;
import android.graphics.Color;

public class MonitoringService extends Service {

    private Handler handler;
    private Runnable monitor;
    private static final String CHANNEL = "rcloude_monitor";

    @Override
    public void onCreate() {
        super.onCreate();

        handler = new Handler(Looper.getMainLooper());

        NotificationManager nm =
            (NotificationManager) getSystemService(NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= 26) {
            nm.createNotificationChannel(
                new NotificationChannel(
                    CHANNEL, "RCLOUDE Monitoring",
                    NotificationManager.IMPORTANCE_LOW
                )
            );
        }

        startForeground(1, notification("Monitoring dimulai"));

        monitor = new Runnable() {
            @Override
            public void run() {
                updateStatus();
                handler.postDelayed(this, 30000);
            }
        };

        handler.post(monitor);
    }

    private void updateStatus() {
        boolean installed;

        try {
            getPackageManager().getPackageInfo(
                "com.roblox.client", 0
            );
            installed = true;
        } catch (PackageManager.NameNotFoundException e) {
            installed = false;
        }

        ConnectivityManager cm =
            (ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);

        boolean internet = false;

        if (cm != null) {
            Network network = cm.getActiveNetwork();
            NetworkCapabilities caps =
                cm.getNetworkCapabilities(network);

            internet = caps != null &&
                caps.hasCapability(
                    NetworkCapabilities.NET_CAPABILITY_INTERNET
                );
        }

        String status;

        if (!installed) {
            status = "Roblox belum terpasang";
        } else if (!internet) {
            status = "Internet tidak tersedia";
        } else {
            status = "Roblox terpasang | Internet tersedia";
        }

        NotificationManager nm =
            (NotificationManager) getSystemService(NOTIFICATION_SERVICE);

        nm.notify(1, notification(status));
    }

    private Notification notification(String message) {
        Notification.Builder builder;

        if (Build.VERSION.SDK_INT >= 26) {
            builder = new Notification.Builder(this, CHANNEL);
        } else {
            builder = new Notification.Builder(this);
        }

        return builder
            .setContentTitle("RCLOUDE")
            .setContentText(message)
            .setSmallIcon(android.R.drawable.ic_menu_info_details)
            .setOngoing(true)
            .build();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        if (handler != null && monitor != null) {
            handler.removeCallbacks(monitor);
        }
        super.onDestroy();
    }

    @Override
    public android.os.IBinder onBind(Intent intent) {
        return null;
    }
}
