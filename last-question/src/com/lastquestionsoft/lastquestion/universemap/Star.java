package com.lastquestionsoft.lastquestion.universemap;

public class Star extends Entity {
	StarType starType;
	
	public Star(StarType type, String name) {
		super(name);
		this.starType = type;		
	}
	public StarType getStarType() {
		return starType;
	}
}
