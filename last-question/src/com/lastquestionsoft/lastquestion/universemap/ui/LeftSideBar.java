package com.lastquestionsoft.lastquestion.universemap.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.lastquestionsoft.lastquestion.GamePreferences;

public class LeftSideBar extends UISidebar {
	public LeftSideBar() {
		super(new Rectangle(0, 0, Gdx.graphics.getWidth()/8, Gdx.graphics.getHeight()), "data/ui/ui_background1.png");

		final TextButton button = new TextButton("Enable Grid", skin, "default");
        if(GamePreferences.drawGrid)
        	button.setText("Disable Grid");
        else
        	button.setText("Enable Grid");
        
        button.setWidth(position.width);
        button.setHeight(40f);
        button.setPosition(position.x, Gdx.graphics.getHeight() - 60);
        
        button.addListener(new ClickListener(){
            @Override 
            public void clicked(InputEvent event, float x, float y){
                GamePreferences.drawGrid = !GamePreferences.drawGrid;
                if(GamePreferences.drawGrid)
                	button.setText("Disable Grid");
                else
                	button.setText("Enable Grid");
            }
        });
        stage.addActor(button);
	}
}
