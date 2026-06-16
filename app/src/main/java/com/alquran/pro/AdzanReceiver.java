/*
 * ==========================================
 * PROJECT: Al-Qur'an Pro
 * FILE: AdzanReceiver.java
 * VERSION: 2.0.0
 * DATE: 2026-06-04
 *
 * CHANGELOG:
 * - Rebuild receiver agar aman untuk Android 8+.
 * - Menggunakan startForegroundService pada Android Oreo ke atas.
 * - Menormalkan nama sholat sebelum dikirim ke AdzanService.
 * - Menambahkan fallback jika extra sholatName kosong.
 * - Menjaga service tetap non-exported dari manifest.
 * ==========================================
 */

package com.alquran.pro;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

public class AdzanReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (context == null) return;

        String sholatName = "dzuhur";

        if (intent != null && intent.getStringExtra("sholatName") != null) {
            sholatName = cleanPrayerName(intent.getStringExtra("sholatName"));
        }

        Intent serviceIntent = new Intent(context, AdzanService.class);
        serviceIntent.putExtra("sholatName", sholatName);

        try {
            if (Build.VERSION.SDK_INT >= 26) {
                context.startForegroundService(serviceIntent);
            } else {
                context.startService(serviceIntent);
            }
        } catch (Exception ignored) {}
    }

    private String cleanPrayerName(String value) {
        if (value == null) return "dzuhur";

        String v = value.toLowerCase().trim();

        if (v.contains("subuh") || v.contains("shubuh") || v.contains("fajr")) {
            return "subuh";
        }

        if (v.contains("dzuhur") || v.contains("zuhur")) {
            return "dzuhur";
        }

        if (v.contains("ashar") || v.contains("asar")) {
            return "ashar";
        }

        if (v.contains("maghrib")) {
            return "maghrib";
        }

        if (v.contains("isya") || v.contains("isha")) {
            return "isya";
        }

        return "dzuhur";
    }
}