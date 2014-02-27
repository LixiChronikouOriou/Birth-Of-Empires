package com.lastquestionsoft.lastquestion.universemap;

public class Star {
	StarType starType;
	String starName;
	public Star(StarType type, String name) {
		this.starType = type;
		this.starName = name;
	}
	public StarType getStarType() {
		return starType;
	}
}
