package com.lastquestionsoft.lastquestion.constants;

import java.util.HashMap;
import java.util.Map;

public enum ResourceTypes {
	TITAN(0),
	DEUTERIUM(1),
	DURANIUM(2),
	CRYSTAL(3),
	IRIDIUM(4),
	DERITIUM(5),
	FOOD(6);
	private int type;
	private static final Map<Integer, ResourceTypes> intToTypeMap = new HashMap<Integer, ResourceTypes>();
	private ResourceTypes(int type) {
		this.type = type;
	}
	static {
		for(ResourceTypes rt : ResourceTypes.values()) {
			intToTypeMap.put(rt.type, rt);
		}
	}
	public int getType() {
		return type;
	}
	public static ResourceTypes fromResourceTypes(int i) {
		ResourceTypes rt = intToTypeMap.get(Integer.valueOf(i));
		return rt;
	}
}
