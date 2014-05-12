package com.lastquestionsoft.lastquestion.universemap.ui;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;

public class LeftSideBar extends UISidebar {
	final private int numButtons = UIButtonType.values().length;
	final private float buttonHeight = Gdx.graphics.getHeight()/18;

	public LeftSideBar(Game game) {
		super(new Rectangle(0, 0, Gdx.graphics.getWidth()/8, Gdx.graphics.getHeight()), "data/ui/ui_background2.png", game);

		final TextButton[] buttons = new TextButton[numButtons];
		for(int i = 0; i < numButtons; i++) {
			buttons[i] = new TextButton(UIButtonType.values()[i].getLabel(), skin, "default");
			buttons[i].setWidth(position.width);
			buttons[i].setHeight(buttonHeight);
			buttons[i].setPosition(position.x, Gdx.graphics.getHeight() - Gdx.graphics.getHeight()/12 - i*buttonHeight - i * Gdx.graphics.getHeight()/72);
			buttons[i].addListener(UIButtonType.values()[i].getListener());
			stage.addActor(buttons[i]);
		}
	}
}
