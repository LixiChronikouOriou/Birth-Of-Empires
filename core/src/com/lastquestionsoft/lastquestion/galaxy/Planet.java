package com.lastquestionsoft.lastquestion.galaxy;

import java.util.Iterator;

import com.badlogic.gdx.utils.ArrayMap;
import com.badlogic.gdx.utils.ObjectMap;
import com.badlogic.gdx.utils.ObjectMap.Entry;
import com.lastquestionsoft.lastquestion.constants.PlanetType;
import com.lastquestionsoft.lastquestion.races.Race;

public class Planet {
	PlanetType type;
	ArrayMap<Race, Double> inhabitants; //key = race, value = number of inhabitants (millions)
	ObjectMap<PlanetaryBuilding, Integer> planetaryBuildings; //key = building type, value = number of buildings
	double population; //total population of planet
	int surfaceSize; //locations to build buildings on

	public Planet(int surfaceSize, PlanetType type) {
		population = 0.0;
		this.surfaceSize = surfaceSize;
		this.type = type;
	}
	public void colonize(Race race, double populationDelta) {
		modifyPopulation(race, populationDelta);
	}
	private void modifyPopulation(Race race, double populationDelta) {
		if(inhabitants == null)
			inhabitants = new ArrayMap<Race, Double>();
		if(!inhabitants.containsKey(race))
			inhabitants.put(race, populationDelta);
		else {
			double currentpop = inhabitants.get(race);
			currentpop += populationDelta;
			inhabitants.setValue(inhabitants.indexOfKey(race), currentpop);
		}
		population += populationDelta;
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
		inhabitants.clear();
		planetaryBuildings.clear();
		inhabitants = null;
		planetaryBuildings = null;
	}
	public PlanetType getType() {
		return type;
	}
	public boolean isInhabited() {
		return inhabitants != null;
	}
}
