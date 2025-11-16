package com.my.karna;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/*import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.TargetDataLine;
import javax.sound.sampled.UnsupportedAudioFileException;*/


import android.media.AudioRecord;
import android.os.Environment;
import android.util.Log;

public class AudioRecognizerWindow {
	public static boolean running = false;
	double highscores[][];
	double recordPoints[][];
	long points[][];
	Map<Long, List<DataPoint>> hashMap;
	Map<Integer, Map<Integer, Integer>> matchMap; 
	// Map<SongId, Map<Offset, Count>>
	
	long nrSong = 0;
	int min_buffer = 2048;
	public AudioRecord ar = null;
	public AudioRecord convertedAudio = null;
	public boolean isRecording = false;

	//private static int[] mSampleRates = new int[] { 44100, 8000, 11025, 22050, };

	/*public AudioRecord findAudioRecord() {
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
	}*/

	/*private AudioFormat getFormat() {
		float sampleRate = 44100;
		int sampleSizeInBits = 8;
		int channels = 1; // mono
		boolean signed = true;
		boolean bigEndian = true;
		return new AudioFormat(sampleRate, sampleSizeInBits, channels, signed,
				bigEndian);
	}*/
	
	public void listenSound(long songId, boolean isMatching, AudioRecord audio) throws IOException {
		convertedAudio = audio;
		// AudioRecord recorder = null;
		// AudioInputStream outDin = null;
		// AudioInputStream din = null;
		// PCM2PCMConversionProvider conversionProvider = new
		// PCM2PCMConversionProvider();
		/*AudioFormat formatTmp = null;
		TargetDataLine lineTmp = null;*/
		
		final InputStream inStream = null;
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		running = true;
		
		boolean isMicrophone = false;

		//Log.d("song", "" + songId);

		String fileName = Environment.getExternalStorageDirectory().getAbsolutePath();
		fileName += "/KarnaSound/RecordedSound.pcm";
		/*AudioInputStream din = null;
		AudioInputStream outDin = null;*/
		//PCM2PCMConversionProvider conversionProvider = new PCM2PCMConversionProvider();
		File file = new File(fileName);
		// byte[] buffer = new byte[(int) 1024];
		if (fileName == null || fileName.equals("") || isMatching) {			
			//ar = findAudioRecord();
			if (ar.getState() == AudioRecord.STATE_INITIALIZED)
				Log.d("rev", "Init fin ");
			// ar= new AudioRecord(MediaRecorder.AudioSource.MIC, 44100,
			// AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT,
			// min_buffer);
			Log.d("buf", "min buffer " + min_buffer);
			ar.startRecording();

			isMicrophone = true;
		} else {
			/*AudioInputStream in = null;
			try {
				in = AudioSystem.getAudioInputStream(file);
			} catch (UnsupportedAudioFileException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			//inStream = new FileInputStream(file);
			AudioFormat baseFormat = in.getFormat();
			
			System.out.println(baseFormat.toString());
			
			AudioFormat decodedFormat = new AudioFormat(
					AudioFormat.Encoding.PCM_SIGNED,
					baseFormat.getSampleRate(), 16, baseFormat.getChannels(),
					baseFormat.getChannels() * 2, baseFormat.getSampleRate(),
					false);
			
			din = AudioSystem.getAudioInputStream(decodedFormat, in);

			if (!conversionProvider.isConversionSupported(getFormat(),decodedFormat)) {
				System.out.println("Conversion is not supported");
			}

			System.out.println(decodedFormat.toString());

			outDin = conversionProvider.getAudioInputStream(getFormat(), din);
			formatTmp = decodedFormat;

			DataLine.Info info = new DataLine.Info(TargetDataLine.class,
					formatTmp);
			try {
				lineTmp = (TargetDataLine) AudioSystem.getLine(info);
			} catch (LineUnavailableException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}*/
		}

		/*final AudioFormat format = formatTmp;
		final TargetDataLine line = lineTmp;*/
		final boolean isMicro = isMicrophone;
		/*final AudioInputStream outDinSound = outDin;*/
		
		/*if (isMicro) {
			try {
				line.open(format);
				line.start();
			} catch (LineUnavailableException e) {
				e.printStackTrace();
			}
		}*/
		
		final long sId = songId;
		final boolean isMatch = isMatching;
		
		Thread listeningThread = new Thread(new Runnable() {
			public void run() {
				ByteArrayOutputStream out = new ByteArrayOutputStream();
				running = true;
				int n = 0;
				int buffer_size = min_buffer / 2;				
				byte[] buffer = new byte[buffer_size];
		
				try {
					while (running) {
						n++;
						if (n > 500) {
							break;
						}
						int count = 0;
						if (isMicro) {
							count = ar.read(buffer, 0, buffer.length);
						} else {
							count = convertedAudio.read(buffer, 0, buffer.length);
							// Log.v("mic", n+": "+count);
						}
						if (count > 0) {
							out.write(buffer, 0, count);
							// Log.v("mic", n+": "+count);
						}
					}
		
					byte b[] = out.toByteArray();
					for (int i = 0; i < b.length; i++) {
						System.out.println(b[i]);
					}
					
					//ar.stop();
					//ar.release();
		
					try {
						 makeSpectrum(out, sId, isMatch);
		
					} catch (Exception e) {
						System.err.println("Error: " + e.getMessage());
					}
		
					out.close();
				} catch (IOException e) {
					System.err.println("I/O problems: " + e);
					System.exit(-1);
				}
			
	}});
		listeningThread.start();
		}

