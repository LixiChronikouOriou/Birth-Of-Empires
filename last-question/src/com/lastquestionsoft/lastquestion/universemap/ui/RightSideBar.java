package com.lastquestionsoft.lastquestion.universemap.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.lastquestionsoft.lastquestion.GamePreferences;

public class RightSideBar extends UISidebar {
	public RightSideBar() {
		super(new Rectangle( Gdx.graphics.getWidth() - Gdx.graphics.getWidth()/8, 0, Gdx.graphics.getWidth()/8, Gdx.graphics.getHeight()), "data/ui/ui_background2.png");

		final TextButton button = new TextButton("Show names", skin, "default");
        if(GamePreferences.showStarSystemNames)
        	button.setText("Hide names");
        else
        	button.setText("Show names");
        
        button.setWidth(position.width);
        button.setHeight(40f);
        button.setPosition(position.x, Gdx.graphics.getHeight() - 60);
        
        button.addListener(new ClickListener(){
            @Override 
            public void clicked(InputEvent event, float x, float y){
                GamePreferences.showStarSystemNames = !GamePreferences.showStarSystemNames;
                if(GamePreferences.showStarSystemNames)
                	button.setText("Hide names");
                else
                	button.setText("Show names");
            }
        });
        stage.addActor(button);
	}
}
