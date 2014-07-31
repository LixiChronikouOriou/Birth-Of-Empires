package com.lastquestionsoft.lastquestion.galaxy;

import java.util.Iterator;

import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ArrayMap;
import com.badlogic.gdx.utils.ObjectMap;
import com.badlogic.gdx.utils.ObjectMap.Entry;
import com.lastquestionsoft.lastquestion.GamePreferences;
import com.lastquestionsoft.lastquestion.races.Major;
import com.lastquestionsoft.lastquestion.races.Minor;
import com.lastquestionsoft.lastquestion.races.Race;
import com.lastquestionsoft.lastquestion.utils.IntPoint;
import com.lastquestionsoft.lastquestion.utils.ShapeReader;
import com.lastquestionsoft.lastquestion.utils.StarNameGenerator;

public class UniverseMap {
	private final Array<StarSystem> starSystems;
	private final UniverseRenderer renderer; ///< this extends the resourceManager so it's safe to use

	public UniverseMap(UniverseRenderer renderer) {
		this.renderer = renderer;
		starSystems = new Array<StarSystem>(false, GamePreferences.gridSizeX * GamePreferences.gridSizeY);

		prepareData();
	}
	private void prepareData() {
		if(!GamePreferences.gameLoaded)
		{
			if(GamePreferences.seeAllofMap) {
				// all maps should know if eachother
				ArrayMap<String, Race> races = renderer.getResourceManager().getRaceController().getRaces();
				for(Iterator<Entry<String, Race>> iter = races.entries().iterator(); iter.hasNext();) {
					Entry<String, Race> e1 = iter.next();
					for(int i = 0; i < races.size; i++) {
						String secondRaceId = races.getKeyAt(i);
						Race secondRace = races.getValueAt(i);
						if((e1.key != secondRaceId) && (e1.value.isMajor()) && (secondRace.isMajor())) {
							e1.value.setIsRaceContacted(secondRaceId, true);
						}
					}
				}
			}
			// TODO: ships, buildings, troops, morale
			generateSectors();

		} else {
			// TODO: set player race
		}
	}

	public StarSystem getStarSystemAt(int x, int y) {
		return starSystems.get(y + x*GamePreferences.gridSizeY);
	}
	private void generateSectors() {
		int[][] shape = new int[GamePreferences.gridSizeX][GamePreferences.gridSizeY];
		if(GamePreferences.generateFromShape){
			shape = ShapeReader.getShapeFromFile("data/galaxy/shapes/spiral.png");
		} else {
			for(int i = 0; i < GamePreferences.gridSizeX; i++)
				for(int j = 0; i < GamePreferences.gridSizeY; j++)
					shape[i][j] = 1;
		}
		// first generate sectors with stars in them
		for(int i = 0; i < GamePreferences.gridSizeX; i++)
			for(int j = 0; j < GamePreferences.gridSizeY; j++) {
				StarSystem st = new StarSystem("Sector at " + i + "," + j, new IntPoint(i,j), renderer.getResourceManager());
				starSystems.add(st);
			}
		ArrayMap<String, Major> majors = renderer.getResourceManager().getRaceController().getMajors();

		// minimum distance between homesystems of major races
		int minDiff = (int)Math.sqrt((double)GamePreferences.gridSizeX * GamePreferences.gridSizeY)/2+2 - majors.size;
		// minimum 4 squares distance
		minDiff = Math.max(minDiff, 4);
		ObjectMap<String, IntPoint> raceCoordinates = new ObjectMap<String, IntPoint>();
		int stopAt = Math.max((GamePreferences.gridSizeX * GamePreferences.gridSizeY / 4), 20);
		for(int i = 0; i < majors.size;) {
			String currentRaceId = majors.getKeyAt(i);
			boolean restart = false;
			int count = 0;
			IntPoint coord;
			do {
				coord = new IntPoint((int)(Math.random() * GamePreferences.gridSizeX),  (int)(Math.random() * GamePreferences.gridSizeY));

				if(shape[coord.x][coord.y] == 0) {
					coord = new IntPoint(-1, -1);
					continue;
				}

				for(int j = 0; j < i; j++) {
					IntPoint theirCoord = raceCoordinates.get(majors.getKeyAt(j));
					if( (Math.abs(coord.x - theirCoord.x) < minDiff &&
						Math.abs(coord.y - theirCoord.y) < minDiff) ) {
						coord = new IntPoint(-1, -1);
						break;
					}
				}
				if(++count > stopAt)
					restart = true;
			} while(coord.equals(new IntPoint(-1, -1)) && restart == false);

			raceCoordinates.put(currentRaceId, coord);
//			System.out.println(currentRaceId + ":" + coord.x + "-" + coord.y);
			i++;
			if(restart) {
				raceCoordinates.clear();
				i = 0;
			}
		}

		ObjectMap<String, Minor> minors = renderer.getResourceManager().getRaceController().getMinors();
		Array<String> minorRaceSystemNames = new Array<String>();
		for(Iterator<Entry<String, Minor>> iter = minors.entries().iterator(); iter.hasNext();){
			Entry<String, Minor> e = iter.next();
			if(!e.value.isAlien())
				minorRaceSystemNames.add(e.value.getHomeSystemName());
		}

		StarNameGenerator gen = renderer.getResourceManager().getStarNameGenerator();
		gen.InitMinorRacesNames(minorRaceSystemNames);

		if(GamePreferences.generateFromShape)
			GamePreferences.starDensity = Math.min(GamePreferences.starDensity, 100);

		for(Iterator<Entry<String, Major>> iter = majors.entries().iterator(); iter.hasNext(); ){
			Entry<String, Major> e = iter.next();
			Major race = e.value;
			IntPoint raceCoord = raceCoordinates.get(e.key);
			StarSystem system = getStarSystemAt(raceCoord.x, raceCoord.y);

			system.setHomeOf(e.key);
			system.setName(race.getHomeSystemName());
			race.setRaceCoordinates(raceCoord);
			system.setSunsystem(true);
			system.setFullKnown(e.key);
			system.setColonyOwner(e.key);
 			system.createPlanets(e.key);
 			//TODO:::----
		}
/*		int weight = (int) (Math.random()*100) + 1; // number between 1 and 100
		if( (shape[i][j] == 1) && (GamePreferences.starDensity / weight >= 1) ) {
			st.createStar(StarType.getNewStarOnChance(), );
		}
		//System.out.println(i*GamePreferences.gridSize + j);
*/
	}
	public void processTurn() {
		for(Iterator<Entry<String, Race>> iter = renderer.getResourceManager().getRaceController().getRaces().entries().iterator(); iter.hasNext(); ){
			Entry<String, Race> e = iter.next();
			//System.out.println(e.key + ":" + e.value.getCoordinates().x + "-" + e.value.getCoordinates().y);
		}
		renderer.updateScreen();
	}
	private boolean isInGrid(int x, int y) {
		return x >= 0 && x < GamePreferences.gridSizeX && y >=0 && y < GamePreferences.gridSizeY;
	}
}
