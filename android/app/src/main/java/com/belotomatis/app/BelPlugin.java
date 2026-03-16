package com.belotomatis.app;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Base64;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.File;
import java.io.FileOutputStream;
import java.util.Calendar;

@CapacitorPlugin(name = "BelPlugin")
public class BelPlugin extends Plugin {

    // Simpan file audio ke penyimpanan internal
    @PluginMethod
    public void simpanAudio(PluginCall call) {
        try {
            String base64Data = call.getString("data");
            String fileName = call.getString("fileName");

            if (base64Data == null || fileName == null) {
                call.reject("Data atau fileName kosong");
                return;
            }

            // Hapus prefix base64 jika ada (contoh: "data:audio/mp3;base64,")
            if (base64Data.contains(",")) {
                base64Data = base64Data.split(",")[1];
            }

            byte[] audioBytes = Base64.decode(base64Data, Base64.DEFAULT);

            // Simpan ke folder internal app
            File audioDir = new File(getContext().getFilesDir(), "audio");
            if (!audioDir.exists()) audioDir.mkdirs();

            File audioFile = new File(audioDir, fileName);
            FileOutputStream fos = new FileOutputStream(audioFile);
            fos.write(audioBytes);
            fos.close();

            JSObject result = new JSObject();
            result.put("path", audioFile.getAbsolutePath());
            call.resolve(result);

        } catch (Exception e) {
            call.reject("Gagal simpan audio: " + e.getMessage());
        }
    }

    // Hapus file audio dari penyimpanan internal
    @PluginMethod
    public void hapusAudio(PluginCall call) {
        try {
            String fileName = call.getString("fileName");
            File audioFile = new File(getContext().getFilesDir() + "/audio", fileName);
            if (audioFile.exists()) audioFile.delete();
            call.resolve();
        } catch (Exception e) {
            call.reject("Gagal hapus audio: " + e.getMessage());
        }
    }

    @PluginMethod
    public void setJadwal(PluginCall call) {
        try {
            JSONArray jadwal = call.getArray("jadwal");
            AlarmManager am = (AlarmManager) getContext().getSystemService(Context.ALARM_SERVICE);

            // Cancel semua alarm lama
            for (int i = 2000; i < 3000; i++) {
                Intent intent = new Intent(getContext(), BelReceiver.class);
                PendingIntent pi = PendingIntent.getBroadcast(getContext(), i, intent,
                        PendingIntent.FLAG_NO_CREATE | PendingIntent.FLAG_IMMUTABLE);
                if (pi != null) { am.cancel(pi); pi.cancel(); }
            }

            // Set alarm baru
            for (int i = 0; i < jadwal.length(); i++) {
                JSONObject j = jadwal.getJSONObject(i);
                String waktu = j.getString("waktu");
                String nama = j.getString("nama");
                String suara = j.getString("suara");
                JSONArray hari = j.getJSONArray("hari");

                String[] parts = waktu.split(":");
                int jam = Integer.parseInt(parts[0]);
                int menit = Integer.parseInt(parts[1]);

                for (int h = 0; h < hari.length(); h++) {
                    int hariInt = hari.getInt(h);
                    int calDay = (hariInt == 0) ? Calendar.SUNDAY : hariInt + 1;

                    Calendar cal = Calendar.getInstance();
                    cal.set(Calendar.DAY_OF_WEEK, calDay);
                    cal.set(Calendar.HOUR_OF_DAY, jam);
                    cal.set(Calendar.MINUTE, menit);
                    cal.set(Calendar.SECOND, 0);
                    cal.set(Calendar.MILLISECOND, 0);
                    if (cal.getTimeInMillis() <= System.currentTimeMillis()) {
                        cal.add(Calendar.WEEK_OF_YEAR, 1);
                    }

                    Intent alarmIntent = new Intent(getContext(), BelReceiver.class);
                    alarmIntent.putExtra("nama", nama);
                    alarmIntent.putExtra("waktu", waktu);
                    alarmIntent.putExtra("suara", suara);

                    int reqCode = 2000 + (i * 10) + h;
                    PendingIntent pi = PendingIntent.getBroadcast(getContext(), reqCode, alarmIntent,
                            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(), pi);
                    } else {
                        am.setExact(AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(), pi);
                    }
                }
            }

            call.resolve();
        } catch (Exception e) {
            call.reject("Error: " + e.getMessage());
        }
    }

    // Bunyikan bel langsung dari foreground (ikut volume alarm)
    @PluginMethod
    public void bunyikanBelNative(PluginCall call) {
        try {
            String suara = call.getString("suara");
            Intent serviceIntent = new Intent(getContext(), BelService.class);
            serviceIntent.setAction("RING");
            serviceIntent.putExtra("nama", "Tes Suara");
            serviceIntent.putExtra("waktu", "--:--");
            serviceIntent.putExtra("suara", suara != null ? suara : "ding");
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                getContext().startForegroundService(serviceIntent);
            } else {
                getContext().startService(serviceIntent);
            }
            call.resolve();
        } catch (Exception e) {
            call.reject("Error: " + e.getMessage());
        }
    }

    @PluginMethod
    public void startService(PluginCall call) {
        Intent intent = new Intent(getContext(), BelService.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            getContext().startForegroundService(intent);
        } else {
            getContext().startService(intent);
        }
        call.resolve();
    }
}