	void makeSpectrum(ByteArrayOutputStream out, long songId, boolean isMatching) {
		byte audio[] = out.toByteArray();

		final int totalSize = audio.length;

		int amountPossible = totalSize / 4096;

		// When turning into frequency domain we'll need complex numbers:
		Complex[][] results = new Complex[amountPossible][];

		// For all the chunks:
		for (int times = 0; times < amountPossible; times++) {
			Complex[] complex = new Complex[4096];
			for (int i = 0; i < 4096; i++) {
				// Put the time domain data into a complex number with imaginary
				// part as 0:
				complex[i] = new Complex(audio[(times * 4096) + i], 0);
			}
			// Perform FFT analysis on the chunk:
			results[times] = FFT.fft(complex);
		}
		determineKeyPoints(results, songId, isMatching);
	}

	public final int UPPER_LIMIT = 300;
	public final int LOWER_LIMIT = 80;
	public final int[] RANGE = new int[] { 80, 120, 180, UPPER_LIMIT + 1 };

	// Find out in which range
	public int getIndex(int freq) {
		int i = 0;
		while (RANGE[i] < freq) {
			i++;
		}
		return i;
	}

	void determineKeyPoints(Complex[][] results, long songId, boolean isMatching) {
		this.matchMap = new HashMap<Integer, Map<Integer, Integer>>();

		highscores = new double[results.length][5];
		for (int i = 0; i < results.length; i++) {
			for (int j = 0; j < 5; j++) {
				highscores[i][j] = 0;
			}
		}

		recordPoints = new double[results.length][UPPER_LIMIT];
		for (int i = 0; i < results.length; i++) {
			for (int j = 0; j < UPPER_LIMIT; j++) {
				recordPoints[i][j] = 0;
			}
		}

		points = new long[results.length][5];
		for (int i = 0; i < results.length; i++) {
			for (int j = 0; j < 5; j++) {
				points[i][j] = 0;
			}
		}

		//int count = 0;

		for (int t = 0; t < results.length; t++) {
			for (int freq = LOWER_LIMIT; freq < UPPER_LIMIT - 1; freq++) {
				// Get the magnitude:
				double mag = Math.log(results[t][freq].abs() + 1);

				// Find out which range we are in:
				int index = getIndex(freq);

				// Save the highest magnitude and corresponding frequency:
				if (mag > highscores[t][index]) {
					highscores[t][index] = mag;
					recordPoints[t][freq] = 1;
					points[t][index] = freq;
					// Log.d("freq", "f= "+freq+" m="+mag);
					//count++;
				}
			}
			
			long h = hash(points[t][0], points[t][1], points[t][2],
					  points[t][3]);
		
	
		  
			  if (isMatching) { 
				  List<DataPoint> listPoints;
			  
				  if ((listPoints = hashMap.get(h)) != null) {
					  for (DataPoint dP : listPoints) {
						  int offset = Math.abs(dP.getTime() - t);
						  Map<Integer,Integer> tmpMap = null;
						  if ((tmpMap = this.matchMap.get(dP.getSongId())) == null) {
							  tmpMap = new HashMap<Integer, Integer>();
							  tmpMap.put(offset, 1);
							  matchMap.put(dP.getSongId(), tmpMap);
						  } else {
							  Integer count = tmpMap.get(offset);
							  if (count == null) {
								  tmpMap.put(offset, new Integer(1));
							  } else {
								  tmpMap.put(offset, new Integer(count + 1));
							  }
						  }				  
					  } 
				  } 
			  } else {
				  List<DataPoint> listPoints = null;
				  if ((listPoints = hashMap.get(h)) == null) {
					  listPoints = new ArrayList<DataPoint>();
					  DataPoint point = new DataPoint((int) songId, t);
					  listPoints.add(point);
					  hashMap.put(h, listPoints);
				  } else {
					  DataPoint point = new DataPoint((int) songId, t);
					  listPoints.add(point);
				  	}
				  }
		}
	}

