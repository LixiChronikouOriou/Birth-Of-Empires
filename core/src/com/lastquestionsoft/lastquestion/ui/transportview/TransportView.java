package com.lastquestionsoft.lastquestion.ui.transportview;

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

public class TransportView {
	private ScreenManager manager;
    private Major playerRace;
    private Color normalColor;
    private Color markColor;
    private Table nameTable;

    public TransportView(ScreenManager manager, Stage stage, Skin skin, float xOffset) {
    	this.manager = manager;
		playerRace = manager.getRaceController().getPlayerRace();
        normalColor = playerRace.getRaceDesign().clrNormalText;
        markColor =  playerRace.getRaceDesign().clrListMarkTextColor;

	    nameTable = new Table();
        Rectangle rect = GameConstants.coordsToRelative(285, 810, 602, 60);
        nameTable.setBounds((int)(rect.x  + xOffset), (int)rect.y, (int)rect.width, (int)rect.height);
        nameTable.align(Align.center);
        nameTable.setSkin(skin);
        stage.addActor(nameTable);
        nameTable.setVisible(false);
	}
	public void show() {
		nameTable.clear();
		StarSystem ss = manager.getUniverseMap().getCurrentStarSystem();
		String systemOwner = ss.getOwnerId();
		String shipOwner = manager.getUniverseMap().getCurrentShip().getOwnerId();
		String text = StringDB.getString("TRANSPORT_MENUE") + " ";
		if(systemOwner.equals(shipOwner))
			text += ss.getName();
		else
			text += StringDB.getString("SHIP");
		nameTable.add(text, "hugeFont", normalColor);
		nameTable.setVisible(true);
	}
	public void hide() {
		nameTable.setVisible(false);
	}
}
