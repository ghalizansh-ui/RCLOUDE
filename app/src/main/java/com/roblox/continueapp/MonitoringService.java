package com.roblox.continueapp;

import android.app.*;
import android.os.*;
import android.content.*;
import android.net.*;
import android.graphics.Color;

public class MonitoringService extends Service {

    private Handler handler;
    private Runnable checker;
    private PowerManager.WakeLock wakeLock;

    private final String CHANNEL = "rcloude_monitor";

    @Override
    public void onCreate() {
        super.onCreate();

        createChannel();

        Notification notification = buildNotification(
            "RCLOUDE is monitoring your device"
        );

        startForeground(1, notification);

        PowerManager pm =
            (PowerManager)getSystemService(POWER_SERVICE);

        wakeLock = pm.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK,
            "RCLOUDE::Monitoring"
        );

        if (!wakeLock.isHeld()) {
            wakeLock.acquire();
        }

        handler = new Handler();
        checker = new Runnable() {
            @Override
            public void run() {
                boolean online = internetAvailable();
                boolean installed = robloxInstalled();

                String status =
                    "Internet: " + (online ? "Connected" : "Disconnected") +
                    " | Roblox: " + (installed ? "Installed" : "Not found");

                NotificationManager nm =
                    (NotificationManager)getSystemService(NOTIFICATION_SERVICE);

                nm.notify(1, buildNotification(status));

                handler.postDelayed(this, 30000);
            }
        };

        handler.post(checker);
    }

    private void createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel = new NotificationChannel(
                CHANNEL, "RCLOUDE Monitoring",
                NotificationManager.IMPORTANCE_LOW
            );
            channel.setDescription("RCLOUDE device monitoring");
            NotificationManager nm =
                (NotificationManager)getSystemService(NOTIFICATION_SERVICE);
            nm.createNotificationChannel(channel);
        }
    }

    private Notification buildNotification(String message) {
        Notification.Builder b;

        if (Build.VERSION.SDK_INT >= 26)
            b = new Notification.Builder(this, CHANNEL);
        else
            b = new Notification.Builder(this);

        return b.setContentTitle("RCLOUDE V3")
            .setContentText(message)
            .setSmallIcon(android.R.drawable.ic_menu_info_details)
            .setOngoing(true)
            .build();
    }

    private boolean internetAvailable() {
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

    private boolean robloxInstalled() {
        try {
            getPackageManager().getPackageInfo("com.roblox.client",0);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        getSharedPreferences("rc",0).edit()
            .putBoolean("monitor",true).apply();
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        if (handler != null && checker != null)
            handler.removeCallbacks(checker);

        if (wakeLock != null && wakeLock.isHeld())
            wakeLock.release();

        getSharedPreferences("rc",0).edit()
            .putBoolean("monitor",false).apply();

        super.onDestroy();
    }

    @Override
    public android.os.IBinder onBind(Intent intent) {
        return null;
    }
}
