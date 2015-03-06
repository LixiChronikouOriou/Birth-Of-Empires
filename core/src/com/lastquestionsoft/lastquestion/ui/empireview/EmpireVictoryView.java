package com.lastquestionsoft.lastquestion.ui.empireview;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.Align;
import com.lastquestionsoft.lastquestion.ScreenManager;
import com.lastquestionsoft.lastquestion.constants.GameConstants;
import com.lastquestionsoft.lastquestion.constants.VictoryType;
import com.lastquestionsoft.lastquestion.general.StringDB;
import com.lastquestionsoft.lastquestion.races.Major;

public class EmpireVictoryView {
	private ScreenManager manager;
	private Skin skin;
    private Major playerRace;
    private Color normalColor;
    private Table nameTable;
    private Table victoryTable;

    public EmpireVictoryView(ScreenManager manager, Stage stage, Skin skin, Rectangle position) {
    	this.manager = manager;
    	this.skin = skin;
    	float xOffset = position.getWidth();
        playerRace = manager.getRaceController().getPlayerRace();
        normalColor = playerRace.getRaceDesign().clrNormalText;

        nameTable = new Table();
        Rectangle rect = GameConstants.coordsToRelative(400, 800, 400, 60);
        nameTable.setBounds((int)(rect.x  + xOffset), (int)rect.y, (int)rect.width, (int)rect.height);
        nameTable.align(Align.center);
        nameTable.setSkin(skin);
        stage.addActor(nameTable);
		nameTable.add(StringDB.getString("VICTORY_CONDITIONS_MENUE"), "hugeFont", playerRace.getRaceDesign().clrNormalText);
        nameTable.setVisible(false);

        victoryTable = new Table();
        rect = GameConstants.coordsToRelative(135, 655, 930, 500);
        victoryTable.setBounds((int)(rect.x  + xOffset), (int)rect.y, (int)rect.width, (int)rect.height);
        victoryTable.align(Align.left);
        victoryTable.setSkin(skin);
        stage.addActor(victoryTable);
        victoryTable.setVisible(false);
    }
    public void show() {
    	nameTable.setVisible(true);

    	victoryTable.clear();
    	for(VictoryType vt : VictoryType.values()) {
    		//TODO:
    	}
    	victoryTable.setVisible(true);
    }
    public void hide() {
    	nameTable.setVisible(false);
    }
}
