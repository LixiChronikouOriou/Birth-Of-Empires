package com.lastquestionsoft.lastquestion.ui.intelview;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.Align;
import com.lastquestionsoft.lastquestion.ResourceManager;
import com.lastquestionsoft.lastquestion.ScreenManager;
import com.lastquestionsoft.lastquestion.constants.GameConstants;
import com.lastquestionsoft.lastquestion.general.StringDB;
import com.lastquestionsoft.lastquestion.intel.Intelligence;
import com.lastquestionsoft.lastquestion.races.Major;

public class IntelReportView {
    private ResourceManager manager;
    private Skin skin;
    private Major playerRace;
    private Color normalColor;
    private Table nameTable;

    public IntelReportView(ScreenManager manager, Stage stage, Skin skin, float xOffset, float yOffset) {
        this.manager = manager;
        this.skin = skin;
        playerRace = manager.getRaceController().getPlayerRace();
        normalColor = playerRace.getRaceDesign().clrNormalText;

        nameTable = new Table();
        Rectangle rect = GameConstants.coordsToRelative(200, 805, 800, 40);
        nameTable.setBounds((int)(rect.x  + xOffset), (int)rect.y, (int)rect.width, (int)rect.height);
        nameTable.align(Align.center);
        nameTable.setSkin(skin);
        stage.addActor(nameTable);
        nameTable.setVisible(false);
    }
    public void show() {
    	Intelligence intel = playerRace.getEmpire().getIntelligence();
    	nameTable.clear();
    	String text = String.format(" (%d)", intel.getIntelReports().getNumberOfReports());
    	text = StringDB.getString("SECURITY") + " - " + StringDB.getString("REPORTS") + text;
    	nameTable.add(text, "hugeFont", normalColor);
    	nameTable.setVisible(true);
    }
    public void hide() {
    	nameTable.setVisible(false);
    }
}
