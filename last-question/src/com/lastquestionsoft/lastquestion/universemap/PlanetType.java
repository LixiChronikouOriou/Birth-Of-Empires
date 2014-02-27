package com.lastquestionsoft.lastquestion.universemap;

public enum PlanetType {
	EARTH_LIKE_PLANET("EP"),
	OCEANIC_PLANET("OP");
	
	private String typeName; //name of the planet in the texture pack
	PlanetType(String typeName) {
		this.typeName = typeName;
	}
}
