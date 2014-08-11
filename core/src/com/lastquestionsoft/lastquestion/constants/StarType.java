package com.lastquestionsoft.lastquestion.constants;

import java.util.HashMap;
import java.util.Map;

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
	private static final Map<Integer, StarType> intToTypeMap = new HashMap<Integer, StarType>();
	StarType(String typeName, int type) {
		this.typeName = typeName;
		this.type = type;
	}
	static {
		for(StarType st : StarType.values()) {
			intToTypeMap.put(st.type, st);
		}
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
		return fromInt((int)Math.floor(Math.random() * StarType.values().length));
	}
	public static StarType fromInt(int i) {
		StarType st = intToTypeMap.get(Integer.valueOf(i));
		return st;
	}
}
