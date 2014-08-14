package com.lastquestionsoft.lastquestion.universemap.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle;
import com.lastquestionsoft.lastquestion.GamePreferences;
import com.lastquestionsoft.lastquestion.ScreenManager;
import com.lastquestionsoft.lastquestion.galaxy.UniverseRenderer;
import com.lastquestionsoft.lastquestion.races.Major;
import com.lastquestionsoft.lastquestion.screens.OptionsScreen;

public class LeftSideBar extends UISidebar {
	final private int numButtons = UIButtonType.values().length;
	final private float buttonHeight = Gdx.graphics.getHeight()/18;

	public LeftSideBar(ScreenManager screenManager, Screen parent) {
		super(new Rectangle(0, 0, Gdx.graphics.getWidth()/8, Gdx.graphics.getHeight()), "", screenManager, parent);
		Major r = (Major)screenManager.getRaceController().getRace(GamePreferences.playerRace);
		setBackground("data/backgrounds/" + r.getPrefix() + "menuV2.png");
		TextButtonStyle style = skin.get("default", TextButtonStyle.class);
		style.font = screenManager.getScaledFont();
		TextButtonStyle disabledStyle = new TextButtonStyle(style);
		disabledStyle.fontColor = Color.BLACK;
		disabledStyle.downFontColor = Color.BLACK;
		disabledStyle.down = style.up;
		skin.add("default-disabled", disabledStyle);

		final TextButton[] buttons = new TextButton[numButtons];
		for(int i = 0; i < numButtons; i++) {
			buttons[i] = new TextButton(UIButtonType.values()[i].getLabel(), style);
			buttons[i].setWidth(position.width);
			buttons[i].setHeight(buttonHeight);
			if(UIButtonType.values()[i] != UIButtonType.END_TURN)
				buttons[i].setPosition(position.x, Gdx.graphics.getHeight() - Gdx.graphics.getHeight()/12 - i*buttonHeight - i * Gdx.graphics.getHeight()/72);
			else
				buttons[i].setPosition(position.x, buttonHeight);

			if(!needEnabled(UIButtonType.values()[i], parent)) {
				skin.setEnabled(buttons[i], false);
			} else
				buttons[i].addListener(UIButtonType.values()[i].getListener());
			stage.addActor(buttons[i]);
		}
	}

	public boolean needEnabled(UIButtonType type, Screen parent) {
		switch(type) {
		case GALAXY_MAP_BUTTON:
			if(parent instanceof UniverseRenderer)
				return false;
			break;
		case OPTIONS:
			if(parent instanceof OptionsScreen)
				return false;
			break;
		case DIPLOMACY_BUTTON:
			break;
		case EMPIRE_OVERVIEW_BUTTON:
			break;
		case END_TURN:
			break;
		case INTELLIGENCE_BUTTON:
			break;
		case RESEARCH_BUTTON:
			break;
		case SYSTEM_VIEW_BUTTON:
			break;
		case TRADE_BUTTON:
			break;
		}
		return true;
	}
}
