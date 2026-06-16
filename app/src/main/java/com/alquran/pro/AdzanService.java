/*
 * ==========================================
 * PROJECT: Al-Qur'an Pro
 * FILE: AdzanService.java
 * VERSION: 2.0.0
 * DATE: 2026-06-04
 *
 * CHANGELOG:
 * - Rebuild total service pemutar azan agar lebih stabil untuk Android 8 sampai versi terbaru.
 * - Menambahkan sistem Native Adzan Volume Guard.
 * - Volume alarm otomatis dinaikkan minimal 30% saat azan berjalan.
 * - Default volume azan native diset 70%.
 * - User dapat mengatur volume azan 30% sampai 100% via SharedPreferences native.
 * - Volume alarm lama dikembalikan setelah azan selesai, kecuali user mengubah volume manual saat azan berjalan.
 * - Menambahkan fallback audio: jika azan_subuh hilang, Subuh memakai azan_lainnya agar tidak silent.
 * - Menggunakan AudioAttributes USAGE_ALARM.
 * - Menggunakan MediaPlayer wake mode PARTIAL_WAKE_LOCK.
 * - Menggunakan Notification Channel khusus azan versi baru agar tidak bentrok dengan channel lama.
 * - Menambahkan tombol Berhenti pada notifikasi foreground service.
 * ==========================================
 */

package com.alquran.pro;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.AssetFileDescriptor;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.IBinder;
import android.os.PowerManager;

public class AdzanService extends Service {

    public static final String ACTION_STOP_ADZAN = "com.alquran.pro.ACTION_STOP_ADZAN";

    private static final String CHANNEL_ID = "adzan_alarm_channel_v2";
    private static final String CHANNEL_NAME = "Azan Otomatis";
    private static final int NOTIFICATION_ID = 2001;

    private static final int FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK = 2;

    private static final String PREFS_NAME = "AlquranProSettings";
    private static final String PREF_ADZAN_VOLUME_PERCENT = "adzan_volume_percent";

    private static final int DEFAULT_ADZAN_VOLUME_PERCENT = 70;
    private static final int MIN_ADZAN_VOLUME_PERCENT = 30;
    private static final int MAX_ADZAN_VOLUME_PERCENT = 100;

    private MediaPlayer player;
    private AudioManager audioManager;
    private AudioFocusRequest focusRequest;

