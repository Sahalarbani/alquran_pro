/*
 * ==========================================
 * CHANGELOG
 * Version: 1.0.0
 * Date: 2026-06-01
 * Updates:
 * - Inisialisasi modul CrashReporter global untuk penanganan unhandled exceptions.
 * - Pengumpulan telemetri perangkat (Android version, SDK, Brand, Model, App Version).
 * - Pengiriman data log error secara otomatis menggunakan HTTP POST REST API (Firebase Realtime Database compatible).
 * - Implementasi Thread Joining untuk memblokir terminasi OS sampai payload terkirim.
 * - Pengembalian ke Default Uncaught Exception Handler agar aplikasi tetap crash secara normal setelah log tercatat.
 * ==========================================
 */
package com.alquran.pro;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.os.Build;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import org.json.JSONObject;

public class CrashReporter implements Thread.UncaughtExceptionHandler {

    private final Thread.UncaughtExceptionHandler defaultHandler;
    private final Context context;
    private final String endpointUrl;

    private CrashReporter(Context context, String endpointUrl) {
        this.defaultHandler = Thread.getDefaultUncaughtExceptionHandler();
        this.context = context.getApplicationContext();
        this.endpointUrl = endpointUrl;
    }

    public static void init(Context context, String firebaseDatabaseUrl) {
        Thread.setDefaultUncaughtExceptionHandler(new CrashReporter(context, firebaseDatabaseUrl));
    }

    @Override
    public void uncaughtException(Thread thread, Throwable throwable) {
        try {
            StringWriter stackTrace = new StringWriter();
            throwable.printStackTrace(new PrintWriter(stackTrace));
            
            final String logPayload = createLogPayload(throwable.getMessage(), stackTrace.toString());
            
            Thread sendThread = new Thread(new Runnable() {
                @Override
                public void run() {
                    sendReportToServer(logPayload);
                }
            });
            
            sendThread.start();
            // Memaksa thread utama menunggu maksimal 4 detik agar data terkirim sebelum proses mati
            sendThread.join(4000);
            
        } catch (Exception ignored) {
            // Fail-safe jika proses tracking log gagal, aplikasi harus tetap crash
        }

        // Kembalikan alur ke sistem Android agar crash ditangani seperti biasa
        if (defaultHandler != null) {
            defaultHandler.uncaughtException(thread, throwable);
        } else {
            System.exit(2);
        }
    }

    private String createLogPayload(String errorMessage, String stackTrace) {
        try {
            JSONObject payload = new JSONObject();
            
            String appVersion = "Unknown";
            try {
                PackageInfo pInfo = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
                appVersion = pInfo.versionName;
            } catch (Exception ignored) {}

            payload.put("timestamp", System.currentTimeMillis());
            payload.put("app_version", appVersion);
            payload.put("os_version", Build.VERSION.RELEASE);
            payload.put("sdk_int", Build.VERSION.SDK_INT);
            payload.put("device_brand", Build.BRAND);
            payload.put("device_model", Build.MODEL);
            payload.put("error_message", errorMessage != null ? errorMessage : "No error message");
            payload.put("stack_trace", stackTrace);

            return payload.toString();
        } catch (Exception e) {
            return "{}";
        }
    }

    private void sendReportToServer(String jsonPayload) {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(endpointUrl);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            conn.setDoOutput(true);
            conn.setConnectTimeout(3000);
            conn.setReadTimeout(3000);

            OutputStream os = conn.getOutputStream();
            os.write(jsonPayload.getBytes("UTF-8"));
            os.flush();
            os.close();

            // Membaca response code wajib dilakukan agar data benar-benar terdorong keluar pipa network
            int responseCode = conn.getResponseCode();
            
        } catch (Exception ignored) {
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }
}
