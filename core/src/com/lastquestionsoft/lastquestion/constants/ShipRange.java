package com.lastquestionsoft.lastquestion.constants;

public enum ShipRange {
	SHORT(0, "SHORT"),
	MIDDLE(1, "MIDDLE"),
	LONG(2, "LONG");

	private int range;
	private String name; // index in StringDB
	private ShipRange(int range, String name) {
		this.range = range;
		this.name = name;
	}
	public int getRange() {
		return range;
	}
	public String getName() {
		return name;
	}
}
