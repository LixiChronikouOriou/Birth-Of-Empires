package com.blotunga.bote;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Gdx;
import com.blotunga.bote.constants.ViewTypes;
import com.blotunga.bote.general.StringDB;

public class BotE extends ScreenManager {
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