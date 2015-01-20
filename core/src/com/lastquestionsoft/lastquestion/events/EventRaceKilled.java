package com.lastquestionsoft.lastquestion.events;

import com.lastquestionsoft.lastquestion.ResourceManager;

public class EventRaceKilled extends EventScreen {
	private String killedRace;
	private String killedRaceName;
	private String killedRaceImage;
	public EventRaceKilled(ResourceManager game, String killedRace, String killedRaceName, String killedRaceImage) {
		super(game, "RaceKilled");
		this.killedRace = killedRace;
		this.killedRaceName = killedRaceName;
		this.killedRaceImage = killedRaceImage;
		type = EventScreenType.EVENT_SCREEN_TYPE_RACE_KILLED;
	}
	@Override
	public void show() {
		//TODO: implement
	}
}
