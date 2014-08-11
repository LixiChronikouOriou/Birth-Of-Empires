package com.lastquestionsoft.lastquestion.constants;

import java.util.HashMap;
import java.util.Map;

public enum PlanetType {
	PLANETCLASS_M(0, "M"),
	PLANETCLASS_O(1, "O"),
	PLANETCLASS_L(2, "L"),
	PLANETCLASS_P(3, "P"),
	PLANETCLASS_H(4, "H"),
	PLANETCLASS_Q(5, "Q"),
	PLANETCLASS_K(6, "K"),
	PLANETCLASS_G(7, "G"),
	PLANETCLASS_R(8, "R"),
	PLANETCLASS_F(9, "F"),
	PLANETCLASS_C(10, "C"),
	PLANETCLASS_N(11, "N"),
	PLANETCLASS_A(12, "A"),
	PLANETCLASS_B(13, "B"),
	PLANETCLASS_E(14, "E"),
	PLANETCLASS_Y(15, "Y"),
	PLANETCLASS_I(16, "I"),
	PLANETCLASS_J(17, "J"),
	PLANETCLASS_S(18, "S"),
	PLANETCLASS_T(19, "T"),
	GRAPHICNUMBER(31, "");

	private int type;
	private String typeName; //name of the planet in the texture pack
	private static final Map<Integer, PlanetType> intToTypeMap = new HashMap<Integer, PlanetType>();
	PlanetType(int type, String typeName) {
		this.type = type;
		this.typeName = typeName;
	}
	static {
		for(PlanetType pt : PlanetType.values()) {
			intToTypeMap.put(pt.type, pt);
		}
	}
	public String getTypeName() {
		return typeName;
	}
	public int getType() {
		return type;
	}
	public static PlanetType fromInt(int i) {
		PlanetType pt = intToTypeMap.get(Integer.valueOf(i));
		return pt;
	}
}
