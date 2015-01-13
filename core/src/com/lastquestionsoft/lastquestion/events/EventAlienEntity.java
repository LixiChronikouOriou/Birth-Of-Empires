package com.lastquestionsoft.lastquestion.events;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Rectangle;
import com.lastquestionsoft.lastquestion.ResourceManager;
import com.lastquestionsoft.lastquestion.constants.GameConstants;


public class EventAlienEntity extends EventScreen {
	private String alienEntityId;
	public EventAlienEntity(ResourceManager game, String headLine, String text, String alienEntityId) {
		super(game, "AlienEntity", headLine, text);
		this.alienEntityId = alienEntityId;
		type = EventScreenType.EVENT_SCREEN_TYPE_ALIEN_ENTITY;
	}
	@Override
	public void show() {
		super.show();
		Color normalColor = playerRace.getRaceDesign().clrNormalText;
		Rectangle rect = GameConstants.coordsToRelative(0, 810, 1440, 80);
		headLineTable.setBounds((int)rect.x, (int)rect.y, (int)rect.width, (int)rect.height);
		headLineTable.clear();
		headLineTable.add(headLine, "hugeFont", normalColor);
		//TODO: draw alien graphic and other texts

	}
}
