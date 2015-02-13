package com.lastquestionsoft.lastquestion.ui.screens;

import java.io.FileInputStream;
import java.io.IOException;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.loaders.TextureLoader.TextureParameter;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.io.Input;
import com.lastquestionsoft.lastquestion.GamePreferences;
import com.lastquestionsoft.lastquestion.ScreenManager;
import com.lastquestionsoft.lastquestion.constants.GameConstants;
import com.lastquestionsoft.lastquestion.races.Major;
import com.lastquestionsoft.lastquestion.ui.mainmenu.LoadingScreen;
import com.lastquestionsoft.lastquestion.ui.optionsview.OptionsButtonType;

public class OptionsScreen extends ZoomableScreen {
	public OptionsScreen(final ScreenManager screenManager) {
		super(screenManager, "emptyscreen", "");
		float xOffset = sidebarLeft.getPosition().width;
		
		for(int i = 0; i < OptionsButtonType.values().length; i++) {
			OptionsButtonType type = OptionsButtonType.values()[i];
			Rectangle rect = GameConstants.coordsToRelative(125, 735 - i*45, 160, 40);
			String text = "";
			if(type == OptionsButtonType.GRID)
				text = screenManager.getGamePreferences().drawGrid ? "Disable " : "Enable ";
			if(type == OptionsButtonType.NAMES)
				text = screenManager.getGamePreferences().showStarSystemNames ? "Disable " : "Enable ";
			if(type == OptionsButtonType.ROUTES)
				text = screenManager.getGamePreferences().drawRoutes ? "Disable " : "Enable ";
			text += type.getLabel();
			TextButton button = new TextButton(text, sidebarLeft.getSkin(), "default");
			button.setUserObject(type);
			button.setBounds((int)(rect.x + xOffset), rect.y, rect.width, rect.height);
			button.addListener(new ClickListener(){
	            @Override
	            public void clicked(InputEvent event, float x, float y){
	            	TextButton b = (TextButton)event.getListenerActor();
	            	OptionsButtonType bt = (OptionsButtonType)event.getListenerActor().getUserObject();
	            	String text = "";
	            	switch(bt) {
		            	case GRID:
		            		screenManager.getGamePreferences().drawGrid = !screenManager.getGamePreferences().drawGrid;
		            		text = screenManager.getGamePreferences().drawGrid ? "Disable " : "Enable ";
		            		break;
		            	case NAMES:
		            		screenManager.getGamePreferences().showStarSystemNames = !screenManager.getGamePreferences().showStarSystemNames;
		            		text = screenManager.getGamePreferences().showStarSystemNames ? "Disable " : "Enable ";
		            		break;
		            	case ROUTES:
		            		screenManager.getGamePreferences().drawRoutes = !screenManager.getGamePreferences().drawRoutes;
		            		text = screenManager.getGamePreferences().drawRoutes ? "Disable " : "Enable ";
		            		break;
		            	case SAVE:
		            		screenManager.getUniverseMap().saveUniverse();
		            		break;
		            	case LOAD:
		            		Major playerRace = screenManager.getRaceController().getPlayerRace();
		            		game.getAssetManager().unload("graphics/ui/" + playerRace.getPrefix() + "ui.pack");
		            		game.getAssetManager().unload("graphics/backgrounds/" + playerRace.getPrefix() + "backgrounds.pack");
		            		game.getAssetManager().unload("graphics/galaxy/" + playerRace.getPrefix() + "galaxy.jpg");
		            		screenManager.clear();
	                        try {
	                            Input input = new Input(new FileInputStream(Gdx.files.getLocalStoragePath() + "/savegame.sav"));
	                            Kryo kryo = new Kryo();
	                            GamePreferences prefs = kryo.readObject(input, GamePreferences.class);
	                            String race = input.readString();
	                            input.close();
	                            game.setGamePreferences(prefs);
	                            game.getRaceController().setPlayerRace(race);
		                        game.setGameLoaded(true);
		                        screenManager.showScreen(LoadingScreen.class, true);
	                        } catch (IOException e) {
	                            System.out.println("Error reading savegame: ");
	                            e.printStackTrace();
	                        };
	                        break;
		            	case EXIT:
		            		Gdx.app.exit();
		            		break;
	            	}
            		text += bt.getLabel();
            		b.setText(text);
	            }
			});
			mainStage.addActor(button);
		}
	}
	@Override
	public void show() {
		super.show();
	}
	@Override
	public void hide() {
	}
}
