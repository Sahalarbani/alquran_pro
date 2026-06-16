/*
 * ==========================================
 * CHANGELOG
 * Version: 1.1.0
 * Date: 2026-06-04
 * Updates:
 * - Implementasi Trik Thread Hopping menggunakan Handler Main Looper untuk sinkronisasi trigger HTML WebView.
 * - Injeksi otomatis Intent.FLAG_ACTIVITY_NEW_TASK pada seluruh rute pengalihan konteks.
 * - Penambahan Cascading Fallback System tiga tingkat (Plan A Vendor -> Plan B Google Whitelist -> Plan C Global Settings).
 * - Sistem penanganan error otomatis (Auto Error Handling) menggunakan intersepsi ActivityNotFoundException bertingkat.
 * - Pemeliharaan skema warna produksi: Hanya Onyx, Putih, dan Ungu Violet (Bebas dari warna Biru, Hijau, dan Abu-abu).
 * ==========================================
 */
package com.alquran.pro;

import android.app.Dialog;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class AutostartRedirector {

    private static final String PREFS_NAME = "AlquranProSettings";
    private static final String PREF_AUTOSTART_SHOWN = "autostart_dialog_shown";

    public static void checkAndShowWhitelistDialog(final Context context) {
        if (context == null) return;

        final SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        if (prefs.getBoolean(PREF_AUTOSTART_SHOWN, false)) {
            return;
        }

        final String manufacturer = Build.MANUFACTURER.toLowerCase();
        boolean needsWhitelist = manufacturer.contains("xiaomi") 
                || manufacturer.contains("redmi") 
                || manufacturer.contains("poco")
                || manufacturer.contains("samsung") 
                || manufacturer.contains("oppo") 
                || manufacturer.contains("realme")
                || manufacturer.contains("vivo") 
                || manufacturer.contains("huawei");

        if (!needsWhitelist) {
            return;
        }

        // Trik Thread Hopping: Paksa eksekusi dialog pindah dari Thread WebView ke Main UI Thread Android
        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override
            public void run() {
                try {
                    final Dialog dialog = new Dialog(context);
                    dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
                    
                    Window window = dialog.getWindow();
                    if (window != null) {
                        window.setBackgroundDrawable(new GradientDrawable() {{
                            setColor(Color.parseColor("#111111")); // Onyx Terbuka
                            setCornerRadius(dpToPx(context, 20));
                        }});
                    }

                    LinearLayout rootLayout = new LinearLayout(context);
                    rootLayout.setOrientation(LinearLayout.VERTICAL);
                    rootLayout.setPadding(dpToPx(context, 24), dpToPx(context, 24), dpToPx(context, 24), dpToPx(context, 24));
                    rootLayout.setGravity(Gravity.CENTER);

                    TextView titleText = new TextView(context);
                    titleText.setText("Optimasi Latar Belakang");
                    titleText.setTextColor(Color.parseColor("#FFFFFF"));
                    titleText.setTextSize(20);
                    titleText.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
                    titleText.setGravity(Gravity.CENTER);
                    LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                    titleParams.setMargins(0, 0, 0, dpToPx(context, 16));
                    rootLayout.addView(titleText, titleParams);

                    TextView descText = new TextView(context);
                    descText.setText("Agar alarm waktu sholat dan lantunan azan dapat berkumandang tepat waktu secara otomatis, sistem memerlukan izin aktivitas latar belakang.\n\nMohon aktifkan opsi 'Mulai Otomatis' (Autostart) dan ubah pembatasan baterai menjadi 'Tidak Ada Pembatasan' pada halaman setelah ini.");
                    descText.setTextColor(Color.parseColor("#FFFFFF"));
                    descText.setTextSize(15);
                    descText.setGravity(Gravity.CENTER);
                    LinearLayout.LayoutParams descParams = new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                    descParams.setMargins(0, 0, 0, dpToPx(context, 24));
                    rootLayout.addView(descText, descParams);

                    Button actionButton = new Button(context);
                    actionButton.setText("Buka Pengaturan");
                    actionButton.setTextColor(Color.parseColor("#FFFFFF"));
                    actionButton.setTextSize(16);
                    actionButton.setTypeface(null, Typeface.BOLD);
                    actionButton.setAllCaps(false);
                    actionButton.setBackground(new GradientDrawable() {{
                        setColor(Color.parseColor("#6A0D91")); // Ungu Violet Produksi
                        setCornerRadius(dpToPx(context, 12));
                    }});
                    
                    LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT, dpToPx(context, 50));
                    rootLayout.addView(actionButton, buttonParams);

                    actionButton.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            prefs.edit().putBoolean(PREF_AUTOSTART_SHOWN, true).apply();
                            dialog.dismiss();
                            routeToVendorSettings(context, manufacturer);
                        }
                    });

                    TextView closeText = new TextView(context);
                    closeText.setText("Sudah Diizinkan / Tutup");
                    closeText.setTextColor(Color.parseColor("#FFFFFF")); 
                    closeText.setTextSize(14);
                    closeText.setGravity(Gravity.CENTER);
                    closeText.setPadding(0, dpToPx(context, 16), 0, 0);
                    
                    LinearLayout.LayoutParams closeParams = new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                    rootLayout.addView(closeText, closeParams);

                    closeText.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            prefs.edit().putBoolean(PREF_AUTOSTART_SHOWN, true).apply();
                            dialog.dismiss();
                        }
                    });

                    dialog.setContentView(rootLayout);
                    dialog.setCancelable(false);

                    if (window != null) {
                        WindowManager.LayoutParams params = window.getAttributes();
                        params.width = (int) (context.getResources().getDisplayMetrics().widthPixels * 0.88);
                        window.setAttributes(params);
                    }

                    dialog.show();
                } catch (Exception ignored) {
                    // Penanganan auto-error tingkat layout jika pembuatan dialog via thread hopping gagal
                }
            }
        });
    }

    private static void routeToVendorSettings(final Context context, final String manufacturer) {
        // Enforce intent delivery pada Main Looper untuk bypass restriksi background intent dari WebView
        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override
            public void run() {
                Intent intent = new Intent();
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); // Suntik flag task stack baru
                boolean success = false;

                // PLAN A: Tembak langsung rute spesifik komponen internal vendor
                try {
                    if (manufacturer.contains("xiaomi") || manufacturer.contains("redmi") || manufacturer.contains("poco")) {
                        intent.setComponent(new ComponentName("com.miui.securitycenter", "com.miui.permcenter.autostart.AutoStartManagementActivity"));
                        context.startActivity(intent);
                        success = true;
                    } else if (manufacturer.contains("oppo") || manufacturer.contains("realme")) {
                        try {
                            intent.setComponent(new ComponentName("com.coloros.safetcenter", "com.coloros.safetcenter.permission.startup.StartupAppListActivity"));
                            context.startActivity(intent);
                            success = true;
                        } catch (Exception e) {
                            intent.setComponent(new ComponentName("com.coloros.safetcenter", "com.coloros.safetcenter.startupapp.StartupAppListActivity"));
                            context.startActivity(intent);
                            success = true;
                        }
                    } else if (manufacturer.contains("vivo")) {
                        try {
                            intent.setComponent(new ComponentName("com.vivo.permissionmanager", "com.vivo.permissionmanager.activity.BgStartUpManagerActivity"));
                            context.startActivity(intent);
                            success = true;
                        } catch (Exception e) {
                            intent.setComponent(new ComponentName("com.iqoo.secure", "com.iqoo.secure.ui.phoneoptimize.BgStartUpManager"));
                            context.startActivity(intent);
                            success = true;
                        }
                    } else if (manufacturer.contains("huawei")) {
                        intent.setComponent(new ComponentName("com.huawei.systemmanager", "com.huawei.systemmanager.optimize.process.ProtectAppsActivity"));
                        context.startActivity(intent);
                        success = true;
                    } else if (manufacturer.contains("samsung")) {
                        intent.setComponent(new ComponentName("com.samsung.android.lool", "com.samsung.android.sm.ui.battery.BatteryActivity"));
                        context.startActivity(intent);
                        success = true;
                    }
                } catch (Exception e) {
                    // Auto Error Handling: Jika komponen internal di-reject OS atau diubah vendor, tandai kegagalan
                    success = false;
                }

                // PLAN B: Otomatis eksekusi jaring pengaman jika komponen vendor tidak merespon (Bypass)
                if (!success) {
                    try {
                        Intent fallbackIntent = new Intent();
                        fallbackIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            fallbackIntent.setAction(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS);
                            fallbackIntent.setData(Uri.parse("package:" + context.getPackageName()));
                            context.startActivity(fallbackIntent);
                        } else {
                            fallbackIntent.setAction(Settings.ACTION_SETTINGS);
                            context.startActivity(fallbackIntent);
                        }
                    } catch (Exception ignored) {
                        // PLAN C: Defensive fallback terakhir menuju menu pengaturan global inti Android
                        try {
                            Intent finalIntent = new Intent(Settings.ACTION_SETTINGS);
                            finalIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                            context.startActivity(finalIntent);
                        } catch (Exception finalException) {
                            // Proteksi mutlak dari kegagalan sistem OS level rendah
                        }
                    }
                }
            }
        });
    }

    private static int dpToPx(Context context, int dp) {
        float density = context.getResources().getDisplayMetrics().density;
        return Math.round((float) dp * density);
    }
}
