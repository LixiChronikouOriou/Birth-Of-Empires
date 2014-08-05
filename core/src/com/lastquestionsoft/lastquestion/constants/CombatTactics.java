package com.lastquestionsoft.lastquestion.constants;

public enum CombatTactics {
	CT_ATTACK(0, "ATTACK_ORDER"),
	CT_AVOID(1, "AVOID_ORDER"),
	CT_RETREAT(2, "");

	private int type;
	private String name; // StringDB entry
	private CombatTactics(int type, String name) {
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
