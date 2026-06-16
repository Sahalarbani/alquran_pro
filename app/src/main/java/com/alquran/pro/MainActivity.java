package com.alquran.pro;

import android.animation.*;
import android.app.*;
import android.content.*;
import android.content.res.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.media.*;
import android.net.*;
import android.os.*;
import android.text.*;
import android.text.style.*;
import android.util.*;
import android.view.*;
import android.view.View.*;
import android.view.animation.*;
import android.webkit.*;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.*;
import androidx.annotation.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import com.alquran.pro.databinding.*;
import java.io.*;
import java.text.*;
import java.util.*;
import java.util.regex.*;
import org.json.*;
/*
 * ==========================================
 * PROJECT: Al-Qur'an Pro
 * FILE: MainActivity Event Im
 Menambahkan import untuk native dialog volume azan.
 * - Menjaga import lama untuk WebView, downloader, alarm, file offline, dan update APK.
 * ==========================================
 */

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.app.NotificationManager;
import android.app.NotificationChannel;
import androidx.core.app.NotificationCompat;
import android.media.MediaPlayer;
import java.util.Calendar;
import android.app.DownloadManager;
import android.net.Uri;
import android.content.BroadcastReceiver;
import android.content.IntentFilter;
import java.io.File;
import androidx.core.content.FileProvider;
import android.content.pm.PackageInfo;


import java.io.BufferedReader;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.Toast;

public class MainActivity extends AppCompatActivity {
	
	private MainBinding binding;
	
	@Override
	protected void onCreate(Bundle _savedInstanceState) {
		super.onCreate(_savedInstanceState);
		binding = MainBinding.inflate(getLayoutInflater());
		setContentView(binding.getRoot());
		initialize(_savedInstanceState);
		initializeLogic();
	}
	
	private void initialize(Bundle _savedInstanceState) {
		
		binding.webview1.setWebViewClient(new WebViewClient() {
			@Override
			public void onPageStarted(WebView _param1, String _param2, Bitmap _param3) {
				final String _url = _param2;
				
				super.onPageStarted(_param1, _param2, _param3);
			}
			
			@Override
			public void onPageFinished(WebView _param1, String _param2) {
				final String _url = _param2;
				
				super.onPageFinished(_param1, _param2);
			}
		});
	}
	
