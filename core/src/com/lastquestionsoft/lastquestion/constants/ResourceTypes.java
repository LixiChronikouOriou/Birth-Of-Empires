package com.lastquestionsoft.lastquestion.constants;

public enum ResourceTypes {
	TITAN(0),
	DEUTERIUM(1),
	DURANIUM(2),
	CRYSTAL(3),
	IRIDIUM(4),
	DERITIUM(5),
	FOOD(6);
	private int type;
	private ResourceTypes(int type) {
		this.type = type;
	}
	public int getType() {
		return type;
	}
}
