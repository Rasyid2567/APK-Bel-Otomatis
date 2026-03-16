package com.belotomatis.app;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {

    private static final int REQ_NOTIF = 1001;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        registerPlugin(BelPlugin.class);
        super.onCreate(savedInstanceState);

        // Buat notification channel prioritas tinggi
        buatNotifChannel();

        // Minta izin notifikasi otomatis (Android 13+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQ_NOTIF);
            }
        }

        // Start background service
        Intent serviceIntent = new Intent(this, BelService.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(serviceIntent);
        } else {
            startService(serviceIntent);
        }
    }

    private void buatNotifChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager nm = getSystemService(NotificationManager.class);

            // Prioritas tinggi = muncul heads-up + bunyi + tembus DND
            NotificationChannel channel = new NotificationChannel(
                    "bel_otomatis_channel",
                    "Bel Otomatis",
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Notifikasi jadwal bel");
            channel.enableVibration(true);
            channel.setShowBadge(true);
            channel.enableLights(true);
            channel.setBypassDnd(true); // Tembus mode Do Not Disturb!
            nm.createNotificationChannel(channel);
        }
    }
}