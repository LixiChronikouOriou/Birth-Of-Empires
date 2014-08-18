package com.lastquestionsoft.lastquestion.constants;

import java.util.HashMap;
import java.util.Map;

public enum ResourceTypes {
	TITAN(0, "TITAN"),
	DEUTERIUM(1, "DEUTERIUM"),
	DURANIUM(2, "DURANIUM"),
	CRYSTAL(3, "CRYSTAL"),
	IRIDIUM(4, "IRIDIUM"),
	DERITIUM(5, "DERITIUM"),
	FOOD(6, "FOOD");
	private int type;
	private String name;
	private static final Map<Integer, ResourceTypes> intToTypeMap = new HashMap<Integer, ResourceTypes>();
	private ResourceTypes(int type, String name) {
		this.type = type;
		this.name = name;
	}
	static {
		for(ResourceTypes rt : ResourceTypes.values()) {
			intToTypeMap.put(rt.type, rt);
		}
	}
	public int getType() {
		return type;
	}
	public String getName() {
		return name;
	}
	public static ResourceTypes fromResourceTypes(int i) {
		ResourceTypes rt = intToTypeMap.get(Integer.valueOf(i));
		return rt;
	}
}
