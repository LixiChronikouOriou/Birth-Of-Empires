package com.lastquestionsoft.lastquestion.constants;

public enum RaceProperty {
	NOTHING_SPECIAL(0),
	FINANCIAL(1),
	WARLIKE(2),
	AGRARIAN(3),
	INDUSTRIAL(4),
	SECRET(5),
	SCIENTIFIC(6),
	PRODUCER(7),
	PACIFIST(8),
	SNEAKY(9),
	SOLOING(10),
	HOSTILE(11);

	private int type;
	private RaceProperty(int type) {
		this.type = type;
	}
	public int getType() {
		return type;
	}
	public void setType(int type) {
		this.type = type;
	}
}
