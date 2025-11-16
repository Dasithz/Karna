package com.my.karna;

import java.util.ArrayList;

import com.my.karna.R;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.ArrayAdapter;
import android.widget.ListView;

public class resultview extends Activity {

	// Intent req = getIntent();
	// int reqcode = req.getIntExtra("reqCode", 0);

	public ListView wordlist;

	// private static final int REQUEST_CODE= 1234;
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		// TODO Auto-generated method stub
		super.onCreate(savedInstanceState);
		setContentView(R.layout.resultview);

		Intent matches = getIntent();
		ArrayList<String> matcharr = matches.getStringArrayListExtra("match");

		wordlist = (ListView) findViewById(R.id.resultList);

		wordlist.setAdapter(new ArrayAdapter<String>(this,
				android.R.layout.simple_list_item_activated_1, matcharr));

		wordlist.setOnItemClickListener(new OnItemClickListener() {

			@Override
			public void onItemClick(AdapterView<?> parent, View view,
					int possition, long id) {

				Intent inten = new Intent(resultview.this,
						AnimationActivity.class);
				Object select = wordlist.getItemAtPosition(possition);
				String selectval = select.toString();
				inten.putExtra("selected", selectval);
				startActivity(inten);
			}
		});
	}

}
