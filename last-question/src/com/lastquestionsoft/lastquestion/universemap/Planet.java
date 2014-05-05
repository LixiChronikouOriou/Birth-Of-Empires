package com.lastquestionsoft.lastquestion.universemap;

import com.badlogic.gdx.utils.ObjectMap;
import com.badlogic.gdx.utils.ObjectMap.Entry;

import java.util.Iterator;

public class Planet {
	Race controllingRace;
	PlanetType type;
	ObjectMap<Race, Double> inhabitants; //key = race, value = number of inhabitants (millions)
	ObjectMap<PlanetaryBuilding, Integer> planetaryBuildings; //key = building type, value = number of buildings
	ObjectMap<OrbitalBuilding, Integer> orbitalBuildings; // same as above
	double population; //total population of planet
	int surfaceSize; //locations to build buildings on
	
	public Planet(int surfaceSize, PlanetType type) {
		population = 0.0;
		this.surfaceSize = surfaceSize;
		this.type = type;
	}
	public void takeOver(Race race, double populationDelta) {
		controllingRace = race;
		if(inhabitants == null)
			inhabitants = new ObjectMap<Race, Double>();
		if(!inhabitants.containsKey(race))
			inhabitants.put(race, populationDelta);
		else {
			double currentpop = inhabitants.get(race, 0.0);
			inhabitants.remove(race);
			currentpop += populationDelta;
			inhabitants.put(race, currentpop);
		}
		population += populationDelta;
	}
	public void takeOver(Race race) {
		takeOver(race, 1.0);
	}
	public void modifyPopulation(double amount) {
		if(inhabitants != null) {
			double oldpopulation = population; // save total population value
			for(Iterator<Entry<Race,Double>> iter = inhabitants.entries().iterator(); iter.hasNext();) {
				Entry<Race, Double> e = iter.next();
				population -=  e.value; // this will be updated later
				e.value += (e.value/oldpopulation)*amount;
				if(e.value <= 0)
					iter.remove();
				else
					population += e.value; 
			}
			if(population <= 0) { //reset population
				resetPlanet();
			}
		}
	}
	private void resetPlanet(){
		population = 0.0;
		controllingRace = null;
		inhabitants.clear();
		planetaryBuildings.clear();
		orbitalBuildings.clear();
		inhabitants = null;
		planetaryBuildings = null;
		orbitalBuildings = null;		
	}
	public Race getContollingRace(){
		return controllingRace;
	}
	public PlanetType getType() {
		return type;
	}
}
