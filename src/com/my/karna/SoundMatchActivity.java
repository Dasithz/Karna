package com.my.karna;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;

import javax.swing.plaf.basic.BasicBorders.ToggleButtonBorder;

import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaPlayer;
import android.media.MediaPlayer.OnCompletionListener;
import android.media.MediaRecorder;
import android.media.MediaRecorder.AudioSource;
import android.os.Bundle;
import android.os.Environment;
import android.app.Activity;
import android.util.Log;
import android.view.Menu;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;
import android.widget.ToggleButton;

public class SoundMatchActivity extends Activity implements OnClickListener{
	private Button startRecord = null;
	private Button stopRecord = null;	
	private ToggleButton togglePlay = null;
	private ToggleButton toggleRecord = null;
	private ToggleButton toggleService = null;
	private ImageView imgService = null;
	private static String fileName = null;
	//private MediaRecorder mRecorder = null;
	private MediaPlayer mPlayer = null;
	private static final String LOG_TAG = "SoundMatchActivity";
	
	private static int[] mSampleRates = new int[] { 44100, 8000, 11025, 22050, };

	int min_buffer = 2048;
	public AudioRecord ar = null;
	public AudioRecord new_ar = null;
	public boolean isRecording = false;
	private Thread recordingThread = null;
	
	public AudioRecord findAudioRecord() {
		for (int rate : mSampleRates) {
			for (short audioFormat : new short[] {
					AudioFormat.ENCODING_PCM_8BIT,
					AudioFormat.ENCODING_PCM_16BIT }) {
				for (short channelConfig : new short[] {
						AudioFormat.CHANNEL_IN_MONO,
						AudioFormat.CHANNEL_IN_STEREO }) {
					try {
						// Log.d("rate", "Attempting rate " + rate +
						// "Hz, bits: " + audioFormat + ", channel: "
						// + channelConfig);
						min_buffer = AudioRecord.getMinBufferSize(rate,
								channelConfig, audioFormat);

						if (min_buffer != AudioRecord.ERROR_BAD_VALUE) {
							// check if we can instantiate and have a success
							AudioRecord recorder = new AudioRecord(
									AudioSource.DEFAULT, rate, channelConfig,
									audioFormat, min_buffer);

							if (recorder.getState() == AudioRecord.STATE_INITIALIZED)
								return recorder;
						}
					} catch (Exception e) {
						Log.e("rate", rate + "Exception, keep trying.", e);
					}
				}
			}
		}
		return null;
	}
	
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_sound_match);
		initialize();
		
	}

	private void initialize() {
		togglePlay = (ToggleButton)findViewById(R.id.tglPlay);
		toggleRecord = (ToggleButton)findViewById(R.id.tglRecord);
		toggleService = (ToggleButton)findViewById(R.id.tglService);
		imgService = (ImageView)findViewById(R.id.imgListening);
		togglePlay.setOnClickListener(this);
		toggleRecord.setOnClickListener(this);
		toggleService.setOnClickListener(this);
	}

	@Override
	public boolean onCreateOptionsMenu(Menu menu) {
		// Inflate the menu; this adds items to the action bar if it is present.
		getMenuInflater().inflate(R.menu.sound_match, menu);
		return true;
	}

	@Override
	public void onClick(View v) {
		switch (v.getId()) {
		case R.id.tglRecord:
			if (toggleRecord.isChecked()) {
				startRecording();
				// bindService( i, null, Context.BIND_AUTO_CREATE);
				//startService(new Intent(Speak.this, MainService.class));
			} else {
				stopRecording();
				// Stop service
				//stopService(new Intent(Speak.this, MainService.class));
			}
		
		case R.id.tglPlay:
			if (togglePlay.isChecked()) {
				startPlaying();
				// bindService( i, null, Context.BIND_AUTO_CREATE);
				//startService(new Intent(Speak.this, MainService.class));
			} else {
				stopPlaying();
				// Stop service
				//stopService(new Intent(Speak.this, MainService.class));
			}
			
		case R.id.tglService:
			if (toggleService.isChecked()) {
				AudioRecognizerWindow window = new AudioRecognizerWindow();
				try {
					window.listenSound(0, false, ar);
				} catch (IOException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
				// bindService( i, null, Context.BIND_AUTO_CREATE);
				//startService(new Intent(Speak.this, MainService.class));
			} else {
				AudioRecognizerWindow.running = false;
				// Stop service
				//stopService(new Intent(Speak.this, MainService.class));
			}
		
		default:
			break;
		}
	}

	private void stopRecording() {
		/*mRecorder.stop();
		mRecorder.release();
		mRecorder = null;*/
		new_ar = ar;
		ar.stop();
		//ar.release();
	}

	int BufferElements2Rec = 1024; // want to play 2048 (2K) since 2 bytes we use only 1024
	int BytesPerElement = 2; // 2 bytes in 16bit format
	
	private void writeAudioDataToFile() {
	    // Write the output audio in byte

	    String filePath = fileName;
	    short sData[] = new short[BufferElements2Rec];

	    FileOutputStream os = null;
	    try {
	        os = new FileOutputStream(filePath);
	    } catch (FileNotFoundException e) {
	        e.printStackTrace();
	    }

	    while (isRecording) {
	        // gets the voice output from microphone to byte format

	        ar.read(sData, 0, BufferElements2Rec);
	        System.out.println("Short wirting to file" + sData.toString());
	        try {
	            // // writes the data to file from buffer
	            // // stores the voice buffer
	            byte bData[] = short2byte(sData);
	            os.write(bData, 0, BufferElements2Rec * BytesPerElement);
	        } catch (IOException e) {
	            e.printStackTrace();
	        }
	    }
	    try {
	        os.close();
	    } catch (IOException e) {
	        e.printStackTrace();
	    }
	}
	
	//convert short to byte
	private byte[] short2byte(short[] sData) {
	    int shortArrsize = sData.length;
	    byte[] bytes = new byte[shortArrsize * 2];
	    for (int i = 0; i < shortArrsize; i++) {
	        bytes[i * 2] = (byte) (sData[i] & 0x00FF);
	        bytes[(i * 2) + 1] = (byte) (sData[i] >> 8);
	        sData[i] = 0;
	    }
	    return bytes;

	}
	
	private void startRecording() {
		createDirectory();
		fileName = Environment.getExternalStorageDirectory().getAbsolutePath();
		fileName += "/KarnaSound/RecordedSound.pcm";
		
		ar = findAudioRecord();
		if (ar.getState() == AudioRecord.STATE_INITIALIZED)
			Log.d("rev", "Init fin ");
		// ar= new AudioRecord(MediaRecorder.AudioSource.MIC, 44100,
		// AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT,
		// min_buffer);
		Log.d("buf", "min buffer " + min_buffer);
		ar.startRecording();
		
		isRecording = true;
	    recordingThread = new Thread(new Runnable() {
	        public void run() {
	            writeAudioDataToFile();
	        }
	    }, "AudioRecorder Thread");
	    recordingThread.start();
	    
		/*mRecorder = new MediaRecorder();
		mRecorder.setAudioSource(MediaRecorder.AudioSource.MIC);
		mRecorder.setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP);
		mRecorder.setOutputFile(fileName);
		mRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB);

		try {
			mRecorder.prepare();
			mRecorder.start();
		} catch (IOException e) {
			Log.e(LOG_TAG, "prepare() failed");
		}*/
	}

	private void createDirectory() {
		File folder = new File(Environment.getExternalStorageDirectory() + "/KarnaSound/");
		boolean success = true;
		if (!folder.exists()) {
		    success = folder.mkdirs();
		}
		if (success) {
		    // Do something on success
		} else {
		    // Do something else on failure 
		}
	}

	@Override
	protected void onPause() {
		super.onPause();
		/*if (mRecorder != null) {
			mRecorder.release();
			mRecorder = null;
		}*/

		if (mPlayer != null) {
			mPlayer.release();
			mPlayer = null;
		}
	}

	private void startPlaying() {
		mPlayer = new MediaPlayer();
		try {
			mPlayer.setDataSource(fileName);
			mPlayer.prepare();
			mPlayer.start();
		} catch (IOException e) {
			Log.e(LOG_TAG, "prepare() failed");
		}

		mPlayer.setOnCompletionListener(new OnCompletionListener() {

			public void onCompletion(MediaPlayer mp) {
				Log.i("Completion Listener", "Audio Complete");
				Toast.makeText(getApplicationContext(), "Media Completed", Toast.LENGTH_SHORT).show();
				togglePlay.setText("Play");
				togglePlay.setChecked(false);
				//mPlayButton.setText(getString(R.string.strPlayRecordAudio));
			}
		});
	}

	private void stopPlaying() {
		if (mPlayer != null) {
			mPlayer.release();
		}
		mPlayer = null;
	}
}
