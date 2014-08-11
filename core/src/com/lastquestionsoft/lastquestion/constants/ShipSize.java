package com.lastquestionsoft.lastquestion.constants;

import java.util.HashMap;
import java.util.Map;

public enum ShipSize {
	SMALL(0),
	NORMAL(1),
	BIG(2),
	HUGE(3);

	int size;
	private static final Map<Integer, ShipSize> intToTypeMap = new HashMap<Integer, ShipSize>();
	private ShipSize(int size) {
		this.size = size;
	}
	static {
		for(ShipSize sz : ShipSize.values()) {
			intToTypeMap.put(sz.size, sz);
		}
	}
	public int getSize() {
		return size;
	}
	public static ShipSize fromInt(int i) {
		ShipSize sz = intToTypeMap.get(Integer.valueOf(i));
		return sz;
	}
}
