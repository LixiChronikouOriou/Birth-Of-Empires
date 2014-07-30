package com.lastquestionsoft.lastquestion.galaxy;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.lastquestionsoft.lastquestion.GamePreferences;
import com.lastquestionsoft.lastquestion.ResourceManager;
import com.lastquestionsoft.lastquestion.constants.StarType;
import com.lastquestionsoft.lastquestion.races.Race;
import com.lastquestionsoft.lastquestion.ships.Ships;
import com.lastquestionsoft.lastquestion.utils.StarNameGenerator;

public class StarSystem extends Sector {
	private Star star;
	private Array<Ships> fleets;
	private Race territoryOwner;

	public StarSystem(String name, Vector2 position, ResourceManager res) {
		super(res);
		this.name = name;
		this.coordinates = position;
		territoryOwner = null;
	}
	public void createStar(StarType type, StarNameGenerator generator) {
		star = new Star(type, generator.getNewName(), resourceManager);
		planets = new Array<Planet>();
		int numplanets = 2 + (int)((type.getMaxPlanets() - 1)*Math.random()); // every star should have at least a couple of planets
	}
	public boolean hasStar() {
		return (star != null);
	}
	public Star getStar() {
		return star;
	}
	public boolean isInhabited() {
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
	public Array<Ships> getFleets() {
		return fleets;
	}
	public Vector2 getCenterCoordinates() {
		return new Vector2(coordinates.x + GamePreferences.spriteSize / 2, coordinates.y + GamePreferences.spriteSize / 2);
	}
}