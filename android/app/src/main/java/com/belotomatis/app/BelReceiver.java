package com.belotomatis.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

public class BelReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        String nama = intent.getStringExtra("nama");
        String waktu = intent.getStringExtra("waktu");

        Intent serviceIntent = new Intent(context, BelService.class);
        serviceIntent.setAction("RING");
        serviceIntent.putExtra("nama", nama);
        serviceIntent.putExtra("waktu", waktu);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(serviceIntent);
        } else {
            context.startService(serviceIntent);
        }
    }
}