package com.lastquestionsoft.lastquestion.constants;

import java.util.HashMap;
import java.util.Map;

public enum ResearchComplexType {
	NONE(-1),
	WEAPONS_TECHNOLOGY(0),
	CONSTRUCTION_TECHNOLOGY(1),
	GENERAL_SHIP_TECHNOLOGY(2),
	PEACEFUL_SHIP_TECHNOLOGY(3),
	TROOPS(4),
	ECONOMY(5),
	PRODUCTION(6),
	DEVELOPMENT_AND_SECURITY(7),
	RESEARCH(8),
	SECURITY(9),
	STORAGE_AND_TRANSPORT(10),
	TRADE(11),
	FINANCES(12),
	COMPLEX_COUNT(13); //for looping

	private int type;
	private static final Map<Integer, ResearchComplexType> intToTypeMap = new HashMap<Integer, ResearchComplexType>();
	private ResearchComplexType(int type) {
		this.type = type;
	}
	static {
		for(ResearchComplexType ct : ResearchComplexType.values()) {
			intToTypeMap.put(ct.type, ct);
		}
	}
	public int getType() {
		return type;
	}
	public static ResearchComplexType fromInt(int i) {
		ResearchComplexType ct = intToTypeMap.get(Integer.valueOf(i));
		if(ct == null)
			return ResearchComplexType.NONE;
		return ct;
	}
}
