package com.lastquestionsoft.lastquestion.races;

import com.badlogic.gdx.utils.ObjectMap;

public class RaceController {
	private final ObjectMap<String, Race> races;
	private final ObjectMap<String, Major> majors;
	private final ObjectMap<String, Minor> minors;
	public RaceController(){
		races = new ObjectMap<String, Race>();
		majors = new ObjectMap<String, Major>();
		minors = new ObjectMap<String, Minor>();
	}
	public Race getRace(String race) {
		if(races.containsKey(race))
			return races.get(race);
		return null;
	}
	public ObjectMap<String, Major> getMajors() {
		return majors;
	}
	public ObjectMap<String, Minor> getMinors() {
		return minors;
	}
	public boolean Init() {
		return true;
	}
	public void ReInit() {
		races.clear();
		majors.clear();
		minors.clear();
		Init();
	}
}
