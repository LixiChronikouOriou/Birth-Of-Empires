package com.lastquestionsoft.lastquestion.constants;

public enum PlanetSize {
	SMALL(0),
	NORMAL(1),
	BIG(2),
	GIANT(3);

	private int size;
	private PlanetSize(int size) {
		this.size = size;
	}
	public int getSize() {
		return size;
	}
	public static PlanetSize getRandomSize() {
		return PlanetSize.values()[(int)Math.floor(Math.random() * PlanetType.values().length)];
	}
}