    private int oldAlarmVolume = -1;
    private int targetAlarmVolume = -1;
    private boolean shouldRestoreVolume = false;

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && ACTION_STOP_ADZAN.equals(intent.getAction())) {
            stopPlayerAndRestoreVolume();
            stopSelf();
            return START_NOT_STICKY;
        }

        String sholatName = "Sholat";
        if (intent != null && intent.getStringExtra("sholatName") != null) {
            sholatName = intent.getStringExtra("sholatName");
        }

        createNotificationChannel();

        Notification notification = buildNotification(sholatName);

        try {
            if (Build.VERSION.SDK_INT >= 29) {
                startForeground(
                        NOTIFICATION_ID,
                        notification,
                        FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
                );
            } else {
                startForeground(NOTIFICATION_ID, notification);
            }
        } catch (Exception e) {
            stopSelf();
            return START_NOT_STICKY;
        }

        stopPlayerOnly();

        int audioRes = getAdzanRawId(sholatName);

        if (audioRes == 0) {
            stopSelf();
            return START_NOT_STICKY;
        }

        playAdzan(audioRes);

        return START_NOT_STICKY;
    }

    private Notification buildNotification(String sholatName) {
        Intent stopIntent = new Intent(this, AdzanService.class);
        stopIntent.setAction(ACTION_STOP_ADZAN);

        int pendingFlags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 23) {
            pendingFlags |= PendingIntent.FLAG_IMMUTABLE;
        }

        PendingIntent stopPendingIntent = PendingIntent.getService(
                this,
                5001,
                stopIntent,
                pendingFlags
        );

        Notification.Builder builder;

        if (Build.VERSION.SDK_INT >= 26) {
            builder = new Notification.Builder(this, CHANNEL_ID);
        } else {
            builder = new Notification.Builder(this);
        }

        builder.setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentTitle("Waktu Sholat " + safeUpper(sholatName))
                .setContentText("Azan sedang dikumandangkan.")
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setCategory(Notification.CATEGORY_ALARM)
                .setPriority(Notification.PRIORITY_HIGH)
                .setSound(null)
                .addAction(
                        android.R.drawable.ic_menu_close_clear_cancel,
                        "Berhenti",
                        stopPendingIntent
                );

        return builder.build();
    }

    private String safeUpper(String value) {
        if (value == null || value.trim().length() == 0) {
            return "SHOLAT";
        }

        try {
            return value.toUpperCase();
        } catch (Exception e) {
            return value;
        }
    }

    private int getAdzanRawId(String sholatName) {
        String name = sholatName == null ? "" : sholatName.toLowerCase().trim();

        boolean isSubuh = name.contains("subuh")
                || name.contains("shubuh")
                || name.contains("fajr");

        String rawName = isSubuh ? "azan_subuh" : "azan_lainnya";

        int audioRes = getResources().getIdentifier(
                rawName,
                "raw",
                getPackageName()
        );

        if (audioRes == 0 && isSubuh) {
            audioRes = getResources().getIdentifier(
                    "azan_lainnya",
                    "raw",
                    getPackageName()
            );
        }

        return audioRes;
    }

    private void playAdzan(int audioRes) {
        AssetFileDescriptor afd = null;

        try {
            audioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);

            prepareAlarmVolume();
            requestAudioFocus();

            player = new MediaPlayer();
            player.setWakeMode(getApplicationContext(), PowerManager.PARTIAL_WAKE_LOCK);

            AudioAttributes attributes = new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build();

            player.setAudioAttributes(attributes);

            afd = getResources().openRawResourceFd(audioRes);

            if (afd == null) {
                stopPlayerAndRestoreVolume();
                stopSelf();
                return;
            }

            player.setDataSource(
                    afd.getFileDescriptor(),
                    afd.getStartOffset(),
                    afd.getLength()
            );

            player.setVolume(1.0f, 1.0f);
            player.prepare();

            player.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                @Override
                public void onCompletion(MediaPlayer mp) {
                    stopPlayerAndRestoreVolume();
                    stopSelf();
                }
            });

            player.setOnErrorListener(new MediaPlayer.OnErrorListener() {
                @Override
                public boolean onError(MediaPlayer mp, int what, int extra) {
                    stopPlayerAndRestoreVolume();
                    stopSelf();
                    return true;
                }
            });

            player.start();

        } catch (Exception e) {
            stopPlayerAndRestoreVolume();
            stopSelf();
        } finally {
            if (afd != null) {
                try {
                    afd.close();
                } catch (Exception ignored) {}
            }
        }
    }

    private void prepareAlarmVolume() {
        if (audioManager == null) return;

        try {
            if (audioManager.isVolumeFixed()) {
                return;
            }

            int maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_ALARM);
            int currentVolume = audioManager.getStreamVolume(AudioManager.STREAM_ALARM);

            if (maxVolume <= 0) {
                return;
            }

            SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

            int userPercent = prefs.getInt(
                    PREF_ADZAN_VOLUME_PERCENT,
                    DEFAULT_ADZAN_VOLUME_PERCENT
            );

            if (userPercent < MIN_ADZAN_VOLUME_PERCENT) {
                userPercent = MIN_ADZAN_VOLUME_PERCENT;
            }

            if (userPercent > MAX_ADZAN_VOLUME_PERCENT) {
                userPercent = MAX_ADZAN_VOLUME_PERCENT;
            }

            int minVolume = (int) Math.ceil(maxVolume * (MIN_ADZAN_VOLUME_PERCENT / 100.0f));
            int targetVolume = (int) Math.ceil(maxVolume * (userPercent / 100.0f));

            if (minVolume < 1) minVolume = 1;
            if (targetVolume < minVolume) targetVolume = minVolume;
            if (targetVolume > maxVolume) targetVolume = maxVolume;

            oldAlarmVolume = currentVolume;
            targetAlarmVolume = targetVolume;

            if (currentVolume < targetAlarmVolume) {
                audioManager.setStreamVolume(
                        AudioManager.STREAM_ALARM,
                        targetAlarmVolume,
                        0
                );

                shouldRestoreVolume = true;
            }

        } catch (Exception ignored) {}
    }

    private void requestAudioFocus() {
        if (audioManager == null) return;

        try {
            if (Build.VERSION.SDK_INT >= 26) {
                AudioAttributes attributes = new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build();

                focusRequest = new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
                        .setAudioAttributes(attributes)
                        .setAcceptsDelayedFocusGain(false)
                        .build();

                audioManager.requestAudioFocus(focusRequest);
            } else {
                audioManager.requestAudioFocus(
                        null,
                        AudioManager.STREAM_ALARM,
                        AudioManager.AUDIOFOCUS_GAIN_TRANSIENT
                );
            }
        } catch (Exception ignored) {}
    }

    private void abandonAudioFocus() {
        if (audioManager == null) return;

        try {
            if (Build.VERSION.SDK_INT >= 26 && focusRequest != null) {
                audioManager.abandonAudioFocusRequest(focusRequest);
            } else {
                audioManager.abandonAudioFocus(null);
            }
        } catch (Exception ignored) {}
    }

    private void stopPlayerOnly() {
        if (player != null) {
            try {
                if (player.isPlaying()) {
                    player.stop();
                }
            } catch (Exception ignored) {}

            try {
                player.release();
            } catch (Exception ignored) {}

            player = null;
        }
    }

    private void stopPlayerAndRestoreVolume() {
        stopPlayerOnly();
        abandonAudioFocus();

        if (audioManager != null && shouldRestoreVolume && oldAlarmVolume >= 0) {
            try {
                int currentVolume = audioManager.getStreamVolume(AudioManager.STREAM_ALARM);

                if (currentVolume == targetAlarmVolume) {
                    audioManager.setStreamVolume(
                            AudioManager.STREAM_ALARM,
                            oldAlarmVolume,
                            0
                    );
                }
            } catch (Exception ignored) {}
        }

        oldAlarmVolume = -1;
        targetAlarmVolume = -1;
        shouldRestoreVolume = false;

        try {
            stopForeground(true);
        } catch (Exception ignored) {}
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_HIGH
            );

            channel.setDescription("Notifikasi saat azan otomatis berjalan.");
            channel.setSound(null, null);
            channel.enableVibration(true);
            channel.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);

            NotificationManager manager =
                    (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);

            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    @Override
    public void onDestroy() {
        stopPlayerAndRestoreVolume();
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}