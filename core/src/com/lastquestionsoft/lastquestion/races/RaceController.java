package com.lastquestionsoft.lastquestion.races;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.ArrayMap;
import com.badlogic.gdx.utils.ObjectMap;
import com.lastquestionsoft.lastquestion.GamePreferences;
import com.lastquestionsoft.lastquestion.ResourceManager;

public class RaceController {
	private final ArrayMap<String, Race> races;
	private final ObjectMap<String, Major> majors;
	private final ObjectMap<String, Minor> minors;
	private ResourceManager resourceManager;
	public RaceController(ResourceManager res){
		resourceManager = res;
		races = new ArrayMap<String, Race>(false, 16, String.class, Race.class);
		majors = new ObjectMap<String, Major>();
		minors = new ObjectMap<String, Minor>();
	}
	public Race getRace(String race) {
		if(races.containsKey(race))
			return races.get(race);
		return null;
	}
	public ArrayMap<String, Race> getRaces() {
		return races;
	}
	public ObjectMap<String, Major> getMajors() {
		return majors;
	}
	public ObjectMap<String, Minor> getMinors() {
		return minors;
	}
	public boolean Init() {
		if(!InitMajors())
			return false;
		return true;
	}
	public void ReInit() {
		races.clear();
		majors.clear();
		minors.clear();
		Init();
	}
	private boolean InitMajors() {
		FileHandle handle = Gdx.files.internal("data/races/majorraces.txt");
		int infoCount = 29;
		String version;
		String content = handle.readString();
		String[] input = content.split("\n");
		if(input.length != 0) {
			int startPos = 0;
			version = input[startPos++];
			while(startPos < input.length) {
				Major newMajor = new Major(resourceManager);
				startPos = newMajor.Create(input, startPos);
				if((startPos-1) % infoCount != 0) {
					System.out.println("Error in majorraces.txt");
					return false;
				}
				newMajor.setHumanPlayer(newMajor.getRaceId() == GamePreferences.playerRace);
				if(races.containsKey(newMajor.getRaceId()))
					System.out.println("Error in majorraces.txt, the race-ID exists twice");
				else {
					races.put(newMajor.getRaceId(), newMajor);
					majors.put(newMajor.getRaceId(), newMajor);
				}
			}
		}
		return true;
	}
}
