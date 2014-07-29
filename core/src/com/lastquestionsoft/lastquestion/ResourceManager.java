package com.lastquestionsoft.lastquestion;

import com.badlogic.gdx.Game;
import com.lastquestionsoft.lastquestion.races.RaceController;

public abstract class ResourceManager extends Game {
	private RaceController raceController;
	public ResourceManager() {
		raceController = new RaceController();
	}
	public RaceController getRaceController() {
		return raceController;
	}
}
