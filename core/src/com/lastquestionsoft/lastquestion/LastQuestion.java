package com.lastquestionsoft.lastquestion;

import com.badlogic.gdx.Gdx;
import com.lastquestionsoft.lastquestion.general.StringDB;
import com.lastquestionsoft.lastquestion.mainmenu.MainMenu;

public class LastQuestion extends ScreenManager {
	@Override
	public void create() {
		super.create();
		//initialize preferences
		switch(Gdx.app.getType()) {
			case Android:
				GamePreferences.maxGridSize = 50; //override initial value
				break;
			default:
				break;
		}
		StringDB.Init();
		Init(); // initializes the ResourceManager
		getRaceController().Init();
		setScreen(new MainMenu(this));
	}
}