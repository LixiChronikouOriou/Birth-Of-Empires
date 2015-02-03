package com.lastquestionsoft.lastquestion.constants;

import java.util.HashMap;
import java.util.Map;

public enum ResearchType {
	NONE(-1, "", "", "", ""),
	BIO(0, "BIO_FINISHED", "biotech", "BIOTECH_SHORT", "BIOTECH"),
	ENERGY(1, "ENERGY_FINISHED", "energytech", "ENERGYTECH_SHORT", "ENERGYTECH"),
	COMPUTER(2, "COMPUTER_FINISHED", "computertech", "COMPUTERTECH_SHORT", "COMPUTERTECH"),
	CONSTRUCTION(4, "CONSTRUCTION_FINISHED", "constructiontech", "CONSTRUCTIONTECH_SHORT", "CONSTRUCTIONTECH"),
	PROPULSION(3, "PROPULSION_FINISHED", "propulsiontech", "PROPULSIONTECH_SHORT", "PROPULSIONTECH"),
	WEAPON(5, "WEAPON_FINISHED", "weapontech", "WEAPONTECH_SHORT", "WEAPONTECH"),
	UNIQUE(6, "SPECIAL_FINISHED", "specialtech", "", "");

	private int type; //type used in most places
	private String name; //stringDB entry
	private String imgName;
	private String shortName;
	private String key;
	private static final Map<Integer, ResearchType> intToTypeMap = new HashMap<Integer, ResearchType>();

	private ResearchType(int type, String name, String imgName, String shortName, String key) {
		this.type = type;
		this.name = name;
		this.imgName = imgName;
		this.shortName = shortName;
		this.key = key;
	}
	static {
		for(ResearchType rt : ResearchType.values()) {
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
	public String getShortName() {
		return shortName;
	}
	public String getKey() {
		return key;
	}
	public static ResearchType fromInt(int i) {
		ResearchType rt = intToTypeMap.get(Integer.valueOf(i));
		return rt;
	}
}
