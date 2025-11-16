package com.my.karna;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.util.ArrayList;

import com.my.karna.R;

import android.app.Activity;
import android.app.Application;
import android.app.ProgressDialog;

import android.content.Intent;
import android.content.res.AssetManager;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;

public class FirstActivity extends Activity {

	protected boolean active = true;
	protected int splashTime = 1000;

	@Override
	public void onCreate(Bundle savedInstanceState) {
		// TODO Auto-generated method stub
		super.onCreate(savedInstanceState);
		setContentView(R.layout.first_page);

		try {
			DBManager DBman = new DBManager(this);
			DBman.createDataBase();
			DBman.openDataBase();
			DBman.readWordList();
			DBman.close();

			Thread splashthread = new Thread() {
				@Override
				public void run() {
					try {
						int waited = 0;
						while (active && (waited < splashTime)) {
							sleep(800);
							if (active) {
								waited += 200;
							}
						}
					} catch (InterruptedException e) {
						// TODO: handle exception
					} finally {
						finish();
						// onTaskFinished();
						startActivity(new Intent(FirstActivity.this,
								Speak.class));
					}
				}
			};
			splashthread.start();
		} catch (Exception e) {
			Log.v("error", "Cannot install Dictionary " + e.toString());
			finish();
		}

	}

}
