package com.lastquestionsoft.lastquestion.events;

import com.lastquestionsoft.lastquestion.ResourceManager;

public class EventGameOver extends EventScreen {

	public EventGameOver(ResourceManager game) {
		super(game, "GameOver");
		type = EventScreenType.EVENT_SCREEN_TYPE_GAME_OVER;
	}
	//TODO:
}