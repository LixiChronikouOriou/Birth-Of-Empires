package com.lastquestionsoft.lastquestion.universemap;

public enum PlanetType {
	EARTH_LIKE_PLANET("ep"),
	OCEANIC_PLANET("op"),
	GAS_GIANT("gg");
	
	private String typeName; //name of the planet in the texture pack
	PlanetType(String typeName) {
		this.typeName = typeName;
	}
	public String getPlanetTypeName() {
		return "planet_" + typeName;
	}
	public static PlanetType getNewPlanetOnChance() {
		return PlanetType.values()[(int) (Math.random() * PlanetType.values().length)];
	}
}
