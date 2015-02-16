package com.lastquestionsoft.lastquestion.ui.tradeview;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.Align;
import com.lastquestionsoft.lastquestion.ResourceManager;
import com.lastquestionsoft.lastquestion.constants.ResourceTypes;
import com.lastquestionsoft.lastquestion.general.StringDB;
import com.lastquestionsoft.lastquestion.races.Major;
import com.lastquestionsoft.lastquestion.starsystem.StarSystem;

public class TradeWidget {
	private ResourceManager manager;
	private Skin skin;
	private Major playerRace;
	private Table widgetTable;
	private ResourceTypes type;
    private Color normalColor;
    private Color markColor;
    private StarSystem starSystem;

	public TradeWidget(Rectangle rect, ResourceManager manager, Stage stage, Skin skin, ResourceTypes rt) {
		this.manager = manager;
		this.skin = skin;
		this.type = rt;
		playerRace = manager.getRaceController().getPlayerRace();
		normalColor = playerRace.getRaceDesign().clrNormalText;
        markColor =  playerRace.getRaceDesign().clrListMarkTextColor;

		widgetTable = new Table();
		widgetTable.setSkin(skin);
		widgetTable.setBounds((int)rect.x, (int)rect.y, (int)rect.width, (int)rect.height);
		widgetTable.setVisible(false);
		widgetTable.debug();
		widgetTable.align(Align.top);
		stage.addActor(widgetTable);
	}
	public void show() {
		widgetTable.clear();
		widgetTable.setVisible(true);
		widgetTable.add(StringDB.getString(type.getName()), "mediumFont", normalColor);
		//TODO:...
	}
	public void hide() {
		widgetTable.setVisible(false);
	}
	public void setStarSystem(StarSystem starSystem) {
		this.starSystem = starSystem;
	}
}
