package com.lastquestionsoft.lastquestion.universemap;

public class Race extends Entity {
	boolean majorRace;
	boolean playerRace;
	
	public Race(String name, boolean majorRace) {
		this(name, majorRace, false);
	}
	public Race(String name, boolean majorRace, boolean playerRace) {
		super(name);
		this.majorRace = majorRace;
	}
	public boolean isMajorRace() {
		return isMajorRace();
	}
}
