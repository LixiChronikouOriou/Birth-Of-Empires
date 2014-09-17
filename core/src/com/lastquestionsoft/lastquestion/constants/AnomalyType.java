package com.lastquestionsoft.lastquestion.constants;

import java.util.HashMap;
import java.util.Map;

public enum AnomalyType {
	// nebulas
	RADIONEBULA(0, "RadioNebula"),
	METNEBULA(1, "MetNebula"),
	DEUTNEBULA(2, "DeutNebula"),
	IONSTORM(3, "Ionstorm"),
	BINEBULA(4, "BiNebula"),
	TORIONGASNEBULA(5, "ToriongasNebula"),

	// neutron stars
	NEUTRONSTAR(6, "NeutronStar"),
	RADIOPULSAR(7, "RadioPulsar"),
	XRAYPULSAR(8, "XRayPulsar"),
	MAGNETAR(9, "Magnetar"),

	// distortions
	GRAVDISTORTION(10, "GravDistortion"),
	CONTINUUMRIP(11, "ContinuumRip"),
	BLACKHOLE(12, "BlackHole"),

	//other
	QUASAR(13, "Quasar"),
	WORMHOLE(14, "Wormhole");

	private String typeName;
	int type;
	private static final Map<Integer, AnomalyType> intToTypeMap = new HashMap<Integer, AnomalyType>();

	AnomalyType(int type, String typeName) {
		this.type = type;
		this.typeName = typeName;
	}
	static {
		for(AnomalyType at : AnomalyType.values()) {
			intToTypeMap.put(at.type, at);
		}
	}
	public String getName() {
		return typeName;
	}
	public static AnomalyType fromInt(int i) {
		AnomalyType at = intToTypeMap.get(Integer.valueOf(i));
		return at;
	}
}
