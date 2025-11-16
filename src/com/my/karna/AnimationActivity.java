package com.my.karna;

import java.util.ArrayList;

import com.my.karna.R;

import android.media.MediaPlayer;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Intent;
import android.util.Log;
import android.widget.MediaController;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.VideoView;

public class AnimationActivity extends Activity {

	int playClipNo = 0;
	int clips = 0;
	String sentence = "";

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_animation);

		Intent prevIntent = getIntent();

		// Get the selected line
		String selectedStr = prevIntent.getStringExtra("selected");
		Log.v("in :", selectedStr);
		Toast.makeText(getApplicationContext(), "You said:" + selectedStr,
				Toast.LENGTH_LONG).show();

		WordProcessor.processInputWords(selectedStr); // Filter words
		Log.v("in process: ", WordProcessor.selectedWordAarr.toString());

		try {
			// Filter words to show animation
			new ProcessWords().execute();
			TextView txtView = (TextView) findViewById(R.id.wordsView);

			for (String string : WordProcessor.selectedWordAarr) {
				sentence += string + " ";
			}

			txtView.setText(sentence.substring(0, sentence.length() - 1));
		} catch (NullPointerException ex) {
			Log.e("prog", "No matches Found");
		}

		VideoView vd = (VideoView) findViewById(R.id.videoView);
		vd.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {

			@Override
			public void onCompletion(MediaPlayer vmp) {
				TextView txtView = (TextView) findViewById(R.id.wordsView);
				playClipNo++;
				if (clips > playClipNo) {
					try {
						int vidResource = getResources()
								.getIdentifier(
										WordProcessor.filteredWordArray.get(
												playClipNo).toLowerCase(),
										"raw", getPackageName());
						if (vidResource == 0) {
							txtView.setText(sentence);
							Log.e("play",
									"No clip for:"
											+ WordProcessor.recognizedWordArray
													.get(playClipNo));
							Toast.makeText(
									getApplicationContext(),
									"No clipsfor:"
											+ WordProcessor.recognizedWordArray
													.get(playClipNo),
									Toast.LENGTH_SHORT).show();
							while (clips > playClipNo) {
								playClipNo++;
								vidResource = getResources().getIdentifier(
										WordProcessor.filteredWordArray.get(
												playClipNo).toLowerCase(),
										"raw", getPackageName());
								if (vidResource != 0) {
									break;
								} else {
									Toast.makeText(
											getApplicationContext(),
											"No clipsfor:"
													+ WordProcessor.recognizedWordArray
															.get(playClipNo),
											Toast.LENGTH_SHORT).show();
								}
							}
							if (vidResource != 0) {
								txtView.setText(sentence
										+ ":"
										+ WordProcessor.filteredWordArray
												.get(playClipNo));
								showVideo(vidResource);
							}
						} else {
							txtView.setText(sentence
									+ ":"
									+ WordProcessor.filteredWordArray
											.get(playClipNo));
							showVideo(vidResource);
							Log.v("play",
									"Clip for "
											+ WordProcessor.recognizedWordArray
													.get(playClipNo - 1)
											+ " played");
						}
					} catch (Exception e) {
						Log.e("play", e.toString());
					}
				} else {
					txtView.setText(sentence);
				}

			}
		});

		// Show animations
		/*
		 * ImageView im = (ImageView) findViewById(R.id.imageView1);
		 * 
		 * AnimationDrawable ad = new AnimationDrawable();
		 * 
		 * try { Drawable d = AnimationDrawable.createFromStream(
		 * assets.open("number1.FBX"), null); //
		 * android.graphics.drawable.AnimationDrawable.cre ad.addFrame(d, 500);
		 * } catch (Exception e) { //
		 * result.setText("Exception anime :"+e.toString()); }
		 * im.setBackgroundDrawable(ad); AnimationDrawable frameAnimation =
		 * (AnimationDrawable) im .getBackground(); frameAnimation.start();
		 */
	}

	private void showVideo(int vid) {
		VideoView vd = (VideoView) findViewById(R.id.videoView);
		Uri uri = Uri.parse("android.resource://" + getPackageName() + "/"
				+ vid);
		MediaController mc = new MediaController(this);
		vd.setMediaController(mc);
		vd.setVideoURI(uri);
		vd.start();
	}

	private class ProcessWords extends AsyncTask<Void, Long, Void> {

		ProgressDialog progress;

		protected void onPreExecute() {
			progress = ProgressDialog.show(AnimationActivity.this,
					"Processing.", "Loading...", true);
		}

		protected void onPostExecute(Void result) {
			progress.dismiss();

			Log.v("filterd", WordProcessor.filteredWordArray.toString());
			Log.v("recognized", WordProcessor.recognizedWordArray.toString());
			Log.v("unrecognized",
					WordProcessor.unrecognizedWordArray.toString());

			TextView txtView = (TextView) findViewById(R.id.wordsView);
			sentence = "";
			for (String string : WordProcessor.recognizedWordArray) {
				sentence += string + " ";
			}
			if (sentence.equals("")) {
				Toast.makeText(getApplicationContext(),
						"Couldn't recognize any of the words....",
						Toast.LENGTH_LONG).show();
				finish();
			} else {
				txtView.setText(sentence.substring(0, sentence.length() - 1));
				clips = WordProcessor.recognizedWordArray.size();
				Log.v("play", "Total Clips:" + clips);
				while (clips > playClipNo) {
					try {
						int vidResource = getResources()
								.getIdentifier(
										WordProcessor.filteredWordArray.get(
												playClipNo).toLowerCase(),
										"raw", getPackageName());
						if (vidResource == 0) {
							Log.e("play",
									"No clip for:"
											+ WordProcessor.filteredWordArray
													.get(playClipNo));
							Toast.makeText(
									getApplicationContext(),
									"No clipsfor:"
											+ WordProcessor.recognizedWordArray
													.get(playClipNo),
									Toast.LENGTH_SHORT).show();
							playClipNo++;
							continue;
						}
						Log.v("play", "Resource ID:" + vidResource);
						txtView.setText(sentence
								+ ":"
								+ WordProcessor.filteredWordArray
										.get(playClipNo));
						showVideo(vidResource);
						break;
					} catch (Exception e) {
						Log.e("play", e.toString());
					}
				}
				if (clips == playClipNo) {
					Toast.makeText(getApplicationContext(), "No clips ....",
							Toast.LENGTH_LONG).show();
					txtView.setText(sentence);
					// finish();
				}
			}
		}

		protected void onProgressUpdate(Long... values) {
			progress.setMessage("Pocessed " + values[0] + " words");
		}

		@Override
		protected Void doInBackground(Void... arg0) {
			try {
				WordProcessor.getFilterdwords(new DBManager(
						AnimationActivity.this));
			} catch (Exception ex) {
				Log.e("assets", ex.toString());
			}
			return null;
		}

	}

}
