package com.my.karna;

import java.util.ArrayList;
import java.util.Vector;

import simplenlg.features.Feature;
import simplenlg.features.Tense;
import simplenlg.framework.LexicalCategory;
import simplenlg.framework.NLGFactory;
import simplenlg.lexicon.Lexicon;
import simplenlg.phrasespec.VPPhraseSpec;
import simplenlg.realiser.english.Realiser;

import android.util.Log;

public class WordProcessor {

	static ArrayList<String> selectedWordAarr;
	static ArrayList<String> wordArray;
	static ArrayList<String> filteredWordArray;
	static ArrayList<String> unrecognizedWordArray;
	static ArrayList<String> recognizedWordArray;

	public static void processInputWords(String selectedStr) {

		String[] selectedAarr = selectedStr.split(" "); // Split by spaces

		selectedWordAarr = new ArrayList<String>(10);
		Lexicon lex = Lexicon.getDefaultLexicon();

		// Filter words for processing
		for (String string : selectedAarr) {
			if (string.equals("is")) {
				continue;
			}
			
			if (string.contains("'")) {
				int idx = string.indexOf("'");
				string = string.substring(0, idx);				
			}

			if (!lex.hasWordFromVariant(string, LexicalCategory.MODAL)
					&& !lex.hasWordFromVariant(string,
							LexicalCategory.DETERMINER)
					&& !lex.hasWordFromVariant(string, LexicalCategory.ADVERB)
					&& !string.equals("am") && !string.equals("a")) {
				selectedWordAarr.add(string);
			}
		}

	}

	public static void getFilterdwords(DBManager DBman) {
		recognizedWordArray = new ArrayList<String>(10);
		unrecognizedWordArray = new ArrayList<String>(10);
		filteredWordArray = new ArrayList<String>(10);

		try {
			for (int i = 0; i < selectedWordAarr.size(); i++) {
				String word = selectedWordAarr.get(i);
				if (wordArray.contains(word)) {
					filteredWordArray.add(word);
					recognizedWordArray.add(word);
				} else {

					DBman.openDataBase();
					String found = DBman.getSyn(word);
					DBman.close();
					Log.v("WP", "Found:" + found);
					if (!found.equals("")) {
						filteredWordArray.add(found);
						recognizedWordArray.add(word);
						continue;
					}

					unrecognizedWordArray.add(word);
				}
			}
		} catch (Exception ex) {
			Log.e("jaws", ex.toString());
		}

	}
}
