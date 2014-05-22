package com.lastquestionsoft.lastquestion.universemap;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.lastquestionsoft.lastquestion.GamePreferences;
import com.lastquestionsoft.lastquestion.utils.ShapeReader;
import com.lastquestionsoft.lastquestion.utils.StarNameGenerator;

public class UniverseMap {
	private final Array<StarSystem> starSystems;
	private final Array<Race> races;
	private final StarNameGenerator starNameGenerator;
	private final UniverseRenderer renderer;

	public UniverseMap(UniverseRenderer renderer) {
		this.renderer = renderer;
		starSystems = new Array<StarSystem>();
		races = new Array<Race>();
		starNameGenerator = new StarNameGenerator();

		do{
			generateSectors();
			initMajorRaces(RaceType.HUMANS); //index of the player's race
		} while (races.size != GamePreferences.numMajorRaces);
		initMinorRaces();
		//TODO: add anomalies

	}
	public StarSystem getStarSystemAt(int x, int y) {
		return starSystems.get(y + x*GamePreferences.gridSize);
	}
	private void generateSectors() {
		int[][] shape = ShapeReader.getShapeFromFile("data/galaxy/shapes/spiral.png");
		// first generate sectors with stars in them
		for(int i = 0; i < GamePreferences.gridSize; i++)
			for(int j = 0; j < GamePreferences.gridSize; j++) {
				StarSystem st = new StarSystem("Sector at " + i + "," + j, new Vector2(i,j));
				int weight = (int) (Math.random()*100) + 1; // number between 1 and 100
				if( (shape[i][j] == 1) && (GamePreferences.starDensity / weight >= 1) ) {
					st.createStar(StarType.getNewStarOnChance(), starNameGenerator);
				}
				//System.out.println(i*GamePreferences.gridSize + j);
				starSystems.add(st);
			}
	}
	private void initMajorRaces(RaceType playerRace) {
		int numslices = GamePreferences.numMajorRaces * 2 - 1;
		for(int k = 0; k < numslices; k++) {
			if(k%2 == 0) {
				Array<StarSystem> homeSystemCandidates;
				homeSystemCandidates = new Array<StarSystem>();
				RaceType rt = RaceType.values()[k/2];
				Race r = new Race(rt.getName(), rt, (rt==playerRace), rt.getColor()); // first race is the player's race
				for(int i = GamePreferences.gridSize*k/numslices;
						i < Math.round((float)GamePreferences.gridSize * (k + 1)/numslices); i++)
					for(int j = 0; j < GamePreferences.gridSize; j++) {
						StarSystem st = starSystems.get(i*GamePreferences.gridSize + j);
						if(st.getPlanets() != null && st.getPlanets().size != 0 && (st.getStar().starType.getHazardLevel() == 0)) {
							homeSystemCandidates.add(st);
						}
					}
				if(homeSystemCandidates.size != 0) {
					StarSystem homeSystem = homeSystemCandidates.get((int)(Math.random()*(homeSystemCandidates.size)));
					homeSystem.getPlanets().get(0).colonize(r, 10.0); //TODO: choose different planet than 0
					homeSystem.setTerritoryOwner(r);
					//System.out.println(homeSystem.getStar().name + ": " +r.name);
				} else  {
					starSystems.clear();
					races.clear();
					starNameGenerator.reset();
					return;
				}
				races.add(r);
			}
		}
	}
	private void initMinorRaces() {
		for(int k = 0; k < GamePreferences.numMinorRaces; k++) {
			Race r = new Race("MinorRace " + k, RaceType.MINORS);
			Array<StarSystem> homeSystemCandidates;
			homeSystemCandidates = new Array<StarSystem>();
			for(int i = 0; i < GamePreferences.gridSize; i++)
				for(int j = 0; j < GamePreferences.gridSize; j++) {
					StarSystem st = starSystems.get(i*GamePreferences.gridSize + j);
					if(st.getPlanets() != null && st.getPlanets().size != 0 && !st.isInhabited()) {
						homeSystemCandidates.add(st);
					}
				}
			if(homeSystemCandidates.size != 0) {
				StarSystem homeSystem = homeSystemCandidates.get((int)(Math.random()*(homeSystemCandidates.size)));
				homeSystem.getPlanets().get(0).colonize(r, 10.0); //TODO: choose different planet than 0
				homeSystem.setTerritoryOwner(r);
				//System.out.println(r.name + ": " + homeSystem.name);
				races.add(r);
			}
		}
	}
	public Array<Race> getRaces() {
		return races;
	}
	public void processTurn() {
		renderer.updateScreen();
	}
	private boolean isInGrid(int x, int y) {
		return x >= 0 && x < GamePreferences.gridSize && y >=0 && y < GamePreferences.gridSize;
	}
	private void influenceAdjacents(int x, int y) {
		for(int i = -1; i <= 1; i++)
			for(int j = -1; j <= 1; j++)
				if(isInGrid(x + i, y + j)) {
					StarSystem ss = starSystems.get(i*GamePreferences.gridSize + j);

				}
	}
	public void calculateTerritory() {
		for(int i = 0; i < GamePreferences.gridSize; i++)
			for(int j = 0; j < GamePreferences.gridSize; j++) {
				StarSystem ss = starSystems.get(i*GamePreferences.gridSize + j);
				if(ss.isInhabited()) {
					Race race = ss.getTerritoryOwner();
					if(race != null && race.isMajorRace()){
						influenceAdjacents(i, j);
					}
				}
			}
	}
}
