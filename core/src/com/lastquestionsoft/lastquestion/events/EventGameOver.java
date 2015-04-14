package com.lastquestionsoft.lastquestion.events;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.utils.Align;
import com.lastquestionsoft.lastquestion.ResourceManager;
import com.lastquestionsoft.lastquestion.constants.GameConstants;
import com.lastquestionsoft.lastquestion.general.StringDB;

public class EventGameOver extends EventScreen {

	public EventGameOver(ResourceManager game) {
		super(game, "GameOver");
		type = EventScreenType.EVENT_SCREEN_TYPE_GAME_OVER;
	}
	@Override
	public void show() {
		super.show();
		if(game.getMusic() != null) {
			game.getMusic().stop();
			game.getMusic().dispose();
		}
		game.setMusic(Gdx.audio.newMusic(Gdx.files.internal("sounds/LosingTheme.ogg")));
		game.getMusic().play();

		headLine = StringDB.getString("GAMEOVER");
		Rectangle rect = GameConstants.coordsToRelative(0, 810, 1440, 70);
		headLineTable.setBounds((int)rect.x, (int)rect.y, (int)rect.width, (int)rect.height);
		headLineTable.clear();
		headLineTable.add(headLine, "hugeFont", normalColor);

		text = StringDB.getString("WE_LOST") + "\n" + StringDB.getString("OUR_EMPIRES_IS_ELIMINATED");
		rect = GameConstants.coordsToRelative(10, 445, 1420, 80);
		Label desc = new Label(text, skin, "hugeFont", normalColor);
		desc.setWrap(true);
		desc.setAlignment(Align.center);
		desc.setTouchable(Touchable.disabled);
		desc.setBounds((int)rect.x, (int)rect.y, (int)rect.width, (int)rect.height);
		stage.addActor(desc);
	}
}