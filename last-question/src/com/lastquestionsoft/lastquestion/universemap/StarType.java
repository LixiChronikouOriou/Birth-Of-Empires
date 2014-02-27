package com.lastquestionsoft.lastquestion.universemap;

public enum StarType {
	GREEN_STAR("green", 5, 2, 1),
	RED_STAR("red", 6, 1, 2),
	BLUE_STAR("blue", 3, 2, 1),
	ORANGE_STAR("orange", 7, 0, 2),
	VIOLET_STAR("violet", 2, 2, 1),
	WHITE_STAR("white", 2, 3, 1),
	YELLOW_STAR("yellow", 9, 0, 2);	
		
	private String typeName; //name of the star in the texture pack
	private int maxPlanets;  //between 0-8
	private int hazardLevel; //between 0-5, hazard level 0 means hospitable sun,
							 //1 means barren and ocean planets are more likely,
							 //2 means all planets are barren,
							 //3 no habitable planets can exist
	private int frequency;  // 2 very frequent, 1 less frequent
	private int total_frequency;
	
	StarType(String typeName, int maxPlanets, int hazardLevel, int frequency) {
		this.typeName = typeName;
		this.maxPlanets = maxPlanets;
		this.hazardLevel = hazardLevel;
		this.frequency = frequency;
		this.total_frequency += frequency;
	}	
	public String getName() {
		return "star_"+typeName;
	}
	public String getSunName(){
		return "sun_"+typeName;
	}
	public int getMaxPlanets() {
		return maxPlanets;
	}
	public int getHazardLevel() {
		return hazardLevel;
	}
	public int getFrequency() {
		return frequency;
	}
	public static StarType getNewStarOnChance() {
		StarType rv = StarType.GREEN_STAR;
		double currentMaxChance = 0;
		for(StarType st: StarType.values()) {		
			double chance = Math.random()*((double)st.frequency/(double)st.total_frequency);
			if(chance > currentMaxChance) {
				currentMaxChance = chance;
				rv = st;
			}
		}
		return rv;
	}
}
