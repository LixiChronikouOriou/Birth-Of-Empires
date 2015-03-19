package com.lastquestionsoft.lastquestion.ui.intelview;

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

public class IntelAssignmentView {
    private Skin skin;
    private Stage stage;
    private ScreenManager manager;
    private Major playerRace;
    private Color normalColor;
    private Table nameTable;

    public IntelAssignmentView(final ScreenManager manager, Stage stage, Skin skin, float xOffset, float yOffset) {
        this.manager = manager;
        this.stage = stage;
        this.skin = skin;
        playerRace = manager.getRaceController().getPlayerRace();
        normalColor = playerRace.getRaceDesign().clrNormalText;

        nameTable = new Table();
        Rectangle rect = GameConstants.coordsToRelative(200, 800, 800, 40);
        nameTable.setBounds((int)(rect.x  + xOffset), (int)rect.y, (int)rect.width, (int)rect.height);
        nameTable.align(Align.center);
        nameTable.setSkin(skin);
        stage.addActor(nameTable);
        String s = StringDB.getString("SECURITY") + " - " + StringDB.getString("SECURITY_HEADQUARTERS");
        nameTable.add(s, "hugeFont", normalColor);
        nameTable.setVisible(false);
    }
    public void show() {
    	nameTable.setVisible(true);
    }
    public void hide() {
    	nameTable.setVisible(false);
    }
}
