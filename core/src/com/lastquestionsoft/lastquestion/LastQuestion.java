package com.lastquestionsoft.lastquestion;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Gdx;
import com.lastquestionsoft.lastquestion.constants.ViewTypes;
import com.lastquestionsoft.lastquestion.general.StringDB;

public class LastQuestion extends ScreenManager {
	@Override
	public void create() {
		Gdx.app.setLogLevel(Application.LOG_DEBUG);
		super.create();
		//initialize preferences
		switch(Gdx.app.getType()) {
			case Android:
				Gdx.input.setCatchBackKey(true);
				break;
			default:
				break;
		}
		StringDB.Init();
		Init(); // initializes the ResourceManager
		setView(ViewTypes.MAIN_MENU, true);
		memInfo();
	}
}