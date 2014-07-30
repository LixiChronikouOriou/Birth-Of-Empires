package com.lastquestionsoft.lastquestion.galaxy;

import com.badlogic.gdx.utils.Array;
import com.lastquestionsoft.lastquestion.ResourceManager;
import com.lastquestionsoft.lastquestion.constants.ResourceTypes;
import com.lastquestionsoft.lastquestion.constants.StarType;
import com.lastquestionsoft.lastquestion.races.Minor;
import com.lastquestionsoft.lastquestion.races.Race;

public class Sector extends MapTile {
	protected Array<Planet> planets;
	protected String colonyOwner;
	private StarType starType;
	protected Race homeOf;

	public Sector(ResourceManager res) {
		this(-1, -1, res);
	}
	public Sector(float x, float y, ResourceManager res) {
		super(x, y, res);
		planets = new Array<Planet>(false, 9, Planet.class);
		reset(false);
	}
	@Override
	public void reset(boolean callUp) {
		planets.clear();
		colonyOwner = "";
		starType = StarType.YELLOW_STAR;
		homeOf = null;
		if(callUp)
			super.reset();
	}
	/**
	 * In the beginning of each turn we have to set the isStationBuild to false, later
	 * if ships make actions these will be corrected.
	 */
	public void ClearAllPoints(boolean callUp) {
		// Function should be called in the beginning of each turn!!! If no station is built
		// then we can set the used points to null

		//if the planet is terraformed, we set it to false here for now
		for(Planet p : planets)
			p.setIsTerraForming(false);

		if(callUp) {
			super.clearAllPoints();
		}
	}
	public String getColonyOwner() {
		return colonyOwner;
	}
	public StarType getStarType() {
		return starType;
	}
	public Minor getMinorRace() {
		if((homeOf != null) && homeOf.isMinor())
			return (Minor)homeOf;
		return null;
	}
	public boolean isColonizable(String race) {
		if((owner != null) && (owner.getRaceId() != race))
			return false;

		for(Planet p: planets)
			if(p.isColonizable())
				return true;
		return false;
	}
	public Race isHomeOf() {
		return homeOf;
	}
	public String homeOfID() {
		if(homeOf == null)
			return "";
		return homeOf.getRaceId();
	}
	public int getNumberOfPlanets() {
		return planets.size;
	}
	public Planet getPlanet(int index) {
		return planets.get(index);
	}
	public float getCurrentInhabitants() {
		float currentInhabitants = 0.0f;
		for(Planet p : planets)
			currentInhabitants += p.getCurrentInhabitants();
		return currentInhabitants;
	}
	public boolean[] getAvailableResources() {
		return getAvailableResources(true);
	}
	public boolean[] getAvailableResources(boolean onlyColonized) {
		boolean[] res = new boolean[ResourceTypes.DERITIUM.getType() + 1];
		for(int i = 0; i < res.length; i++)
			res[i] = false;

		for(Planet p : planets) {
			if(!p.getIsHabitable())
				continue;

			if(onlyColonized && !p.getIsInhabited())
				continue;
			boolean[] exists = p.getAvailableResources();
			for(int r = ResourceTypes.TITAN.getType(); r <= ResourceTypes.DERITIUM.getType(); r++)
				res[r] |= exists[r];
		}
		return res;
	}
	public void setColonyOwner(String owner) {
		colonyOwner = owner;
	}
	public void setHomeOf(String raceId) {
		if(raceId == "") {
			homeOf = null;
			return;
		}
		homeOf = resourceManager.getRaceController().getRace(raceId);
	}
	public void generateSector(int sunProb, int minorProb) {
		if(sunSystem)
			return;

		if(((int)Math.random()*100) >= (100 - sunProb)) {
			sunSystem = true;
			boolean isMinor = ((int)Math.random()*100) >= (100 - minorProb);
			// TODO: continue - > need name generator
		}
	}
}
