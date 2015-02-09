package com.lastquestionsoft.lastquestion.ui.systemview;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.Align;
import com.lastquestionsoft.lastquestion.ScreenManager;
import com.lastquestionsoft.lastquestion.constants.GameConstants;
import com.lastquestionsoft.lastquestion.general.StringDB;
import com.lastquestionsoft.lastquestion.races.Major;
import com.lastquestionsoft.lastquestion.starsystem.StarSystem;

public class SystemTradeView {
    private StarSystem starSystem;
	private Major playerRace;
	private Color normalColor;
    private Color markTextColor;
    private Table nameTable;
    private Table tradeAndResourceHeader;
    private Table globalStorageHeader;
    private Table stellarStorageHeader;
    private Table systemStorageHeader;

    public SystemTradeView(final ScreenManager manager, Stage stage, Skin skin, Rectangle position) {
    	playerRace = manager.getRaceController().getPlayerRace();
    	normalColor = playerRace.getRaceDesign().clrNormalText;
    	markTextColor = playerRace.getRaceDesign().clrListMarkTextColor;
    	float xOffset = position.getWidth();

		nameTable = new Table();
        Rectangle rect = GameConstants.coordsToRelative(285, 800, 602, 60);
        nameTable.setBounds((int)(rect.x  + xOffset), (int)rect.y, (int)rect.width, (int)rect.height);
        nameTable.align(Align.center);
        nameTable.setSkin(skin);
        nameTable.setVisible(false);
        stage.addActor(nameTable);

        tradeAndResourceHeader = new Table();
        rect = GameConstants.coordsToRelative(65, 720, 470, 25);
        tradeAndResourceHeader.setBounds((int)(rect.x  + xOffset), (int)rect.y, (int)rect.width, (int)rect.height);
        tradeAndResourceHeader.align(Align.center);
        tradeAndResourceHeader.setSkin(skin);
        tradeAndResourceHeader.setVisible(false);
        tradeAndResourceHeader.add(StringDB.getString("TRADE_AND_RESOURCEROUTES"), "normalFont", markTextColor);
        stage.addActor(tradeAndResourceHeader);

        globalStorageHeader = new Table();
        rect = GameConstants.coordsToRelative(660, 720, 470, 25);
        globalStorageHeader.setBounds((int)(rect.x  + xOffset), (int)rect.y, (int)rect.width, (int)rect.height);
        globalStorageHeader.align(Align.center);
        globalStorageHeader.setSkin(skin);
        globalStorageHeader.setVisible(false);
        globalStorageHeader.add(StringDB.getString("STELLAR_STORAGE"), "normalFont", markTextColor);
        stage.addActor(globalStorageHeader);

        systemStorageHeader = new Table();
        rect = GameConstants.coordsToRelative(650, 650, 250, 25);
        systemStorageHeader.setBounds((int)(rect.x  + xOffset), (int)rect.y, (int)rect.width, (int)rect.height);
        systemStorageHeader.align(Align.center);
        systemStorageHeader.setSkin(skin);
        systemStorageHeader.setVisible(false);
        systemStorageHeader.add(StringDB.getString("SYSTEM_STORAGE"), "normalFont", markTextColor);
        stage.addActor(systemStorageHeader);

        stellarStorageHeader = new Table();
        rect = GameConstants.coordsToRelative(890, 650, 250, 25);
        stellarStorageHeader.setBounds((int)(rect.x  + xOffset), (int)rect.y, (int)rect.width, (int)rect.height);
        stellarStorageHeader.align(Align.center);
        stellarStorageHeader.setSkin(skin);
        stellarStorageHeader.setVisible(false);
        stellarStorageHeader.add(StringDB.getString("STELLAR_STORAGE"), "normalFont", markTextColor);
        stage.addActor(stellarStorageHeader);
    }
    public void show() {
    	nameTable.setVisible(true);
    	nameTable.clear();
    	nameTable.add(String.format("%s %s", StringDB.getString("TRADEOVERVIEW_IN"), starSystem.getName()), "hugeFont", normalColor);
    	tradeAndResourceHeader.setVisible(true);
    	globalStorageHeader.setVisible(true);
    	systemStorageHeader.setVisible(true);
    	stellarStorageHeader.setVisible(true);
    }
    public void hide() {
    	nameTable.setVisible(false);
    	tradeAndResourceHeader.setVisible(false);
    	globalStorageHeader.setVisible(false);
    	systemStorageHeader.setVisible(true);
    	stellarStorageHeader.setVisible(false);
    }
    public void setStarSystem(StarSystem ss) {
    	starSystem = ss;
    }
}
