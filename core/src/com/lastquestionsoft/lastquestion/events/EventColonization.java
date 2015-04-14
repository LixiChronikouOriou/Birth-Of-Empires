package com.lastquestionsoft.lastquestion.events;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.utils.Align;
import com.lastquestionsoft.lastquestion.ResourceManager;
import com.lastquestionsoft.lastquestion.constants.GameConstants;
import com.lastquestionsoft.lastquestion.constants.SndMgrValue;

public class EventColonization extends EventScreen {

	public EventColonization(ResourceManager game, String headline, String text) {
		super(game, "Colonization", headline, text);
		type = EventScreenType.EVENT_SCREEN_TYPE_COLONIZATION;
	}
	@Override
	public void show() {
		super.show();
		game.getSoundManager().playSound(SndMgrValue.SNDMGR_MSG_CLAIMSYSTEM, playerRace.getPrefix());
		Rectangle rect = GameConstants.coordsToRelative(0, 810, 1440, 70);
		headLineTable.setBounds((int)rect.x, (int)rect.y, (int)rect.width, (int)rect.height);
		headLineTable.clear();
		headLineTable.add(headLine, "hugeFont", normalColor);

		rect = GameConstants.coordsToRelative(45, 722, 1350, 80);
		Label desc = new Label(text, skin, "largeFont", normalColor);
		desc.setWrap(true);
		desc.setAlignment(Align.center);
		desc.setTouchable(Touchable.disabled);
		desc.setBounds((int)rect.x, (int)rect.y, (int)rect.width, (int)rect.height);
		stage.addActor(desc);
	}

}