	private void initializeLogic() {
		// Menjalankan modul inspeksi hardware dan menampilkan dialog edukasi jika vendor terdeteksi agresif
		com.alquran.pro.AutostartRedirector.checkAndShowWhitelistDialog(MainActivity.this);
		
		CrashReporter.init(this, "https://alquran-pro-3c768-default-rtdb.asia-southeast1.firebasedatabase.app/logs.json");
		
		/*
 * ==========================================
 * VERSION: 1.3.0
 * DATE: 30 Mei 2026
 * CHANGELOG:
 * + Refactoring total untuk mengatasi 100 syntax errors akibat hard-wrap line breaks.
 * + Penyambungan kembali literal string HTML pada fallback offline UI.
 * + Penerapan strict monochrome (Hitam murni dan Putih murni) pada offline UI, mengeliminasi total warna abu-abu, biru, dan hijau.
 * + Restorasi pemanggilan fungsi loadUrl yang terpotong di akhir blok.
 * ==========================================
 */
		
		// Izin Notifikasi Android 13+
		if (android.os.Build.VERSION.SDK_INT >= 33) {
			if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
				requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 101);
			}
		}
		
		// Izin Alarm Presisi Android 12+
		if (android.os.Build.VERSION.SDK_INT >= 31) {
			android.app.AlarmManager alarmManager = (android.app.AlarmManager) getSystemService(android.content.Context.ALARM_SERVICE);
			if (!alarmManager.canScheduleExactAlarms()) {
				android.content.Intent intent = new android.content.Intent(android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
				intent.setData(android.net.Uri.parse("package:" + getPackageName()));
				startActivity(intent);
			}
		}
		
		// Setting WebView dulu
		binding.webview1.getSettings().setJavaScriptEnabled(true);
		binding.webview1.getSettings().setDomStorageEnabled(true);
		binding.webview1.getSettings().setAllowFileAccess(true);
		binding.webview1.getSettings().setMediaPlaybackRequiresUserGesture(false);
		binding.webview1.getSettings().setCacheMode(android.webkit.WebSettings.LOAD_DEFAULT);
		setDefaultAdzanVolumeIfEmpty();
		enableNativeAdzanVolumeLongPress();
		showAdzanVolumeDialogOnceAfterInstall();
		// WebViewClient offline fallback
		binding.webview1.setWebViewClient(new android.webkit.WebViewClient() {
			private void showOfflinePage(android.webkit.WebView view) {
				String offlineUi = "<html><head><meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">" +
				"<style>body{background:#000000;color:#FFFFFF;font-family:-apple-system,sans-serif;display:flex;flex-direction:column;align-items:center;justify-content:center;height:100vh;margin:0;text-align:center;padding:20px;}.btn{background:#FFFFFF;color:#000000;border:0;padding:14px 30px;border-radius:12px;font-weight:bold;font-size:16px;width:100%;max-width:300px;transition:all 0.2s ease;}.btn:active{transform:scale(0.95);opacity:0.8;}</style>" +
				"</head><body><h2>Koneksi Terputus</h2><p style=\"opacity:0.9;font-size:15px;line-height:1.5;\">Aplikasi gagal memuat data. Pastikan koneksi aktif, atau buka data yang sudah disimpan offline.</p>" +
				"<button class=\"btn\" onclick=\"location.href='https://sahalarbani.github.io/yasin/'\">Coba Lagi</button></body></html>";
				
				view.loadDataWithBaseURL("https://sahalarbani.github.io/yasin/", offlineUi, "text/html", "UTF-8", null);
			}
			
			@Override
			public void onReceivedError(android.webkit.WebView view, int errorCode, String description, String failingUrl) {
				showOfflinePage(view);
			}
			
			@Override
			public void onReceivedError(android.webkit.WebView view, android.webkit.WebResourceRequest request, android.webkit.WebResourceError error) {
				if (request.isForMainFrame()) {
					showOfflinePage(view);
				}
			}
		});
		
		// Bridge HARUS sebelum loadUrl
		binding.webview1.addJavascriptInterface(new Object() {
			
			@android.webkit.JavascriptInterface
			public void vibrateDevice() {
				android.os.Vibrator v = (android.os.Vibrator) getSystemService(android.content.Context.VIBRATOR_SERVICE);
				if (v != null) {
					if (android.os.Build.VERSION.SDK_INT >= 26) {
						v.vibrate(android.os.VibrationEffect.createOneShot(50, android.os.VibrationEffect.DEFAULT_AMPLITUDE));
					} else {
						v.vibrate(50);
					}
				}
			}
			
			@android.webkit.JavascriptInterface
			public void vibrateTargetReached() {
				android.os.Vibrator v = (android.os.Vibrator) getSystemService(android.content.Context.VIBRATOR_SERVICE);
				if (v != null) {
					long[] pattern = {0, 100, 50, 300};
					if (android.os.Build.VERSION.SDK_INT >= 26) {
						v.vibrate(android.os.VibrationEffect.createWaveform(pattern, -1));
					} else {
						v.vibrate(pattern, -1);
					}
				}
			}
			
			@android.webkit.JavascriptInterface
			public void setTasbihMode(boolean status) {
				isTasbihMode = status;
			}
			
			@android.webkit.JavascriptInterface
			public void setAdzanAlarm(String sholatName, int hour, int minute) {
				try {
					android.app.AlarmManager alarmManager = (android.app.AlarmManager) getSystemService(android.content.Context.ALARM_SERVICE);
					android.content.Intent intent = new android.content.Intent(MainActivity.this, AdzanReceiver.class);
					intent.putExtra("sholatName", sholatName);
					
					int requestCode = sholatName.hashCode();
					android.app.PendingIntent pendingIntent = android.app.PendingIntent.getBroadcast(
					MainActivity.this,
					requestCode,
					intent,
					android.app.PendingIntent.FLAG_UPDATE_CURRENT | android.app.PendingIntent.FLAG_IMMUTABLE
					);
					
					java.util.Calendar calendar = java.util.Calendar.getInstance();
					calendar.setTimeInMillis(System.currentTimeMillis());
					calendar.set(java.util.Calendar.HOUR_OF_DAY, hour);
					calendar.set(java.util.Calendar.MINUTE, minute);
					calendar.set(java.util.Calendar.SECOND, 0);
					
					if (calendar.getTimeInMillis() <= System.currentTimeMillis()) {
						calendar.add(java.util.Calendar.DAY_OF_MONTH, 1);
					}
					
					if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
						alarmManager.setExactAndAllowWhileIdle(android.app.AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
					} else {
						alarmManager.setExact(android.app.AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
					}
				} catch (Exception e) {}
			}
			
			@android.webkit.JavascriptInterface
			public int getNativeVersionCode() {
				try {
					android.content.pm.PackageInfo pInfo = getPackageManager().getPackageInfo(getPackageName(), 0);
					return pInfo.versionCode;
				} catch (Exception e) {
					return 0;
				}
			}
			
			@android.webkit.JavascriptInterface
			public void triggerUpdate(final String url, final int targetVersion) {
				runOnUiThread(new Runnable() {
					@Override
					public void run() {
						checkAndDownloadApk(url, targetVersion);
					}
				});
			}
			
			@android.webkit.JavascriptInterface
			public void startMurottalService() {
				android.content.Intent serviceIntent = new android.content.Intent(MainActivity.this, AudioService.class);
				if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
					startForegroundService(serviceIntent);
				} else {
					startService(serviceIntent);
				}
			}
			
			@android.webkit.JavascriptInterface
			public void stopMurottalService() {
				android.content.Intent serviceIntent = new android.content.Intent(MainActivity.this, AudioService.class);
				stopService(serviceIntent);
			}
			
			@android.webkit.JavascriptInterface
			public boolean checkOfflineData(String fileName) {
				java.io.File file = new java.io.File(getFilesDir(), fileName);
				return file.exists() && file.length() > 0;
			}
			
			@android.webkit.JavascriptInterface
			public void downloadDataInBackground(final String apiUrl, final String fileName) {
				new Thread(new Runnable() {
					@Override
					public void run() {
						java.net.HttpURLConnection connection = null;
						try {
							java.net.URL url = new java.net.URL(apiUrl);
							connection = (java.net.HttpURLConnection) url.openConnection();
							connection.setRequestMethod("GET");
							connection.setConnectTimeout(15000);
							connection.setReadTimeout(15000);
							
							int responseCode = connection.getResponseCode();
							
							if (responseCode == java.net.HttpURLConnection.HTTP_OK) {
								java.io.InputStream inputStream = connection.getInputStream();
								java.io.File outputFile = new java.io.File(getFilesDir(), fileName);
								java.io.File tempFile = new java.io.File(getFilesDir(), fileName + ".tmp");
								java.io.FileOutputStream outputStream = new java.io.FileOutputStream(tempFile);
								
								byte[] buffer = new byte[4096];
								int bytesRead;
								
								while ((bytesRead = inputStream.read(buffer)) != -1) {
									outputStream.write(buffer, 0, bytesRead);
								}
								
								outputStream.flush();
								outputStream.close();
								inputStream.close();
								
								if (outputFile.exists()) {
									outputFile.delete();
								}
								tempFile.renameTo(outputFile);
								
								runOnUiThread(new Runnable() {
									@Override
									public void run() {
										binding.webview1.evaluateJavascript("window.onDownloadSuccess(" + org.json.JSONObject.quote(fileName) + ");", null);
									}
								});
							} else {
								throw new Exception("HTTP " + responseCode);
							}
							
						} catch (Exception e) {
							runOnUiThread(new Runnable() {
								@Override
								public void run() {
									binding.webview1.evaluateJavascript("window.onDownloadError(" + org.json.JSONObject.quote(fileName) + ");", null);
								}
							});
						} finally {
							if (connection != null) {
								connection.disconnect();
							}
						}
					}
				}).start();
			}
			
			@android.webkit.JavascriptInterface
			public String readOfflineData(String fileName) {
				java.io.File file = new java.io.File(getFilesDir(), fileName);
				
				if (!file.exists() || file.length() <= 0) {
					return null;
				}
				
				StringBuilder stringBuilder = new StringBuilder();
				
				try {
					java.io.FileInputStream fis = new java.io.FileInputStream(file);
					java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.InputStreamReader(fis, "UTF-8"));
					
					String line;
					while ((line = reader.readLine()) != null) {
						stringBuilder.append(line);
					}
					
					reader.close();
					fis.close();
					
					return stringBuilder.toString();
				} catch (Exception e) {
					return null;
				}
			}
			
		}, "AndroidBridge");
		
		// Load URL terakhir (Direstorasi dari potongan error lu)
		binding.webview1.loadUrl("https://sahalarbani.github.io/yasin/");
		
	}
	
	
	@Override
	public void onBackPressed() {
		/*
 * VERSION: 1.1.0
 * DATE: 2026-05-30
 * CHANGELOG:
 * - Migrated UI component referencing from legacy view IDs to View Binding.
 * - Implemented null-safety and type-safety standards for production architecture.
 * - Maintained View Tag allocation for isolated Double-Tap-to-Exit state management.
 * - Optimized event routing for WebView history handling.
 */
		
		if (binding.webview1.canGoBack()) {
			// Jika webview memiliki history halaman sebelumnya, mundurkan halaman web
			binding.webview1.goBack();
		} else {
			// Jika sudah di halaman utama web, jalankan logika Double Tap to Exit
			long currentTime = System.currentTimeMillis();
			long lastPressedTime = 0L;
			
			// Ambil timestamp dari Tag webview via binding jika sudah pernah ditekan sebelumnya
			if (binding.webview1.getTag() != null) {
				lastPressedTime = (Long) binding.webview1.getTag();
			}
			
			// Proteksi interaksi: Jika jeda tekan kurang dari 2000 milidetik (2 detik)
			if (currentTime - lastPressedTime < 2000) {
				// Hancurkan activity dan keluar dari aplikasi secara aman
				finish();
			} else {
				// Simpan waktu penekanan saat ini ke dalam Tag webview untuk pengecekan berikutnya
				binding.webview1.setTag(currentTime);
				
				// Berikan feedback instan ke user menggunakan sistem Toast bawaan context
				Toast.makeText(getApplicationContext(), "Tekan sekali lagi untuk keluar", Toast.LENGTH_SHORT).show();
			}
		}
		
	}
	public void _volumeHack() {
	}
	
	// Deklarasi variabel global untuk melacak mode aplikasi
	private boolean isTasbihMode = false;
	
	@Override
	public boolean onKeyDown(int keyCode, android.view.KeyEvent event) {
		// Logika Cerdas: Cek apakah user sedang di tab Tasbih
		if (isTasbihMode) {
			if (keyCode == android.view.KeyEvent.KEYCODE_VOLUME_DOWN || keyCode == android.view.KeyEvent.KEYCODE_VOLUME_UP) {
				// Tembak perintah ke fungsi global di index.html utama Al-Qur'an
				binding.webview1.evaluateJavascript("triggerTasbihIncrement();", null);
				return true; // Tahan tombol fisik agar volume HP tidak berubah
			}
		}
		// Jika bukan di mode tasbih, kembalikan fungsi tombol volume ke normal
		return super.onKeyDown(keyCode, event);
	}
	
	private void dummyInject() {
		
	}
	
	
	public void _injectClass() {
		/*
 * ==========================================
 * PROJECT: Al-Qur'an Pro
 * FILE: MainActivity Moreblock injectClass
 * VERSION: 2.0.0
 * DATE: 2026-06-04
 *
 * CHANGELOG:
 * - Menambahkan native dialog pengaturan volume azan tanpa perlu edit web.
 * - Volume azan disimpan ke SharedPreferences AlquranProSettings/adzan_volume_percent.
 * - Range volume dikunci 30% sampai 100%.
 * - Menambahkan helper dpToPxNative untuk UI dialog.
 * - Mempertahankan fungsi update APK lama.
 * ==========================================
 */
		
	} // [JANGAN DIHAPUS] Menutup fungsi moreblock agar kode di bawah masuk level class MainActivity
	
	private String targetApkName = "update.apk";
	
	private static final String PREFS_NAME_NATIVE = "AlquranProSettings";
	private static final String PREF_ADZAN_VOLUME_PERCENT_NATIVE = "adzan_volume_percent";
	private static final String PREF_ADZAN_VOLUME_DIALOG_SHOWN_NATIVE = "adzan_volume_dialog_shown_v2";
	
	private int dpToPxNative(int dp) {
		float density = getResources().getDisplayMetrics().density;
		return Math.round(dp * density);
	}
	
	private int normalizeAdzanVolumePercent(int percent) {
		if (percent < 30) return 30;
		if (percent > 100) return 100;
		return percent;
	}
	
	private void setDefaultAdzanVolumeIfEmpty() {
		android.content.SharedPreferences prefs = getSharedPreferences(PREFS_NAME_NATIVE, android.content.Context.MODE_PRIVATE);
		
		if (!prefs.contains(PREF_ADZAN_VOLUME_PERCENT_NATIVE)) {
			prefs.edit()
			.putInt(PREF_ADZAN_VOLUME_PERCENT_NATIVE, 70)
			.apply();
		}
	}
	
	private void showAdzanVolumeDialog() {
		try {
			final android.content.SharedPreferences prefs =
			getSharedPreferences(PREFS_NAME_NATIVE, android.content.Context.MODE_PRIVATE);
			
			int savedVolume = prefs.getInt(PREF_ADZAN_VOLUME_PERCENT_NATIVE, 70);
			savedVolume = normalizeAdzanVolumePercent(savedVolume);
			
			final android.app.Dialog dialog = new android.app.Dialog(MainActivity.this);
			dialog.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
			
			android.widget.LinearLayout root = new android.widget.LinearLayout(MainActivity.this);
			root.setOrientation(android.widget.LinearLayout.VERTICAL);
			root.setPadding(
			dpToPxNative(24),
			dpToPxNative(24),
			dpToPxNative(24),
			dpToPxNative(20)
			);
			
			android.graphics.drawable.GradientDrawable rootBg = new android.graphics.drawable.GradientDrawable();
			rootBg.setColor(android.graphics.Color.parseColor("#0B0F14"));
			rootBg.setCornerRadius(dpToPxNative(22));
			root.setBackground(rootBg);
			
			android.widget.TextView title = new android.widget.TextView(MainActivity.this);
			title.setText("Volume Azan Otomatis");
			title.setTextColor(android.graphics.Color.WHITE);
			title.setTextSize(20);
			title.setTypeface(null, android.graphics.Typeface.BOLD);
			title.setGravity(android.view.Gravity.CENTER);
			
			android.widget.TextView subtitle = new android.widget.TextView(MainActivity.this);
			subtitle.setText("APK akan menaikkan volume alarm minimal 30% saat azan berjalan, lalu mengembalikannya setelah selesai.");
			subtitle.setTextColor(android.graphics.Color.parseColor("#D7DEE8"));
			subtitle.setTextSize(14);
			subtitle.setGravity(android.view.Gravity.CENTER);
			subtitle.setPadding(0, dpToPxNative(12), 0, dpToPxNative(20));
			
			final android.widget.TextView valueText = new android.widget.TextView(MainActivity.this);
			valueText.setText(savedVolume + "%");
			valueText.setTextColor(android.graphics.Color.WHITE);
			valueText.setTextSize(34);
			valueText.setTypeface(null, android.graphics.Typeface.BOLD);
			valueText.setGravity(android.view.Gravity.CENTER);
			valueText.setPadding(0, 0, 0, dpToPxNative(14));
			
			final android.widget.SeekBar seekBar = new android.widget.SeekBar(MainActivity.this);
			seekBar.setMax(70);
			seekBar.setProgress(savedVolume - 30);
			
			android.widget.LinearLayout labelRow = new android.widget.LinearLayout(MainActivity.this);
			labelRow.setOrientation(android.widget.LinearLayout.HORIZONTAL);
			labelRow.setPadding(0, dpToPxNative(8), 0, dpToPxNative(18));
			
			android.widget.TextView minText = new android.widget.TextView(MainActivity.this);
			minText.setText("30%");
			minText.setTextColor(android.graphics.Color.parseColor("#D7DEE8"));
			minText.setTextSize(13);
			
			android.widget.TextView maxText = new android.widget.TextView(MainActivity.this);
			maxText.setText("100%");
			maxText.setTextColor(android.graphics.Color.parseColor("#D7DEE8"));
			maxText.setTextSize(13);
			maxText.setGravity(android.view.Gravity.RIGHT);
			
			android.widget.LinearLayout.LayoutParams leftParam = new android.widget.LinearLayout.LayoutParams(
			0,
			android.widget.LinearLayout.LayoutParams.WRAP_CONTENT,
			1
			);
			
			android.widget.LinearLayout.LayoutParams rightParam = new android.widget.LinearLayout.LayoutParams(
			0,
			android.widget.LinearLayout.LayoutParams.WRAP_CONTENT,
			1
			);
			
			labelRow.addView(minText, leftParam);
			labelRow.addView(maxText, rightParam);
			
			android.widget.Button saveButton = new android.widget.Button(MainActivity.this);
			saveButton.setText("Simpan Volume");
			saveButton.setAllCaps(false);
			saveButton.setTextColor(android.graphics.Color.WHITE);
			saveButton.setTextSize(15);
			saveButton.setTypeface(null, android.graphics.Typeface.BOLD);
			
			android.graphics.drawable.GradientDrawable buttonBg = new android.graphics.drawable.GradientDrawable(
			android.graphics.drawable.GradientDrawable.Orientation.LEFT_RIGHT,
			new int[]{
				android.graphics.Color.parseColor("#E11D48"),
				android.graphics.Color.parseColor("#7C3AED")
			}
			);
			buttonBg.setCornerRadius(dpToPxNative(14));
			saveButton.setBackground(buttonBg);
			
			android.widget.LinearLayout.LayoutParams buttonParams = new android.widget.LinearLayout.LayoutParams(
			android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
			dpToPxNative(52)
			);
			buttonParams.setMargins(0, dpToPxNative(8), 0, 0);
			
			android.widget.TextView closeText = new android.widget.TextView(MainActivity.this);
			closeText.setText("Tutup");
			closeText.setTextColor(android.graphics.Color.parseColor("#D7DEE8"));
			closeText.setTextSize(14);
			closeText.setGravity(android.view.Gravity.CENTER);
			closeText.setPadding(0, dpToPxNative(18), 0, 0);
			
			root.addView(title);
			root.addView(subtitle);
			root.addView(valueText);
			root.addView(seekBar);
			root.addView(labelRow);
			root.addView(saveButton, buttonParams);
			root.addView(closeText);
			
			dialog.setContentView(root);
			dialog.setCancelable(true);
			
			android.view.Window window = dialog.getWindow();
			if (window != null) {
				window.setBackgroundDrawableResource(android.R.color.transparent);
			}
			
			seekBar.setOnSeekBarChangeListener(new android.widget.SeekBar.OnSeekBarChangeListener() {
				@Override
				public void onProgressChanged(android.widget.SeekBar seekBar, int progress, boolean fromUser) {
					int realValue = progress + 30;
					valueText.setText(realValue + "%");
				}
				
				@Override
				public void onStartTrackingTouch(android.widget.SeekBar seekBar) {}
				
				@Override
				public void onStopTrackingTouch(android.widget.SeekBar seekBar) {}
			});
			
			saveButton.setOnClickListener(new android.view.View.OnClickListener() {
				@Override
				public void onClick(android.view.View v) {
					int realValue = seekBar.getProgress() + 30;
					realValue = normalizeAdzanVolumePercent(realValue);
					
					prefs.edit()
					.putInt(PREF_ADZAN_VOLUME_PERCENT_NATIVE, realValue)
					.putBoolean(PREF_ADZAN_VOLUME_DIALOG_SHOWN_NATIVE, true)
					.apply();
					
					android.widget.Toast.makeText(
					getApplicationContext(),
					"Volume azan disimpan: " + realValue + "%",
					android.widget.Toast.LENGTH_SHORT
					).show();
					
					dialog.dismiss();
				}
			});
			
			closeText.setOnClickListener(new android.view.View.OnClickListener() {
				@Override
				public void onClick(android.view.View v) {
					prefs.edit()
					.putBoolean(PREF_ADZAN_VOLUME_DIALOG_SHOWN_NATIVE, true)
					.apply();
					
					dialog.dismiss();
				}
			});
			
			dialog.show();
			
			android.view.Window shownWindow = dialog.getWindow();
			if (shownWindow != null) {
				android.view.WindowManager.LayoutParams params = shownWindow.getAttributes();
				params.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.88f);
				shownWindow.setAttributes(params);
			}
			
		} catch (Exception e) {
			android.widget.Toast.makeText(
			getApplicationContext(),
			"Gagal membuka pengaturan volume azan",
			android.widget.Toast.LENGTH_SHORT
			).show();
		}
	}
	
	private void showAdzanVolumeDialogOnceAfterInstall() {
		try {
			setDefaultAdzanVolumeIfEmpty();
			
			android.content.SharedPreferences prefs =
			getSharedPreferences(PREFS_NAME_NATIVE, android.content.Context.MODE_PRIVATE);
			
			boolean shown = prefs.getBoolean(PREF_ADZAN_VOLUME_DIALOG_SHOWN_NATIVE, false);
			
			if (!shown) {
				showAdzanVolumeDialog();
			}
		} catch (Exception ignored) {}
	}
	
	private void enableNativeAdzanVolumeLongPress() {
		try {
			binding.webview1.setOnLongClickListener(new android.view.View.OnLongClickListener() {
				@Override
				public boolean onLongClick(android.view.View v) {
					showAdzanVolumeDialog();
					return true;
				}
			});
		} catch (Exception ignored) {}
	}
	
	private boolean isApkValid(java.io.File file) {
		try {
			android.content.pm.PackageInfo info = getPackageManager().getPackageArchiveInfo(file.getAbsolutePath(), 0);
			return info != null;
		} catch (Exception e) {
			return false;
		}
	}
	
	public void checkAndDownloadApk(final String urlString, final int targetVersion) {
		try {
			targetApkName = "AlQuran_v" + targetVersion + ".apk";
			final java.io.File file = new java.io.File(getExternalFilesDir(null), targetApkName);
			
			if (file.exists() && file.length() > 0) {
				if (isApkValid(file)) {
					android.widget.Toast.makeText(getApplicationContext(), "File valid ditemukan! Memulai Instalasi...", android.widget.Toast.LENGTH_SHORT).show();
					installApk(file);
					return;
				} else {
					file.delete();
				}
			} else {
				java.io.File dir = getExternalFilesDir(null);
				if (dir != null && dir.exists()) {
					java.io.File[] files = dir.listFiles();
					if (files != null) {
						for (java.io.File f : files) {
							if (f.getName().endsWith(".apk")) f.delete();
						}
					}
				}
			}
			
			android.widget.Toast.makeText(getApplicationContext(), "Memulai Download... Cek panel notifikasi lu!", android.widget.Toast.LENGTH_SHORT).show();
			
			new Thread(new Runnable() {
				@Override
				public void run() {
					final int NOTIF_ID = 888;
					final android.app.NotificationManager notifManager =
					(android.app.NotificationManager) getSystemService(android.content.Context.NOTIFICATION_SERVICE);
					
					final String channelId = "ota_update_channel";
					
					if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
						android.app.NotificationChannel channel = new android.app.NotificationChannel(
						channelId,
						"Pembaruan Aplikasi",
						android.app.NotificationManager.IMPORTANCE_LOW
						);
						
						if (notifManager != null) {
							notifManager.createNotificationChannel(channel);
						}
					}
					
					final androidx.core.app.NotificationCompat.Builder builder =
					new androidx.core.app.NotificationCompat.Builder(MainActivity.this, channelId)
					.setSmallIcon(android.R.drawable.stat_sys_download)
					.setContentTitle("Mengunduh Pembaruan Al-Qur'an Pro")
					.setContentText("Menghubungkan ke server...")
					.setOngoing(true)
					.setOnlyAlertOnce(true)
					.setProgress(100, 0, true);
					
					if (notifManager != null) {
						notifManager.notify(NOTIF_ID, builder.build());
					}
					
					java.net.HttpURLConnection connection = null;
					
					try {
						java.net.URL url = new java.net.URL(urlString.trim());
						connection = (java.net.HttpURLConnection) url.openConnection();
						connection.setRequestMethod("GET");
						connection.setInstanceFollowRedirects(true);
						connection.connect();
						
						int responseCode = connection.getResponseCode();
						
						if (responseCode == java.net.HttpURLConnection.HTTP_MOVED_PERM
						|| responseCode == java.net.HttpURLConnection.HTTP_MOVED_TEMP
						|| responseCode == 303) {
							String redirectUrl = connection.getHeaderField("Location");
							
							if (connection != null) {
								connection.disconnect();
							}
							
							url = new java.net.URL(redirectUrl);
							connection = (java.net.HttpURLConnection) url.openConnection();
							connection.setRequestMethod("GET");
							connection.connect();
						}
						
						int fileLength = connection.getContentLength();
						
						java.io.InputStream input = new java.io.BufferedInputStream(connection.getInputStream(), 8192);
						java.io.OutputStream output = new java.io.FileOutputStream(file);
						
						byte[] data = new byte[8192];
						long total = 0;
						int count;
						int lastProgress = -1;
						
						while ((count = input.read(data)) != -1) {
							total += count;
							
							if (fileLength > 0 && notifManager != null) {
								int progress = (int) (total * 100 / fileLength);
								
								if (progress > lastProgress) {
									builder.setProgress(100, progress, false);
									builder.setContentText("Mengunduh: " + progress + "%");
									notifManager.notify(NOTIF_ID, builder.build());
									lastProgress = progress;
								}
							}
							
							output.write(data, 0, count);
						}
						
						output.flush();
						output.close();
						input.close();
						
						if (notifManager != null) {
							notifManager.cancel(NOTIF_ID);
						}
						
						runOnUiThread(new Runnable() {
							@Override
							public void run() {
								if (isApkValid(file)) {
									android.widget.Toast.makeText(getApplicationContext(), "Download Selesai! Menyiapkan Instalasi...", android.widget.Toast.LENGTH_SHORT).show();
									installApk(file);
								} else {
									file.delete();
									android.widget.Toast.makeText(getApplicationContext(), "Error: Integritas APK gagal divalidasi. File otomatis dihapus, silakan coba lagi.", android.widget.Toast.LENGTH_LONG).show();
								}
							}
						});
						
					} catch (final Exception e) {
						if (notifManager != null) {
							notifManager.cancel(NOTIF_ID);
						}
						
						runOnUiThread(new Runnable() {
							@Override
							public void run() {
								android.widget.Toast.makeText(getApplicationContext(), "Koneksi Gagal: " + e.getMessage(), android.widget.Toast.LENGTH_LONG).show();
							}
						});
					} finally {
						if (connection != null) {
							try {
								connection.disconnect();
							} catch (Exception ignored) {}
						}
					}
				}
			}).start();
			
		} catch (Exception e) {
			android.widget.Toast.makeText(getApplicationContext(), "Error Inisiasi: " + e.getMessage(), android.widget.Toast.LENGTH_LONG).show();
		}
	}
	
	public void installApk(java.io.File file) {
		try {
			android.content.Intent intent = new android.content.Intent(android.content.Intent.ACTION_VIEW);
			android.net.Uri apkUri;
			
			if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
				intent.setFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION | android.content.Intent.FLAG_ACTIVITY_NEW_TASK);
				apkUri = androidx.core.content.FileProvider.getUriForFile(
				MainActivity.this,
				"com.alquran.pro.fileprovider",
				file
				);
			} else {
				intent.setFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK);
				apkUri = android.net.Uri.fromFile(file);
			}
			
			intent.setDataAndType(apkUri, "application/vnd.android.package-archive");
			startActivity(intent);
			
		} catch (Exception e) {
			android.widget.Toast.makeText(getApplicationContext(), "Error Install: " + e.getMessage(), android.widget.Toast.LENGTH_LONG).show();
		}
	}
	
	private void _dummyBuatSketchware() { // [JANGAN DIHAPUS] Membuka kembali fungsi agar compiler tidak error
	}
	
}