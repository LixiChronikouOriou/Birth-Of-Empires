package com.lastquestionsoft.lastquestion.constants;

import java.util.HashMap;
import java.util.Map;

public enum PlanetSize {
	SMALL(0, 15.0f),
	NORMAL(1, 14.0f),
	BIG(2, 13.0f),
	GIANT(3, 12.0f);

	private int size;
	private float scale;
	private static final Map<Integer, PlanetSize> intToTypeMap = new HashMap<Integer, PlanetSize>();
	private PlanetSize(int size, float scale) {
		this.size = size;
		this.scale = scale;
	}
	static {
		for(PlanetSize ps : PlanetSize.values()) {
			intToTypeMap.put(ps.size, ps);
		}
	}
	public int getSize() {
		return size;
	}
	public float getScale() {
		return scale;
	}
	public static PlanetSize getRandomSize() {
		return fromInt((int)Math.floor(Math.random() * PlanetSize.values().length));
	}
	public static PlanetSize fromInt(int i) {
		PlanetSize ps = intToTypeMap.get(Integer.valueOf(i));
		return ps;
	}
}
