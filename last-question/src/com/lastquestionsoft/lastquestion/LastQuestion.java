package com.lastquestionsoft.lastquestion;

import com.badlogic.gdx.Game;
import com.lastquestionsoft.lastquestion.mainmenu.MainMenu;

public class LastQuestion extends Game {
	
	@Override
	public void create() {
		//initialize preferences
		setScreen(new MainMenu(this));
	}

}