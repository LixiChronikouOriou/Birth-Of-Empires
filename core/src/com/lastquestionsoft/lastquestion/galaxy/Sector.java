package com.lastquestionsoft.lastquestion.galaxy;

import java.util.Arrays;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Array;
import com.lastquestionsoft.lastquestion.GamePreferences;
import com.lastquestionsoft.lastquestion.ResourceManager;
import com.lastquestionsoft.lastquestion.constants.PlanetSize;
import com.lastquestionsoft.lastquestion.constants.PlanetType;
import com.lastquestionsoft.lastquestion.constants.PlanetZone;
import com.lastquestionsoft.lastquestion.constants.ResourceTypes;
import com.lastquestionsoft.lastquestion.constants.StarType;
import com.lastquestionsoft.lastquestion.races.Minor;
import com.lastquestionsoft.lastquestion.races.Race;
import com.lastquestionsoft.lastquestion.utils.Pair;

public class Sector extends MapTile {
	protected Array<Planet> planets;
	protected String colonyOwner;
	private StarType starType;
	protected Race homeOf;

	public Sector(ResourceManager res) {
		this(-1, -1, res);
	}
	public Sector(int x, int y, ResourceManager res) {
		super(x, y, res);
		colonyOwner = "";
		starType = null;
		homeOf = null;
		planets = new Array<Planet>(false, 9, Planet.class);
	}
	@Override
	public void reset(boolean callUp) {
		planets.clear();
		colonyOwner = "";
		starType = null;
		homeOf = null;
		if(callUp)
			super.reset(true);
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
		if((!ownerID.equals("")) && (!ownerID.equals(race)))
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
		Arrays.fill(res, false);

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
		if(raceId.equals("")) {
			homeOf = null;
			return;
		}
		homeOf = resourceManager.getRaceController().getRace(raceId);
	}
	public void generateSector(int sunProb, int minorProb) {
		if(isSunSystem())
			return;

		if(((int)(Math.random()*100)) >= (100 - sunProb)) {
			setSunsystem(true);
			boolean isMinor = ((int)(Math.random()*100)) >= (100 - minorProb);
			Pair<String, Boolean> p = resourceManager.getStarNameGenerator().getNextRandomSectorName(coordinates, isMinor);
			name = p.getFirst();
			isMinor = p.getSecond();
			if(isMinor) {
				homeOf = resourceManager.getRaceController().getMinorRace(name);
			}
			if(isMinor){
				float currentInhabs = 0.0f;
				int random = (int)(Math.random()*3) + 1;
				do {
					createPlanets();
					currentInhabs = getCurrentInhabitants();
					if(currentInhabs > 20.0f)
						break;
					if(currentInhabs > 0.0f) {
						float maxInhabs = 0.0f;
						for(int i = 0; i < planets.size; i++)
							maxInhabs += planets.get(i).getMaxInhabitants();
						if(maxInhabs > (40.0f + random * 7))
							break;
					}
				} while (currentInhabs <= (15.0f / random));
			} else {
				// no minors in the sector
				createPlanets();
			}
		}
	}

	void createPlanets() {
		createPlanets("");
	}
	private void createMajorRacePlanets(String majorID) {
		FileHandle handle = Gdx.files.internal("data/races/majorplanets.txt");
		String input = handle.readString();
		String[] data = input.split("\n");
		for(int i = 0; i < data.length; i++)
			data[i] = data[i].trim();
		int index = 0;
		while(!data[index].equals(majorID))
			index++;
		index++; //skip name
		starType = StarType.fromInt(Integer.parseInt(data[index++]));
		int numPlanets = Integer.parseInt(data[index++]);
		for(int i = 0; i < numPlanets; i++) {
			Planet p = new Planet();
			p.setName(data[index++]);
			p.setType(PlanetType.fromInt(Integer.parseInt(data[index++])));
			index++; // 2 is???
			float maxInhabitants = Integer.parseInt(data[index++])/1000;
			p.setMaxInhabitants(maxInhabitants);
			float currentInhabitants = Integer.parseInt(data[index++])/1000;
			p.setCurrentInhabitants(currentInhabitants);
			index++; index++; // 5&6 unknown data
			p.setSize(PlanetSize.fromInt(Integer.parseInt(data[index++])));
			p.setPlanetGrowth();
			p.setGraphicType((int)(Math.random()*PlanetType.GRAPHICNUMBER.getType()));
			index++; // 8 is???
			p.setBoni(Integer.parseInt(data[index++]) != 0,
					Integer.parseInt(data[index++]) != 0,
					Integer.parseInt(data[index++]) != 0,
					Integer.parseInt(data[index++]) != 0,
					Integer.parseInt(data[index++]) != 0,
					Integer.parseInt(data[index++]) != 0,
					Integer.parseInt(data[index++]) != 0,
					Integer.parseInt(data[index++]) != 0);
			p.setStartTerraformPoints(Integer.parseInt(data[index++]));
			p.setHasIndividualGraphic(true);
			planets.add(p);
		}
	}
	public void createPlanets(String majorID) {
		planets.clear();
		if(isSunSystem()) {
			starType = StarType.getNewStarOnChance();
			if(!majorID.equals("")) {
				createMajorRacePlanets(majorID);
			} else {
				int sizeCounter = 0;
				int upperLimit = GamePreferences.planetsInStarSystems;
				// three times random, so that the average is more often then too few or too many planets
				int number = (int)((Math.random()*upperLimit+1 + Math.random()*upperLimit+1 + Math.random()*upperLimit+1 + 1) / 3);
				PlanetZone zone = PlanetZone.HOT;
				// what zone should we begin with to place planets?
				int random = (int)(Math.random()*10);
				if(random == 0)
					zone = PlanetZone.COOL;
				else if (random < 3)
					zone = PlanetZone.TEMPERATE;

				for(int i = 0; i < number; i++) {
					Planet p = new Planet();
					boolean hasMinor = (getMinorRace() != null);
					zone = p.Create(name, zone, i, hasMinor);
					planets.add(p);

					// don't generate too many large planets as they won't fit into the view
					if(p.getSize().getSize() <= 1)
						sizeCounter++;
					else
						sizeCounter += 2;
					if(sizeCounter > 10)
						break;
				}

			}
		}
	}

}
