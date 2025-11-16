package com.my.karna;

import android.app.Service;
import android.content.Intent;
import android.os.Handler;
import android.os.IBinder;
import android.os.Vibrator;
import android.util.Log;
import android.widget.Toast;

public class MainService extends Service {

	String tag = "MainService";
	String result = "";
	Boolean running = false;
	public Thread th = null;

	@Override
	public void onCreate() {
		super.onCreate();
		// Toast.makeText(this, "Service created...", Toast.LENGTH_LONG).show();
		Log.i(tag, "Service created...");
	}

	@Override
	public void onStart(Intent intent, int startId) {
		super.onStart(intent, startId);

		Toast.makeText(this, "Service started...", Toast.LENGTH_LONG).show();
		Log.i(tag, "Service started...");
		running = true;

		final Handler toastHandler = new Handler();
		final Runnable toastRunnable = new Runnable() {
			public void run() {
				Toast.makeText(MainService.this, "Not Matched",
						Toast.LENGTH_LONG).show();
			}
		};

		final Handler toastHandler2 = new Handler();
		final Runnable toastRunnable2 = new Runnable() {
			public void run() {
				Toast.makeText(MainService.this, "Matched: alarm",
						Toast.LENGTH_LONG).show();
			}
		};

		final Handler toastHandler3 = new Handler();
		final Runnable toastRunnable3 = new Runnable() {
			public void run() {
				Toast.makeText(MainService.this, "Matched: cry",
						Toast.LENGTH_LONG).show();
			}
		};

		th = new Thread() {
			@Override
			public void run() {
				try {
					Log.i(tag, "Thread started..." + running);
					while (running) {
						AudioRecognizerWindow audioWindow = new AudioRecognizerWindow();
						//result = audioWindow.createWindow();
						if (result != "Not Matched") {
							// Toast.makeText(MainService.this,
							// "Mached :"+result, Toast.LENGTH_LONG).show();
							Vibrator v = (Vibrator) getSystemService(MainService.VIBRATOR_SERVICE);

							// Output yes if can vibrate, no otherwise
							if (v.hasVibrator()) {
								Log.v("Can Vibrate", "YES");
								if (result == "Alarm") {
									toastHandler2.post(toastRunnable2);
									v.vibrate(1200);
									long[] pattern = { 0, 200, 400, 100, 500,
											850 };
									v.vibrate(pattern, -1);
								} else if (result == "Cry") {
									toastHandler3.post(toastRunnable3);
									v.vibrate(3000);
									long[] pattern = { 0, 100, 500, 200, 500,
											400 };
									v.vibrate(pattern, -1);
								}
							} else {
								Log.v("Can Vibrate", "NO");
							}

							// running = false;
						} else {
							toastHandler.post(toastRunnable);
							// Toast.makeText(MainService.this, "Not mached",
							// Toast.LENGTH_LONG).show();
						}
						Log.i(tag, result);
					}
				} catch (Exception e) {
					Log.e(tag, e.toString());
				}
			}
		};
		th.start();

		// running = false;

	}

	@Override
	public void onDestroy() {
		try {
			th.stop();
			th.destroy();
		} catch (Exception e) {
		}

		running = false;
		super.onDestroy();
		Toast.makeText(this, "Service destroyed...", Toast.LENGTH_LONG).show();
	}

	@Override
	public IBinder onBind(Intent arg0) {
		// TODO Auto-generated method stub
		return null;
	}

}
