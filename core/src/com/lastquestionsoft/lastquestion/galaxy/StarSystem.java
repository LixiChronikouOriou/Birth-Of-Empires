package com.lastquestionsoft.lastquestion.galaxy;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.lastquestionsoft.lastquestion.GamePreferences;
import com.lastquestionsoft.lastquestion.ResourceManager;
import com.lastquestionsoft.lastquestion.races.Race;
import com.lastquestionsoft.lastquestion.ships.Ships;
import com.lastquestionsoft.lastquestion.utils.IntPoint;

public class StarSystem extends Sector {
	private Array<Ships> fleets;
	private Race territoryOwner;

	public StarSystem(String name, IntPoint position, ResourceManager res) {
		super(res);
		this.name = name;
		this.coordinates = position;
		territoryOwner = null;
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