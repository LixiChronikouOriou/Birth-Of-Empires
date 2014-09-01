package com.lastquestionsoft.lastquestion.races;

import com.badlogic.gdx.utils.ObjectMap;
import com.lastquestionsoft.lastquestion.ResourceManager;
import com.lastquestionsoft.lastquestion.constants.PlayerRaces;
import com.lastquestionsoft.lastquestion.constants.RaceProperty;

public class Minor extends Race {
	// read from file
	private int technologicalProgress;
	private int corruptibility;
	private boolean spaceFlight;

	private boolean subjugated;
	ObjectMap<String, Integer> acceptance;

	public Minor() {
		this(null);
	}
	public Minor(ResourceManager res) {
		super(RaceType.RACE_TYPE_MINOR, res);
		acceptance = new ObjectMap<String, Integer>();
		technologicalProgress = 0;
		corruptibility = 0;
		spaceFlight = false;
		subjugated = false;
	}
	@Override
	public int create(String[] info, int pos) {
		raceID = info[pos++].trim().replaceFirst(":", "");
		homeSystem = raceID.toLowerCase();
		String firstLetter = homeSystem.substring(0, 1);
		homeSystem = homeSystem.replaceFirst(firstLetter, firstLetter.toUpperCase());
		name = info[pos++].trim();
		description = info[pos++].trim();
		graphicFile = info[pos++].trim();
		pos += 6;
		technologicalProgress = Integer.parseInt(info[pos++].trim());
		String raceProperties = info[pos++].trim();
		String[] racePropertyArray = raceProperties.split(",");
		for(int i = 0; i < racePropertyArray.length; i++) {
			RaceProperty prop = RaceProperty.NOTHING_SPECIAL;
			prop.setType(Integer.parseInt(racePropertyArray[i].trim()));
			setRaceProperty(prop, true);
		}

		spaceFlight = Integer.parseInt(info[pos++].trim()) == 0 ? false : true;
		corruptibility = Integer.parseInt(info[pos++].trim());
		shipNumber = PlayerRaces.MINORNUMBER.getType();
		//TODO: AI
		return pos;
	}

}
