package com.lastquestionsoft.lastquestion.ui.tradeview;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.Align;
import com.lastquestionsoft.lastquestion.ScreenManager;
import com.lastquestionsoft.lastquestion.constants.GameConstants;
import com.lastquestionsoft.lastquestion.constants.ResourceTypes;
import com.lastquestionsoft.lastquestion.general.StringDB;
import com.lastquestionsoft.lastquestion.races.Major;
import com.lastquestionsoft.lastquestion.starsystem.StarSystem;

public class TradeExchangeView {
	private StarSystem starSystem;
    private Table nameTable;
    private Color normalColor;
    private Color markColor;
    private Major playerRace;
	private TradeWidget[] widgetTable;

	public TradeExchangeView(ScreenManager manager, Stage stage, Skin skin, float xOffset, float yOffset) {
        playerRace = manager.getRaceController().getPlayerRace();
        normalColor = playerRace.getRaceDesign().clrNormalText;
        markColor =  playerRace.getRaceDesign().clrListMarkTextColor;

        nameTable = new Table();
        Rectangle rect = GameConstants.coordsToRelative(400, 800, 400, 40);
        nameTable.setBounds((int)(rect.x  + xOffset), (int)rect.y, (int)rect.width, (int)rect.height);
        nameTable.align(Align.center);
        nameTable.setSkin(skin);
		nameTable.add(StringDB.getString("GLOBAL_TRADE_MENUE"), "hugeFont", normalColor);
        stage.addActor(nameTable);
        nameTable.setVisible(false);

        //TODO: table for trade system

        widgetTable = new TradeWidget[ResourceTypes.IRIDIUM.getType() + 1];
        for(int i = ResourceTypes.TITAN.getType(); i < widgetTable.length; i++) {
        	rect = GameConstants.coordsToRelative(75 + i*225, 500, 140, 280);
        	rect.x += xOffset;
        	rect.y += yOffset;
        	widgetTable[i] = new TradeWidget(rect, manager, stage, skin, ResourceTypes.fromResourceTypes(i));
        }
	}
	public void show() {
		nameTable.setVisible(true);
		String text = String.format("%s: %s", StringDB.getString("TRADE_IN_SYSTEM"), starSystem.getName());
		//TODO: update table
		for(int i = ResourceTypes.TITAN.getType(); i < widgetTable.length; i++)
			widgetTable[i].show();
	}
	public void hide() {
		nameTable.setVisible(false);
		for(int i = ResourceTypes.TITAN.getType(); i < widgetTable.length; i++)
			widgetTable[i].hide();
	}
	public void setStarSystem(StarSystem ss) {
		this.starSystem = ss;
		for(int i = 0; i < widgetTable.length; i++)
			widgetTable[i].setStarSystem(ss);
	}
}
