package com.lastquestionsoft.lastquestion.universemap.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;

public class LeftSideBar extends UISidebar {
	final private int numButtons = UIButtonType.values().length;
	final private float buttonHeight = 40;

	public LeftSideBar() {
		super(new Rectangle(0, 0, Gdx.graphics.getWidth()/8, Gdx.graphics.getHeight()), "data/ui/ui_background2.png");

		final TextButton[] buttons = new TextButton[numButtons];
		for(int i = 0; i < numButtons; i++) {
			buttons[i] = new TextButton(UIButtonType.values()[i].getLabel(), skin, "default");
			buttons[i].setWidth(position.width);
			buttons[i].setHeight(buttonHeight);
			buttons[i].setPosition(position.x, Gdx.graphics.getHeight() - 60 - i*buttonHeight - i * 10);
			buttons[i].addListener(UIButtonType.values()[i].getListener());
			stage.addActor(buttons[i]);
		}

/* ---- > this code will have to be moved to the Options screen, when it is done
		final TextButton gridButton = new TextButton("Enable Grid", skin, "default");
        if(GamePreferences.drawGrid)
        	gridButton.setText("Disable Grid");
        else
        	gridButton.setText("Enable Grid");

        gridButton.setWidth(position.width);
        gridButton.setHeight(40f);
        gridButton.setPosition(position.x, Gdx.graphics.getHeight() - 60);

        gridButton.addListener(new ClickListener(){
            @Override
            public void clicked(InputEvent event, float x, float y){
                GamePreferences.drawGrid = !GamePreferences.drawGrid;
                if(GamePreferences.drawGrid)
                	gridButton.setText("Disable Grid");
                else
                	gridButton.setText("Enable Grid");
            }
        });

		final TextButton namesButton = new TextButton("Show names", skin, "default");
        if(GamePreferences.showStarSystemNames)
        	namesButton.setText("Hide names");
        else
        	namesButton.setText("Show names");

        namesButton.setWidth(position.width);
        namesButton.setHeight(40f);
        namesButton.setPosition(position.x, Gdx.graphics.getHeight() - 60 - gridButton.getHeight() * 1.5f);

        namesButton.addListener(new ClickListener(){
            @Override
            public void clicked(InputEvent event, float x, float y){
                GamePreferences.showStarSystemNames = !GamePreferences.showStarSystemNames;
                if(GamePreferences.showStarSystemNames)
                	namesButton.setText("Hide names");
                else
                	namesButton.setText("Show names");
            }
        });

        stage.addActor(gridButton);
        stage.addActor(namesButton);*/
	}
}
