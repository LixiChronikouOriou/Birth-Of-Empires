package com.lastquestionsoft.lastquestion.universemap;

public enum AnomalyType {
	NEUTRON_STAR("NeutronStar"),	
	MAGNETAR("Magnetar"),
	ELECTROSTATIC_NEBULA("MetNebula"),
	DEUTERIUM_NEBULA("DeutNebula"),
	QUASAR("Quasar"),
	BLACK_HOLE("BlackHole"),
	ENERGY_ABSORBING_NEBULA("ToriongasNebula"),
	GRAVITY_DISTORTION("GravDistortion"),
	RADIO_NEBULA("RadioNebula"),
	ION_STORM("Ionstorm"),
	CONTINUUM_RIP("ContinuumRip"),
	POLARIZING_NEBULA("BiNebula"),
	RADIO_PULSAR("RadioPulsar"),
	X_RAY_PULSAR("XRayPulsar"),
	WORMHOLE("Wormhole");

	private String typeName;
	
	AnomalyType(String typeName) {
		this.typeName = typeName;
	}	
	public String getName() {
		return typeName;
	}
}
