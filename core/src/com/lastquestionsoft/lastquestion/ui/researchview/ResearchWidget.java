package com.lastquestionsoft.lastquestion.ui.researchview;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.lastquestionsoft.lastquestion.ResourceManager;
import com.lastquestionsoft.lastquestion.constants.ResearchType;
import com.lastquestionsoft.lastquestion.races.Major;

public class ResearchWidget {
	private Major playerRace;
	private Table widgetTable;
	private ResearchType type;
    private Color normalColor;

	public ResearchWidget(Rectangle rect, ResourceManager manager, Stage stage, Skin skin, ResearchType rt) {
		this.type = rt;
		playerRace = manager.getRaceController().getPlayerRace();
		normalColor = playerRace.getRaceDesign().clrNormalText;
		
		widgetTable = new Table();
		widgetTable.setSkin(skin);
		widgetTable.setBounds((int)rect.x, (int)rect.y, (int)rect.width, (int)rect.height);
		widgetTable.setVisible(false);
		widgetTable.debug();
		stage.addActor(widgetTable);
	}
	public void show() {
		widgetTable.clear();	
		widgetTable.setVisible(true);	
	}
	public void hide(){
		widgetTable.setVisible(false);
	}
}
