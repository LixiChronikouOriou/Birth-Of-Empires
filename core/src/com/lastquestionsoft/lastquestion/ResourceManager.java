package com.lastquestionsoft.lastquestion;

import com.badlogic.gdx.Game;
import com.lastquestionsoft.lastquestion.races.RaceController;
import com.lastquestionsoft.lastquestion.utils.StarNameGenerator;

public abstract class ResourceManager extends Game {
	private RaceController raceController;
	private StarNameGenerator starNameGenerator;
	private boolean initialized;
	public ResourceManager() {
		initialized = false;
	}
	public void Init() {
		if(!initialized) {
			raceController = new RaceController(this);
			starNameGenerator = new StarNameGenerator();
		}
	}
	public RaceController getRaceController() {
		return raceController;
	}
	public StarNameGenerator getStarNameGenerator() {
		return starNameGenerator;
	}
}
