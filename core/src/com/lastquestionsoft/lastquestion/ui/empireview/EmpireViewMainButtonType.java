package com.lastquestionsoft.lastquestion.ui.empireview;

import java.util.HashMap;
import java.util.Map;

public enum EmpireViewMainButtonType {
	EVENTS_BUTTON("BTN_EVENTS", "newsovmenu", 0),
	SYSTEMS_BUTTON("BTN_SYSTEMS", "systemovmenu", 1),
	SHIPS_BUTTON("BTN_SHIPS", "shipovmenu", 2),
	STATUS_BUTTON("BTN_DEMOGRAPHY", "demomenu", 3),
	TOP_BUTTON("BTN_TOP5SYSTEMS", "top5menu", 4),
	VICTORIES_BUTTON("BTN_VICTORIES", "victorymenu", 5);

	private String label;
	private String bgImage;
	private int ord;
	private static final Map<Integer, EmpireViewMainButtonType> intToTypeMap = new HashMap<Integer, EmpireViewMainButtonType>();

	EmpireViewMainButtonType(String label, String bgImage, int ord) {
		this.label = label;
		this.bgImage = bgImage;
		this.ord = ord;
	}
	static {
		for(EmpireViewMainButtonType et : EmpireViewMainButtonType.values()) {
			intToTypeMap.put(et.ord, et);
		}
	}
	public String getLabel() {
		return label;
	}
	public String getBgImage() {
		return bgImage;
	}
	public static EmpireViewMainButtonType fromInt(int i) {
		EmpireViewMainButtonType et = intToTypeMap.get(Integer.valueOf(i));
		return et;
	}
}
