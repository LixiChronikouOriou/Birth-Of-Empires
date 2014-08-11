package com.lastquestionsoft.lastquestion.constants;

import java.util.HashMap;
import java.util.Map;

public enum ShipRange {
	SHORT(0, "SHORT"),
	MIDDLE(1, "MIDDLE"),
	LONG(2, "LONG");

	private int range;
	private String name; // index in StringDB
	private static final Map<Integer, ShipRange> intToTypeMap = new HashMap<Integer, ShipRange>();
	private ShipRange(int range, String name) {
		this.range = range;
		this.name = name;
	}
	static {
		for(ShipRange sr : ShipRange.values()) {
			intToTypeMap.put(sr.range, sr);
		}
	}
	public int getRange() {
		return range;
	}
	public String getName() {
		return name;
	}
	public static ShipRange fromInt(int i) {
		ShipRange sr = intToTypeMap.get(Integer.valueOf(i));
		return sr;
	}
}
