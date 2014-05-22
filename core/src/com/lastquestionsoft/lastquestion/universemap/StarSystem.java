package com.lastquestionsoft.lastquestion.universemap;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ObjectMap;
import com.lastquestionsoft.lastquestion.utils.StarNameGenerator;

public class StarSystem extends Entity {
	private Vector2	coordinates;
	private Star star;
	private Array<Planet> planets;
	private Array<Fleet> fleets;
	private ObjectMap<OrbitalBuilding, Integer> orbitalBuildings;
	private Race territoryOwner;

	public StarSystem(String name, Vector2 position) {
		super(name);
		this.coordinates = position;
		territoryOwner = null;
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
	public Vector2 getCoordinates() {
		return coordinates;
	}
}