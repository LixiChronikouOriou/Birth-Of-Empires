package com.lastquestionsoft.lastquestion.utils;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;

public class StarNameGenerator {
	private String[] starNames; // this will be kept intact to generate new names if needed
	private String[] availableNames;
	private int numAvailable;
	private int extraIndex;
	
	public StarNameGenerator() {
		FileHandle handle = Gdx.files.internal("data/star/starnames.txt");
		String names = handle.readString();
		starNames = names.split("\n");
		availableNames = starNames.clone();
		numAvailable = availableNames.length;
		extraIndex = 1;
	}
	public String getNewName() {
		String name = "";
		if(numAvailable == 0){
			extraIndex++;
			for(int i = 0; i < starNames.length; i++) {
				availableNames[i] = starNames[i] + " " + extraIndex;
			}
			numAvailable = availableNames.length;
		}

		int r = (int)(Math.random()*numAvailable);
		name = availableNames[r];
		availableNames[r] = availableNames[numAvailable - 1];
		numAvailable--;
		return name;
	}
	public void reset() {
		availableNames = starNames.clone();
		numAvailable = availableNames.length;
		extraIndex = 1;
	}
}
