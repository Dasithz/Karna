package com.my.karna;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

import com.my.karna.R;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Environment;
import android.speech.RecognizerIntent;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.View.OnTouchListener;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Toast;
import android.widget.ToggleButton;

public class Speak extends Activity implements OnClickListener{

	private static final int REQUEST_CODE = 1234;
	private Button btnSoundMatch = null;
	
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		// TODO Auto-generated method stub
		super.onCreate(savedInstanceState);
		setContentView(R.layout.speak);
		initialize();
		
		final ImageButton speak = (ImageButton) findViewById(R.id.speak);
		speak.setOnTouchListener(new OnTouchListener() {

			@Override
			public boolean onTouch(View view, MotionEvent motion) {
				// TODO Auto-generated method stub

				if (view.getId() == R.id.speak
						&& motion.getAction() == MotionEvent.ACTION_DOWN) {
					speak.setColorFilter(Color.argb(155, 185, 185, 185));

				}

				else if (view.getId() == R.id.speak
						&& motion.getAction() == MotionEvent.ACTION_UP) {
					speak.setColorFilter(Color.argb(0, 185, 185, 185));
					startVoiceRecognitionActivity();

				}

				return false;

			}

		});

		PackageManager pm = getPackageManager();
		List<ResolveInfo> activitys = pm.queryIntentActivities(new Intent(
				RecognizerIntent.ACTION_RECOGNIZE_SPEECH), 0);

		if (activitys.size() == 0) {
			speak.setEnabled(false);
			Toast.makeText(getBaseContext(), "Recognizer is not precent",
					Toast.LENGTH_LONG).show();

		}

		/*final ToggleButton serviceBtn = (ToggleButton) findViewById(R.id.toggleButtonService);

		serviceBtn.setOnClickListener(new OnClickListener() {

			@Override
			public void onClick(View v) {
				if (serviceBtn.isChecked()) {
					// bindService( i, null, Context.BIND_AUTO_CREATE);
					startService(new Intent(Speak.this, MainService.class));
				} else {
					// Stop service
					stopService(new Intent(Speak.this, MainService.class));
				}

			}
		});*/

	}

	private void initialize() {
		btnSoundMatch = (Button)findViewById(R.id.btnSoundMatch);
		btnSoundMatch.setOnClickListener(this);
	}

	@Override
	public void onClick(View v) {
		switch (v.getId()) {
		case R.id.btnSoundMatch:
			startActivity(new Intent(Speak.this, SoundMatchActivity.class));
			break;

		default:
			break;
		}
	}
	
	private void startVoiceRecognitionActivity() {
		// TODO Auto-generated method stub

		Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
		intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
				RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
		intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Tell your word");
		// intent.putExtra("reqCode", REQUEST_CODE);
		startActivityForResult(intent, REQUEST_CODE);
		// startActivity(new Intent(Speak.this,resultview.class));
		// Intent intentToresult = new Intent(Speak.this,resultview.class);
		// intentToresult.putExtra("reqCode", REQUEST_CODE);
		// startActivity(intentToresult);
		// startActivity(intenttonext);

	}

	protected void onActivityResult(int requestCode, int resultCode, Intent data) {
		if (requestCode == REQUEST_CODE && resultCode == RESULT_OK) {

			ArrayList<String> matches = data
					.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
			// wordlist.setAdapter(new ArrayAdapter<String>(this,
			// android.R.layout.simple_list_item_1, matches));

			if (matches.size() <= 1) {				
				Intent inten = new Intent(Speak.this, AnimationActivity.class);
				String selectval = matches.get(0).toString();
				inten.putExtra("selected", selectval);
				startActivity(inten);
			} else {
				Intent intenttonext = new Intent(Speak.this, resultview.class);
				intenttonext.putExtra("match", matches);
				startActivity(intenttonext);
			}
			Log.d("Speak", "First Item => " + matches.get(0));

			if (matches != null && checkExternalMedia()) {
				writeToSDFile(matches.get(0));
			}
		}

		super.onActivityResult(requestCode, resultCode, data);
	}

	/**
	 * Method to check whether external media available and writable. This is
	 * adapted from
	 * http://developer.android.com/guide/topics/data/data-storage.html
	 * #filesExternal
	 */

	private boolean checkExternalMedia() {
		boolean mExternalStorageAvailable = false;
		boolean mExternalStorageWriteable = false;
		String state = Environment.getExternalStorageState();

		if (Environment.MEDIA_MOUNTED.equals(state)) {
			// Can read and write the media
			mExternalStorageAvailable = mExternalStorageWriteable = true;
		} else if (Environment.MEDIA_MOUNTED_READ_ONLY.equals(state)) {
			// Can only read the media
			mExternalStorageAvailable = true;
			mExternalStorageWriteable = false;
		} else {
			// Can't read or write
			mExternalStorageAvailable = mExternalStorageWriteable = false;
		}
		Log.d("Speak", "\n\nExternal Media: readable="
				+ mExternalStorageAvailable + " writable="
				+ mExternalStorageWriteable);
		return mExternalStorageWriteable;
	}

	/**
	 * Method to write ascii text characters to file on SD card. Note that you
	 * must add a WRITE_EXTERNAL_STORAGE permission to the manifest file or this
	 * method will throw a FileNotFound Exception because you won't have write
	 * permission.
	 */

	private void writeToSDFile(String word) {
		// Find the root of the external storage.
		// See http://developer.android.com/guide/topics/data/data-
		// storage.html#filesExternal

		File root = Environment.getExternalStorageDirectory();
		Log.d("Speak", "\nExternal file system root: " + root);

		// See
		// http://stackoverflow.com/questions/3551821/android-write-to-sd-card-folder
		File dir = new File(root.getAbsolutePath() + "/Karna");
		dir.mkdirs();
		File file = new File(dir, "myData.txt");
		try {
			FileOutputStream f = new FileOutputStream(file);
			PrintWriter pw = new PrintWriter(f);
			pw.println(word);
			pw.flush();
			pw.close();
			f.close();
		} catch (FileNotFoundException e) {
			e.printStackTrace();
			Log.d("Speak",
					"******* File not found. Did you"
							+ " add a WRITE_EXTERNAL_STORAGE permission to the manifest?");
		} catch (IOException e) {
			e.printStackTrace();
		}
		Log.d("Speak", "\n\nFile written to " + file);
	}
}