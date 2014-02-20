package com.lastquestionsoft.lastquestion;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.lastquestionsoft.lastquestion.mainmenu.MainMenu;

public class LastQuestion extends Game {
	
	@Override
	public void create() {		
		//initialize preferences
		switch(Gdx.app.getType()) {
			case Android:
				GamePreferences.maxGridSize = 50; //override initial value
				break;
			default:
				break;			
		}
		setScreen(new MainMenu(this));
	}

}