package com.lastquestionsoft.lastquestion.constants;

public enum ShipType {
	TRANSPORTER(0),
	COLONYSHIP(1),
	PROBE(2),
	SCOUT(3),
	FIGHTER(4),
	FRIGATE(5),
	DESTROYER(6),
	CRUISER(7),
	HEAVY_DESTROYER(8),
	HEAVY_CRUISER(9),
	BATTLESHIP(10),
	DREADNOUGHT(11),
	OUTPOST(12),
	STARBASE(13),
	ALIEN(14);

	private int type;
	ShipType(int type) {
		this.type = type;
	}
	public int getType() {
		return type;
	}
}
