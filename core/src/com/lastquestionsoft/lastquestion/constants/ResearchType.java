package com.lastquestionsoft.lastquestion.constants;

public enum ResearchType {
	NONE(-1, ""),
	BIO(0, "BIO_FINISHED"),
	ENERGY(1, "ENERGY_FINISHED"),
	COMPUTER(2, "COMPUTER_FINISHED"),
	PROPULSION(3, "PROPULSION_FINISHED"),
	CONSTRUCTION(4, "CONSTRUCTION_FINISHED"),
	WEAPON(5, "WEAPON_FINISHED"),
	UNIQUE(6, "SPECIAL_FINISHED");

	private int type;
	private String name; //stringDB entry
	private ResearchType(int type, String name) {
		this.type = type;
		this.name = name;
	}
	public int getType() {
		return type;
	}
	public String getName() {
		return name;
	}
}
