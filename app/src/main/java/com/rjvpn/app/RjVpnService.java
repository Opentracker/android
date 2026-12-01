package com.rjvpn.app;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.net.VpnService;
import android.os.Build;

public class RjVpnService extends VpnService {
    public static final String ACTION_START = "com.rjvpn.app.START";
    private static final String CHANNEL = "rjvpn_status";
    private static final int NOTIFICATION_ID = 71;

    @Override public void onCreate() {
        super.onCreate();
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel = new NotificationChannel(CHANNEL, "RJ VPN status", NotificationManager.IMPORTANCE_LOW);
            channel.setDescription("Shows when RJ VPN permission/service status is active.");
            getSystemService(NotificationManager.class).createNotificationChannel(channel);
        }
    }
    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && ACTION_START.equals(intent.getAction())) {
            Intent open = new Intent(this, MainActivity.class);
            PendingIntent pi = PendingIntent.getActivity(this, 0, open,
                PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0));
            Notification.Builder b = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(this, CHANNEL) : new Notification.Builder(this);
            Notification n = b.setSmallIcon(android.R.drawable.ic_lock_lock)
                .setContentTitle("RJ VPN")
                .setContentText("Permission active • Tunnel server not configured")
                .setOngoing(true).setContentIntent(pi).build();
            startForeground(NOTIFICATION_ID, n);
        } else {
            stopForeground(true);
            stopSelf();
        }
        return START_NOT_STICKY;
    }
    @Override public void onDestroy() { stopForeground(true); super.onDestroy(); }
    @Override public android.os.IBinder onBind(Intent intent) { return super.onBind(intent); }
}
