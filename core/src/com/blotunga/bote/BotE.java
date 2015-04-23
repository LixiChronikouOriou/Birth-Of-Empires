package com.blotunga.bote;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.loaders.FileHandleResolver;
import com.blotunga.bote.constants.ViewTypes;
import com.blotunga.bote.general.StringDB;

public class BotE extends ScreenManager {
	public BotE() {
		this(null);
	}
	public BotE(FileHandleResolver resolver) {
		super(resolver);
	}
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
	@Override
	public void dispose() {
		saveGameSettings();
		super.dispose();
	}
}