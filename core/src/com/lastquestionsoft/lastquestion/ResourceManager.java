package com.lastquestionsoft.lastquestion;

import com.badlogic.gdx.Game;
import com.lastquestionsoft.lastquestion.galaxy.UniverseMap;
import com.lastquestionsoft.lastquestion.races.RaceController;
import com.lastquestionsoft.lastquestion.utils.StarNameGenerator;

public abstract class ResourceManager extends Game {
	private RaceController raceController;
	private StarNameGenerator starNameGenerator;
	private UniverseMap universeMap;

	private boolean initialized;
	public ResourceManager() {
		initialized = false;
	}
	public void Init() {
		if(!initialized) {
			raceController = new RaceController(this);
			starNameGenerator = new StarNameGenerator();
			raceController.Init();
			universeMap = new UniverseMap(this);
		}
	}
	public RaceController getRaceController() {
		return raceController;
	}
	public StarNameGenerator getStarNameGenerator() {
		return starNameGenerator;
	}
	public UniverseMap getUniverseMap() {
		return universeMap;
	}
}
