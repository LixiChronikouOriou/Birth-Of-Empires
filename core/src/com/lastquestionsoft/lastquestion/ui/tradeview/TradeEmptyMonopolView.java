package com.lastquestionsoft.lastquestion.ui.tradeview;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.Align;
import com.lastquestionsoft.lastquestion.ScreenManager;
import com.lastquestionsoft.lastquestion.constants.GameConstants;
import com.lastquestionsoft.lastquestion.general.StringDB;
import com.lastquestionsoft.lastquestion.races.Major;

public class TradeEmptyMonopolView {
	private Table nameTable;
	private Table infoTable;
	public TradeEmptyMonopolView(ScreenManager manager, Stage stage, Skin skin, float xOffset, float yOffset) {
        Major playerRace = manager.getRaceController().getPlayerRace();
        Color normalColor = playerRace.getRaceDesign().clrNormalText;

        nameTable = new Table();
        Rectangle rect = GameConstants.coordsToRelative(400, 800, 400, 40);
        nameTable.setBounds((int)(rect.x  + xOffset), (int)rect.y, (int)rect.width, (int)rect.height);
        nameTable.align(Align.center);
        nameTable.setSkin(skin);
		nameTable.add(StringDB.getString("MONOPOLY_MENUE"), "hugeFont", normalColor);
        stage.addActor(nameTable);
        nameTable.setVisible(false);

        infoTable = new Table();
        rect = GameConstants.coordsToRelative(300, 400, 600, 200);
        infoTable.setBounds((int)(rect.x  + xOffset), (int)(rect.y + yOffset), (int)rect.width, (int)rect.height);
        infoTable.align(Align.center);
        Label l = new Label(StringDB.getString("NO_MONOPOLY_BUY"), skin, "hugeFont", normalColor);
        l.setWrap(true);
        l.setAlignment(Align.center);
        infoTable.add(l).width(infoTable.getWidth());
        stage.addActor(infoTable);
        infoTable.setVisible(false);
	}
	public void show() {
		nameTable.setVisible(true);
		infoTable.setVisible(true);
	}
	public void hide() {
		nameTable.setVisible(false);
		infoTable.setVisible(false);
	}
}
