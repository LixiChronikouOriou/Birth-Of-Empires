package com.lastquestionsoft.lastquestion.constants;

public enum StarType {
	BLUE_STAR("blue", 0),
	GREEN_STAR("green", 1),
	ORANGE_STAR("orange", 2),
	RED_STAR("red", 3),
	VIOLET_STAR("violet", 4),
	WHITE_STAR("white", 5),
	YELLOW_STAR("yellow", 6);

	private String typeName; //name of the star in the texture pack
	private int type;

	StarType(String typeName, int type) {
		this.typeName = typeName;
		this.type = type;
	}
	public String getName() {
		return "star_"+typeName;
	}
	public String getSunName(){
		return "sun_"+typeName;
	}
	public int getType() {
		return type;
	}
	public static StarType getNewStarOnChance() {
		return StarType.values()[(int)Math.floor(Math.random() * StarType.values().length)];
	}
}
