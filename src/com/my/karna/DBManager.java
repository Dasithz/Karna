package com.my.karna;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;

import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteDatabase.CursorFactory;
import android.database.sqlite.SQLiteException;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

public class DBManager extends SQLiteOpenHelper {

	private static final int DATABASE_VERSION = 1;
	private static final String TAG = "DATABASES";

	private static String DB_PATH = "/data/data/com.my.karna/databases/";

	private static String DB_NAME = "karna.sqlite";

	private SQLiteDatabase myDataBase;

	private final Context myContext;

	public DBManager(Context context, String name, CursorFactory factory,
			int version) {
		super(context, name, factory, version);
		this.myContext = context;
	}

	public DBManager(Context context) {
		super(context, "karna.sqlite", null, DATABASE_VERSION);
		this.myContext = context;

	}

	@Override
	public void onCreate(SQLiteDatabase db) {

	}

	@Override
	public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

	}

	public void createDataBase() throws IOException {

		boolean dbExist = checkDataBase();

		if (dbExist) {
			// do nothing - database already exist
			Log.v(TAG, "DB Exists");
		} else {

			// By calling this method and empty database will be created into
			// the default system path
			// of your application so we are gonna be able to overwrite that
			// database with our database.
			this.getReadableDatabase();

			try {
				Log.v(TAG, "Starting to copy DB");
				copyDataBase();

			} catch (IOException e) {

				throw new Error("Error copying database:" + e.toString());

			}
		}

	}

	private boolean checkDataBase() {
		
		SQLiteDatabase checkDB = null;

		try {
			String myPath = DB_PATH + DB_NAME;
			checkDB = SQLiteDatabase.openDatabase(myPath, null,
					SQLiteDatabase.OPEN_READONLY);

		} catch (Exception e) {
			Log.v(TAG, "DB doesn't exists");
			// database does't exist yet.

		}

		if (checkDB != null) {
			checkDB.close();

		}

		return checkDB != null ? true : false;
	}

	private void copyDataBase() throws IOException {

		// Open your local db as the input stream
		InputStream myInput = myContext.getAssets().open(DB_NAME);

		// Path to the just created empty db
		String outFileName = DB_PATH + DB_NAME;

		// Open the empty db as the output stream
		OutputStream myOutput = new FileOutputStream(outFileName);

		// transfer bytes from the inputfile to the outputfile
		byte[] buffer = new byte[1024];
		int length;
		while ((length = myInput.read(buffer)) > 0) {
			myOutput.write(buffer, 0, length);
		}

		// Close the streams
		myOutput.flush();
		myOutput.close();
		myInput.close();
	}

	public void openDataBase() throws SQLException {

		// Open the database
		String myPath = DB_PATH + DB_NAME;
		myDataBase = SQLiteDatabase.openDatabase(myPath, null,
				SQLiteDatabase.OPEN_READONLY);

	}

	public void readWordList() {
		Log.v(TAG, "Starting to read word list from DB");
		WordProcessor.wordArray = new ArrayList<String>(10);

		String selectQuery = "SELECT  * FROM wordnet";

		Cursor cursor = myDataBase.rawQuery(selectQuery, null);
		// looping through all rows and adding to list
		if (cursor.moveToFirst()) {
			do {
				WordProcessor.wordArray.add(cursor.getString(0));
			} while (cursor.moveToNext());
		}
		//Log.v(TAG, "Word List:"+WordProcessor.wordArray.toString());
		
	}

	public String getSyn(String word) {

		WordProcessor.wordArray = new ArrayList<String>(10);

		String selectQuery = "SELECT * FROM wordnet WHERE wordnet LIKE ?";
		Log.v(TAG, "Query ready");
		Cursor cursor = myDataBase.rawQuery(selectQuery, new String[] { "%"+word+"%" });
		Log.v(TAG, "Query executed");
		// Get the first match
		if (cursor.moveToFirst()) {
			Log.v(TAG, "Synonyme found");
			return cursor.getString(0);
		}
		return "";
	}

	public synchronized void close() {

		if (myDataBase != null)
			myDataBase.close();

		super.close();

	}

}
