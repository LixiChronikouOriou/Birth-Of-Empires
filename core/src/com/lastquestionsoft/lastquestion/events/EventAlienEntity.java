package com.lastquestionsoft.lastquestion.events;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.utils.Align;
import com.lastquestionsoft.lastquestion.ResourceManager;
import com.lastquestionsoft.lastquestion.constants.GameConstants;


public class EventAlienEntity extends EventScreen {
	private String alienEntityId;
	public EventAlienEntity(ResourceManager game, String alienEntityId, String headLine, String text) {
		super(game, "AlienEntity", headLine, text);
		this.alienEntityId = alienEntityId;
		type = EventScreenType.EVENT_SCREEN_TYPE_ALIEN_ENTITY;
	}
	@Override
	public void show() {
		super.show();
		Rectangle rect = GameConstants.coordsToRelative(0, 810, 1440, 70);
		headLineTable.setBounds((int)rect.x, (int)rect.y, (int)rect.width, (int)rect.height);
		headLineTable.clear();
		headLineTable.add(headLine, "hugeFont", normalColor);
		//TODO: draw alien graphic and other texts

		rect = GameConstants.coordsToRelative(300, 495, 840, 240);
		Label desc = new Label(text, skin, "largeFont", normalColor);
		desc.setWrap(true);
		desc.setAlignment(Align.center);
		desc.setTouchable(Touchable.disabled);
		desc.setBounds((int)rect.x, (int)rect.y, (int)rect.width, (int)rect.height);
		stage.addActor(desc);
	}
}
