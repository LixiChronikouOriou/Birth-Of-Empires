package com.lastquestionsoft.lastquestion.constants;

import java.util.HashMap;
import java.util.Map;

public enum ResourceTypes {
	TITAN(0, "TITAN", "titanSmall"),
	DEUTERIUM(1, "DEUTERIUM", "deuteriumSmall"),
	DURANIUM(2, "DURANIUM", "duraniumSmall"),
	CRYSTAL(3, "CRYSTAL", "crystalSmall"),
	IRIDIUM(4, "IRIDIUM", "iridiumSmall"),
	DERITIUM(5, "DERITIUM", "Deritium"),
	FOOD(6, "FOOD", "foodSmall");
	private int type;
	private String name;
    private String imgName;
	private static final Map<Integer, ResourceTypes> intToTypeMap = new HashMap<Integer, ResourceTypes>();
	private ResourceTypes(int type, String name, String imgName) {
		this.type = type;
		this.name = name;
        this.imgName = imgName;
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
	public String getImgName() {
        return imgName;
    }
    public static ResourceTypes fromResourceTypes(int i) {
		ResourceTypes rt = intToTypeMap.get(Integer.valueOf(i));
		return rt;
	}
}
