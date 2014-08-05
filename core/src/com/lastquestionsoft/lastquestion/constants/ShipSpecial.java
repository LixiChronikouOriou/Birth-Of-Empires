package com.lastquestionsoft.lastquestion.constants;

public enum ShipSpecial {
	NONE(0),
	ASSULTSHIP(1),
	BLOCKADESHIP(2),
	COMMANDSHIP(3),
	COMBATTRACTORBEAM(4),
	DOGFIGHTER(5),
	DOGKILLER(6),
	PATROLSHIP(7),
	RAIDER(8),
	SCIENCEVESSEL(9);

	int type;
	private ShipSpecial(int type) {
		this.type = type;
	}
	public int getType() {
		return type;
	}
}
