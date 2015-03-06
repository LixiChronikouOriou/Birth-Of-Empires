package com.lastquestionsoft.lastquestion.events;

import com.lastquestionsoft.lastquestion.ResourceManager;
import com.lastquestionsoft.lastquestion.constants.VictoryType;

public class EventVictory extends EventScreen {
	private String winnerRace;
	private VictoryType victoryType;

	public EventVictory(ResourceManager game, String winnerRace, VictoryType victoryType, String imgName) {
		super(game, imgName);
		this.winnerRace = winnerRace;
		this.victoryType = victoryType;
		type = EventScreenType.EVENT_SCREEN_TYPE_VICTORY;
	}
	//TODO:
}
