package com.lastquestionsoft.lastquestion.ui.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.lastquestionsoft.lastquestion.ScreenManager;
import com.lastquestionsoft.lastquestion.constants.GameConstants;
import com.lastquestionsoft.lastquestion.races.Major;
import com.lastquestionsoft.lastquestion.ui.optionsview.LoadSaveWidget;
import com.lastquestionsoft.lastquestion.ui.optionsview.OptionsButtonType;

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
