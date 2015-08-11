package com.blotunga.bote;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.loaders.FileHandleResolver;
import com.blotunga.bote.constants.ViewTypes;
import com.blotunga.bote.general.StringDB;

public class BotE extends ScreenManager {
	public BotE() {
		this((FileHandleResolver)null);
	}
	public BotE(FileHandleResolver resolver) {
		super(resolver);
	}
	public BotE(String[] arg) {
		super(arg);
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
		Thread th = new Thread(new Runnable() {
			@Override
			public void run() {
				StringDB.Init();
				Init(); // initializes the ResourceManager
			}
		});
		th.run();
		setView(ViewTypes.MAIN_MENU, true);
	}
	@Override
	public void dispose() {
		saveGameSettings();
		super.dispose();
	}
}