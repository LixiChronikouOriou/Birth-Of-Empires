package com.blotunga.bote.ui.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.blotunga.bote.ScreenManager;
import com.blotunga.bote.constants.GameConstants;
import com.blotunga.bote.general.StringDB;
import com.blotunga.bote.races.Major;
import com.blotunga.bote.ui.optionsview.LoadSaveWidget;
import com.blotunga.bote.ui.optionsview.OptionsButtonType;

public class OptionsScreen extends ZoomableScreen {
    private Table nameTable;
	private LoadSaveWidget saveLoadWidget;

	public OptionsScreen(final ScreenManager screenManager) {
		super(screenManager, "top5menu", "");
		float xOffset = sidebarLeft.getPosition().width;
		Major playerRace = screenManager.getRaceController().getPlayerRace();
        Color normalColor = playerRace.getRaceDesign().clrNormalText;

        nameTable = new Table();
        Rectangle rect = GameConstants.coordsToRelative(200, 790, 800, 40);
        nameTable.setBounds((int)(rect.x  + xOffset), (int)rect.y, (int)rect.width, (int)rect.height);
        nameTable.align(Align.center);
        nameTable.setSkin(skin);
        mainStage.addActor(nameTable);
        String s = StringDB.getString("BTN_OPTIONS");
        nameTable.add(s, "hugeFont", normalColor);
        nameTable.setVisible(false);

		saveLoadWidget = new LoadSaveWidget(screenManager, mainStage, skin, xOffset, 0, playerRace.getRaceDesign().clrNormalText, playerRace.getRaceDesign().clrListMarkTextColor);

		for(int i = 0; i < OptionsButtonType.values().length; i++) {
			OptionsButtonType type = OptionsButtonType.values()[i];
			rect = GameConstants.coordsToRelative(55, 650 - i*45, 160, 40);
			String text = "";
			if(type == OptionsButtonType.GRID)
				text = screenManager.getGameSettings().drawGrid ? StringDB.getString("DISABLE"): StringDB.getString("ENABLE");
			if(type == OptionsButtonType.NAMES)
				text = screenManager.getGameSettings().showStarSystemNames ? StringDB.getString("DISABLE"): StringDB.getString("ENABLE");
			if(type == OptionsButtonType.ROUTES)
				text = screenManager.getGameSettings().drawRoutes ? StringDB.getString("DISABLE"): StringDB.getString("ENABLE");
			if(type == OptionsButtonType.AUTOSAVE)
				text = screenManager.getGameSettings().autoSave ? StringDB.getString("DISABLE"): StringDB.getString("ENABLE");
			if(type == OptionsButtonType.PRELOAD)
				text = screenManager.getGameSettings().isLowMemProfile() ? StringDB.getString("ENABLE") : StringDB.getString("DISABLE");
			text = StringDB.getString(type.getLabel(), true, text);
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
		            		text = screenManager.getGameSettings().drawGrid ? StringDB.getString("DISABLE"): StringDB.getString("ENABLE");
		            		break;
		            	case NAMES:
		            		screenManager.getGameSettings().showStarSystemNames = !screenManager.getGameSettings().showStarSystemNames;
		            		text = screenManager.getGameSettings().showStarSystemNames ? StringDB.getString("DISABLE"): StringDB.getString("ENABLE");
		            		break;
		            	case ROUTES:
		            		screenManager.getGameSettings().drawRoutes = !screenManager.getGameSettings().drawRoutes;
		            		text = screenManager.getGameSettings().drawRoutes ? StringDB.getString("DISABLE"): StringDB.getString("ENABLE");
		            		break;
		            	case PRELOAD:
		            		if(screenManager.getGameSettings().isLowMemProfile())
		            			screenManager.getGameSettings().setHighMemProfile();
		            		else
		            			screenManager.getGameSettings().setLowMemProfile();
		            		text = screenManager.getGameSettings().isLowMemProfile() ? StringDB.getString("ENABLE") : "Disable ";
		            		break;
		            	case AUTOSAVE:
		            		screenManager.getGameSettings().autoSave = !screenManager.getGameSettings().autoSave;
		            		text = screenManager.getGameSettings().autoSave ? StringDB.getString("DISABLE"): StringDB.getString("ENABLE");
		            		break;
		            	case SAVE:
		            		hide();
		            		saveLoadWidget.show(true);
		            		break;
		            	case LOAD:
		            		hide();
		            		saveLoadWidget.show(false);
	                        break;
		            	case EXIT:
		            		Gdx.app.exit();
		            		break;
	            	}
	            	text = StringDB.getString(bt.getLabel(), true, text);
            		b.setText(text);
	            }
			});
			mainStage.addActor(button);
		}
	}
	@Override
	public void show() {
		super.hide();
		super.show();
		nameTable.setVisible(true);
	}
	@Override
	public void hide() {
		saveLoadWidget.hide();
		nameTable.setVisible(false);
	}
}
