package com.lastquestionsoft.lastquestion.constants;

public enum PlanetSize {
	SMALL(0, 18.0f),
	NORMAL(1, 15.0f),
	BIG(2, 13.0f),
	GIANT(3, 10.0f);

	private int size;
	private float scale;
	private PlanetSize(int size, float scale) {
		this.size = size;
		this.scale = scale;
	}
	public int getSize() {
		return size;
	}
	public float getScale() {
		return scale;
	}
	public static PlanetSize getRandomSize() {
		return PlanetSize.values()[(int)Math.floor(Math.random() * PlanetSize.values().length)];
	}
}
