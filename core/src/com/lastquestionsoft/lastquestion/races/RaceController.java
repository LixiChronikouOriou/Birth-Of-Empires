package com.lastquestionsoft.lastquestion.races;

import java.util.Iterator;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.ArrayMap;
import com.badlogic.gdx.utils.ObjectMap;
import com.badlogic.gdx.utils.ObjectMap.Entry;
import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;
import com.lastquestionsoft.lastquestion.GamePreferences;
import com.lastquestionsoft.lastquestion.ResourceManager;
import com.lastquestionsoft.lastquestion.utils.IntPoint;

public class RaceController {
	private ArrayMap<String, Race> races;
	private ArrayMap<String, Major> majors;
	private ObjectMap<String, Minor> minors;
	private ResourceManager resourceManager;
	public RaceController(ResourceManager res){
		resourceManager = res;
		races = new ArrayMap<String, Race>(false, 16, String.class, Race.class);
		majors = new ArrayMap<String, Major>(false, 6, String.class, Race.class);
		minors = new ObjectMap<String, Minor>();
	}
	public Race getRace(String race) {
		if(races.containsKey(race))
			return races.get(race);
		return null;
	}
	public ArrayMap<String, Race> getRaces() {
		return races;
	}
	public ArrayMap<String, Major> getMajors() {
		return majors;
	}
	public ObjectMap<String, Minor> getMinors() {
		return minors;
	}
	public boolean Init() {
		if((InitMajors() & InitMinors()) == false)
			return false;
		return true;
	}
	public void ReInit() {
		races.clear();
		majors.clear();
		minors.clear();
		Init();
	}
	private boolean InitMajors() {
		FileHandle handle = Gdx.files.internal("data/races/majorraces.txt");
		int infoCount = 29;
		String version;
		String content = handle.readString();
		String[] input = content.split("\n");
		if(input.length != 0) {
			int startPos = 0;
			version = input[startPos++];
			while(startPos < input.length) {
				Major newMajor = new Major(resourceManager);
				startPos = newMajor.create(input, startPos);
				if((startPos-1) % infoCount != 0) {
					System.out.println("Error in majorraces.txt");
					return false;
				}
				newMajor.setHumanPlayer(newMajor.getRaceId().equals(GamePreferences.playerRace));
				if(races.containsKey(newMajor.getRaceId()))
					System.out.println("Error in majorraces.txt, the race-ID exists twice");
				else {
					races.put(newMajor.getRaceId(), newMajor);
					majors.put(newMajor.getRaceId(), newMajor);
				}
			}
		}
		return true;
	}
	private boolean InitMinors() {
		FileHandle handle = Gdx.files.internal("data/races/minorraces.txt");
		int infoCount = 14;
		String version;
		String content = handle.readString();
		String[] input = content.split("\n");
		if(input.length != 0) {
			int startPos = 0;
			version = input[startPos++];
			while(startPos < input.length) {
				Minor newMinor = new Minor(resourceManager);
				startPos = newMinor.create(input, startPos);
				if((startPos-1) % infoCount != 0) {
					System.out.println("Error in minorraces.txt");
					return false;
				}
				if(races.containsKey(newMinor.getRaceId()))
					System.out.println("Error in minorraces.txt, the race-ID exists twice");
				else {
					races.put(newMinor.getRaceId(), newMinor);
					minors.put(newMinor.getRaceId(), newMinor);
				}
			}
		}
		return true;
	}

	/**
	 * Returns the minor race which inhabits a certain sector
	 * @param homeSector
	 * @return
	 */
	public Minor getMinorRace(String homeSector) {
		for(Iterator<Entry<String, Race>> iter = races.entries().iterator(); iter.hasNext(); ) {
			Entry<String, Race> e = iter.next();
			if(e.value.isMinor() && (e.value.getHomeSystemName().equals(homeSector)))
				return (Minor) e.value;
		}
		return null;
	}
	public void RemoveRace(String raceID) {
		Race r = races.get(raceID);
		if(r.isMajor())
			majors.removeKey(raceID);
		else
			minors.remove(raceID);
		IntPoint coord = r.getCoordinates();
		if(!coord.equals(new IntPoint(-1, -1)))
			resourceManager.getUniverseMap().getStarSystemAt(coord.x, coord.y).setHomeOf("");
		//TODO:  resetdiplomacyAI
		races.removeKey(raceID);
	}
    public Major getPlayerRace() {
        return (Major)races.get(GamePreferences.playerRace);
    }
	public void saveRaceController(Kryo kryo, Output output) {
		kryo.writeObject(output, races);
	}
	@SuppressWarnings("unchecked")
	public void loadRaceController(Kryo kryo, Input input) {
		races.clear();
		races = kryo.readObject(input, ArrayMap.class);
		minors.clear();
		majors.clear();
		for(Iterator<Entry<String, Race>> iter = races.entries().iterator(); iter.hasNext();) {
			Entry<String, Race> e = iter.next();
			e.value.setResourceManager(resourceManager);
			if(e.value.isMajor())
				majors.put(e.key, (Major)e.value);
			else
				minors.put(e.key, (Minor)e.value);
		}
	}
}
