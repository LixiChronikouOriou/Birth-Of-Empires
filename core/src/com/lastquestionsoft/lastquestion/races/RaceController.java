package com.lastquestionsoft.lastquestion.races;

import com.badlogic.gdx.utils.ObjectMap;

public class RaceController {
	private final ObjectMap<String, Race> races;
	public RaceController(){
		races = new ObjectMap<String, Race>();
	}
	public Race getRace(String race) {
		if(races.containsKey(race))
			return races.get(race);
		return null;
	}
	public boolean Init() {
		return true;
	}
	public void ReInit() {
		races.clear();
		Init();
	}
}
