package com.lastquestionsoft.lastquestion.ui.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.lastquestionsoft.lastquestion.GamePreferences;
import com.lastquestionsoft.lastquestion.ScreenManager;

public class OptionsScreen extends ZoomableScreen {
	public OptionsScreen(final ScreenManager screenManager) {
		super(screenManager, "", "");

		final TextButton gridButton = new TextButton("Enable Grid", sidebarLeft.getSkin(), "default");
        if(GamePreferences.drawGrid)
        	gridButton.setText("Disable Grid");
        else
        	gridButton.setText("Enable Grid");

        gridButton.setWidth(sidebarLeft.getPosition().width);
        gridButton.setHeight(Gdx.graphics.getHeight()/18);
        gridButton.setPosition(sidebarLeft.getPosition().x + sidebarLeft.getPosition().width + Gdx.graphics.getWidth()/64, Gdx.graphics.getHeight() - Gdx.graphics.getHeight()/12);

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

		final TextButton namesButton = new TextButton("Show names", sidebarLeft.getSkin(), "default");
        if(GamePreferences.showStarSystemNames)
        	namesButton.setText("Hide names");
        else
        	namesButton.setText("Show names");

        namesButton.setWidth(sidebarLeft.getPosition().width);
        namesButton.setHeight(Gdx.graphics.getHeight()/18);
        namesButton.setPosition(sidebarLeft.getPosition().x + sidebarLeft.getPosition().width + Gdx.graphics.getWidth()/64, Gdx.graphics.getHeight() - Gdx.graphics.getHeight()/12 - gridButton.getHeight() - Gdx.graphics.getHeight()/72);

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

        final TextButton saveButton = new TextButton("Save game", sidebarLeft.getSkin(), "default");
        saveButton.setWidth(sidebarLeft.getPosition().width);
        saveButton.setHeight(Gdx.graphics.getHeight()/18);
        saveButton.setPosition(sidebarLeft.getPosition().x + sidebarLeft.getPosition().width + Gdx.graphics.getWidth()/64, Gdx.graphics.getHeight() - Gdx.graphics.getHeight()/12 - gridButton.getHeight() * 2 - Gdx.graphics.getHeight()/72 * 2);
        saveButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                screenManager.getUniverseMap().saveUniverse();
            }
        });

        final TextButton exitButton = new TextButton("Exit game", sidebarLeft.getSkin(), "default");
        exitButton.setWidth(sidebarLeft.getPosition().width);
        exitButton.setHeight(Gdx.graphics.getHeight()/18);
        exitButton.setPosition(sidebarLeft.getPosition().x + sidebarLeft.getPosition().width + Gdx.graphics.getWidth()/64, Gdx.graphics.getHeight() - Gdx.graphics.getHeight()/12 - gridButton.getHeight() * 3 - Gdx.graphics.getHeight()/72 * 3);
        exitButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
            	Gdx.app.exit();
            }
        });

        sidebarLeft.getStage().addActor(gridButton);
        sidebarLeft.getStage().addActor(namesButton);
        sidebarLeft.getStage().addActor(saveButton);
        sidebarLeft.getStage().addActor(exitButton);
	}
	@Override
	public void show() {
		// TODO Auto-generated method stub
	}
	@Override
	public void hide() {
		// TODO Auto-generated method stub
	}
}
