package com.lastquestionsoft.lastquestion.constants;

import java.util.HashMap;
import java.util.Map;

public enum ShipSize {
	SMALL(0, "SMALL"),
	NORMAL(1, "MIDDLE"),
	BIG(2, "BIG"),
	HUGE(3, "HUGE");

	int size;
	String name; // StringDB entry
	private static final Map<Integer, ShipSize> intToTypeMap = new HashMap<Integer, ShipSize>();
	private ShipSize(int size, String name) {
		this.size = size;
		this.name = name;
	}
	static {
		for(ShipSize sz : ShipSize.values()) {
			intToTypeMap.put(sz.size, sz);
		}
	}
	public int getSize() {
		return size;
	}
	public String getName() {
		return name;
	}
	public static ShipSize fromInt(int i) {
		ShipSize sz = intToTypeMap.get(Integer.valueOf(i));
		return sz;
	}
}
