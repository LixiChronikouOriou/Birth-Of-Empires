package com.lastquestionsoft.lastquestion;

import com.badlogic.gdx.Gdx;
import com.lastquestionsoft.lastquestion.constants.ViewTypes;
import com.lastquestionsoft.lastquestion.general.StringDB;
import com.lastquestionsoft.lastquestion.ui.mainmenu.MainMenu;

public class LastQuestion extends ScreenManager {
	@Override
	public void create() {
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