package com.lastquestionsoft.lastquestion.universemap;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ArrayMap;
import com.lastquestionsoft.lastquestion.GamePreferences;
import com.lastquestionsoft.lastquestion.utils.StarNameGenerator;

public class StarSystem extends Entity {
	private Vector2	coordinates;
	private Star star;
	private Array<Planet> planets;
	private Array<Fleet> fleets;
	private ArrayMap<OrbitalBuilding, Integer> orbitalBuildings;
	private Race territoryOwner;
	private double influence;

	public StarSystem(String name, Vector2 position) {
		super(name);
		this.coordinates = position;
		territoryOwner = null;
		influence = 0;
		orbitalBuildings = new ArrayMap<OrbitalBuilding, Integer>();
	}
	public void createStar(StarType type, StarNameGenerator generator) {
		star = new Star(type, generator.getNewName());
		planets = new Array<Planet>();
		int numplanets = 2 + (int)((type.getMaxPlanets() - 1)*Math.random()); // every star should have at least a couple of planets
		for(int i = 0; i < numplanets; i++) {
			Planet p = new Planet(7, PlanetType.getNewPlanetOnChance()); //TODO: set characteristics
			planets.add(p);
		}
	}
	public boolean hasStar() {
		return (star != null);
	}
	public Star getStar() {
		return star;
	}
	public boolean isInhabited() {
		for(int i = 0; i < planets.size; i++) {
			if(planets.get(i).isInhabited())
				return true;
		}
		return false;
	}
	public void setTerritoryOwner(Race r) {
		territoryOwner = r;
	}
	public Race getTerritoryOwner() {
		return territoryOwner;
	}
	public Array<Planet> getPlanets() {
		return planets;
	}
	public Array<Fleet> getFleets() {
		return fleets;
	}
	public Vector2 getCenterCoordinates() {
		return new Vector2(coordinates.x + GamePreferences.spriteSize / 2, coordinates.y + GamePreferences.spriteSize / 2);
	}
	public double getInfluence() {
		return influence;
	}
	public void calcInfluence() {
		// TODO: calculate influence score based on buildings
		if(territoryOwner != null)
			influence = 1;
	}
	public void build(OrbitalBuilding building) {
		if(!orbitalBuildings.containsKey(building)) {
			orbitalBuildings.put(building, 1);
		} else {
			orbitalBuildings.setValue(orbitalBuildings.indexOfKey(building), orbitalBuildings.get(building) + 1);
		}
	}
	public boolean demolish(OrbitalBuilding building) {
		if(orbitalBuildings.containsKey(building)) {
			Integer total = orbitalBuildings.get(building);
			int index = orbitalBuildings.indexOfKey(building);
			if(total > 1)
				orbitalBuildings.setValue(index, orbitalBuildings.get(building) + 1);
			else
				orbitalBuildings.removeIndex(index);
		}
		return false;
	}
}