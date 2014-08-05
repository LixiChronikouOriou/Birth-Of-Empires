package com.lastquestionsoft.lastquestion.constants;

public enum ShipRange {
	SHORT(0),
	MIDDLE(1),
	LONG(2);

	private int range;
	private ShipRange(int range) {
		this.range = range;
	}
	public int getRange() {
		return range;
	}
}
