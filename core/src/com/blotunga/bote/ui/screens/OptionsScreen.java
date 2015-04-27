package com.blotunga.bote.ui.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.blotunga.bote.ScreenManager;
import com.blotunga.bote.constants.GameConstants;
import com.blotunga.bote.races.Major;
import com.blotunga.bote.ui.optionsview.LoadSaveWidget;
import com.blotunga.bote.ui.optionsview.OptionsButtonType;

public class OptionsScreen extends ZoomableScreen {
	private LoadSaveWidget saveWidget;
	private LoadSaveWidget loadWidget;

	public OptionsScreen(final ScreenManager screenManager) {
		super(screenManager, "demomenu", "");
		float xOffset = sidebarLeft.getPosition().width;
		Major playerRace = screenManager.getRaceController().getPlayerRace();
		saveWidget = new LoadSaveWidget(screenManager, mainStage, skin, xOffset, 0, true, playerRace.getRaceDesign().clrNormalText, playerRace.getRaceDesign().clrListMarkTextColor);
		loadWidget = new LoadSaveWidget(screenManager, mainStage, skin, xOffset, 0, false, playerRace.getRaceDesign().clrNormalText, playerRace.getRaceDesign().clrListMarkTextColor);

		for(int i = 0; i < OptionsButtonType.values().length; i++) {
			OptionsButtonType type = OptionsButtonType.values()[i];
			Rectangle rect = GameConstants.coordsToRelative(55, 650 - i*45, 160, 40);
			String text = "";
			if(type == OptionsButtonType.GRID)
				text = screenManager.getGameSettings().drawGrid ? "Disable " : "Enable ";
			if(type == OptionsButtonType.NAMES)
				text = screenManager.getGameSettings().showStarSystemNames ? "Disable " : "Enable ";
			if(type == OptionsButtonType.ROUTES)
				text = screenManager.getGameSettings().drawRoutes ? "Disable " : "Enable ";
			if(type == OptionsButtonType.AUTOSAVE)
				text = screenManager.getGameSettings().autoSave ? "Disable " : "Enable ";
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
		            		screenManager.getGameSettings().drawGrid = !screenManager.getGameSettings().drawGrid;
		            		text = screenManager.getGameSettings().drawGrid ? "Disable " : "Enable ";
		            		break;
		            	case NAMES:
		            		screenManager.getGameSettings().showStarSystemNames = !screenManager.getGameSettings().showStarSystemNames;
		            		text = screenManager.getGameSettings().showStarSystemNames ? "Disable " : "Enable ";
		            		break;
		            	case ROUTES:
		            		screenManager.getGameSettings().drawRoutes = !screenManager.getGameSettings().drawRoutes;
		            		text = screenManager.getGameSettings().drawRoutes ? "Disable " : "Enable ";
		            		break;
		            	case AUTOSAVE:
		            		screenManager.getGameSettings().autoSave = !screenManager.getGameSettings().autoSave;
		            		text = screenManager.getGameSettings().autoSave ? "Disable " : "Enable ";
		            		break;
		            	case SAVE:
		            		hide();
		            		saveWidget.show();
		            		break;
		            	case LOAD:
		            		hide();
		            		loadWidget.show();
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
		saveWidget.hide();
		loadWidget.hide();
	}
}
