package com.lastquestionsoft.lastquestion.constants;

public enum AnomalyType {
	// nebulas
	RADIONEBULA("RadioNebula"),
	METNEBULA("MetNebula"),
	DEUTNEBULA("DeutNebula"),
	IONSTORM("Ionstorm"),
	BINEBULA("BiNebula"),
	TORIONGASNEBULA("ToriongasNebula"),

	// neutron stars
	NEUTRONSTAR("NeutronStar"),
	RADIOPULSAR("RadioPulsar"),
	XRAYPULSAR("XRayPulsar"),
	MAGNETAR("Magnetar"),

	// distortions
	GRAVDISTORTION("GravDistortion"),
	CONTINUUMRIP("ContinuumRip"),
	BLACKHOLE("BlackHole"),

	//other
	QUASAR("Quasar"),
	WORMHOLE("Wormhole");

	private String typeName;

	AnomalyType(String typeName) {
		this.typeName = typeName;
	}
	public String getName() {
		return typeName;
	}
}
