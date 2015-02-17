package com.lastquestionsoft.lastquestion.ui.tradeview;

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

public class TradeMonopolView {
	private Table nameTable;

	public TradeMonopolView(ScreenManager manager, Stage stage, Skin skin, float xOffset, float yOffset) {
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
        //TODO: continue
	}
	public void show() {
		nameTable.setVisible(true);
	}
	public void hide() {
		nameTable.setVisible(false);
	}
}