	AudioRecognizerWindow() {
		this.hashMap = new HashMap<Long, List<DataPoint>>();
	}

	private static final int FUZ_FACTOR = 2;

	private long hash(long p1, long p2, long p3, long p4) {
		return (p4 - (p4 % FUZ_FACTOR)) * 100000000 + (p3 - (p3 % FUZ_FACTOR))
				* 100000 + (p2 - (p2 % FUZ_FACTOR)) * 100
				+ (p1 - (p1 % FUZ_FACTOR));
	}

	public void startActionPerformed() {
		try {
			try {
				listenSound(nrSong, false, convertedAudio);
			} catch (IOException e1) {
				// e1.printStackTrace();
			} catch (Exception e1) {
				// e1.printStackTrace();
			}
			nrSong++;
		} catch (Exception ex) {
			// ex.printStackTrace();
		}
	}

	public void stopActionPerformed() {
		running = false;
	}

	public int startMatchActionPerformed() {
		try {
			try {
				listenSound(nrSong, true, convertedAudio);
			} catch (IOException e1) {
				// e1.printStackTrace();
			} catch (Exception e1) {
				// e1.printStackTrace();
			}
		} catch (Exception ex) {
			// x.printStackTrace();
		}
		return -1;
	}

	public int matchActionPerformed() {
		List<DataPoint> listPoints;
		int bestCount = 50;
		int bestSong = -1;

		for (int id = 0; id < nrSong; id++) {

			// System.out.println("For song id: " + id);
			Map<Integer, Integer> tmpMap;
			int bestCountForSong = 0;
			try {
				tmpMap = matchMap.get(id);

				for (Map.Entry<Integer, Integer> entry : tmpMap.entrySet()) {
					if (entry.getValue() > bestCountForSong) {
						bestCountForSong = entry.getValue();
					}
				}
			} catch (Exception e) {
				break;
			}
			if (bestCountForSong > bestCount) {
				bestCount = bestCountForSong;
				bestSong = id;
			}
		}
		// System.out.println("Best song id: " + bestSong);
		return bestSong;
	}

	/*public String createWindow() {
		
		// startActionPerformed();
		// Log.v("Service","Reading songs finished");
		int songId = startMatchActionPerformed();
		Log.v("Service", "Getting mic input finished");
		// System.out.println(nrSong);
		// int songId = matchActionPerformed();
		Log.v("Service", "Matched ID: " + songId);
		if (songId<1440) {
			return "Not Matched";
		} else if (songId<1470) {
			return "Alarm";
		} else {
			return "Cry";
		}

	}*/
}
	
