package com.lastquestionsoft.lastquestion.constants;

public enum ShipSize {
	SMALL(0),
	NORMAL(1),
	BIG(2),
	HUGE(3);

	int size;
	private ShipSize(int size) {
		this.size = size;
	}
	public int getSize() {
		return size;
	}
}
