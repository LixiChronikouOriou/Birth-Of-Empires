package com.lastquestionsoft.lastquestion.ui.researchview;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.Align;
import com.badlogic.gdx.utils.Array;
import com.lastquestionsoft.lastquestion.ScreenManager;
import com.lastquestionsoft.lastquestion.constants.GameConstants;
import com.lastquestionsoft.lastquestion.constants.ResearchType;
import com.lastquestionsoft.lastquestion.general.StringDB;
import com.lastquestionsoft.lastquestion.races.Major;

public class ResearchOverview {
    private Skin skin;
    private Major playerRace;
    private Color normalColor;
    private Color markColor;
    private Table nameTable;
    private Table infoTable;
    private Array<ResearchWidget> widgets;

	public ResearchOverview(ScreenManager manager, Stage stage, Skin skin, float xOffset, float yOffset) {
		this.skin = skin;
		playerRace = manager.getRaceController().getPlayerRace();
        normalColor = playerRace.getRaceDesign().clrNormalText;
        markColor =  playerRace.getRaceDesign().clrListMarkTextColor;
		
	    nameTable = new Table();
        Rectangle rect = GameConstants.coordsToRelative(400, 800, 400, 40);
        nameTable.setBounds((int)(rect.x  + xOffset), (int)rect.y, (int)rect.width, (int)rect.height);
        nameTable.align(Align.center);
        nameTable.setSkin(skin);
        stage.addActor(nameTable);
		nameTable.add(StringDB.getString("RESEARCH_MENUE"), "hugeFont", normalColor);
        nameTable.setVisible(false);
        
        infoTable = new Table();
        rect = GameConstants.coordsToRelative(950, 556, 210, 230);
        infoTable.setBounds((int)(rect.x  + xOffset), (int)(rect.y + yOffset), (int)rect.width, (int)rect.height);
        infoTable.align(Align.top);
        infoTable.setSkin(skin);
        stage.addActor(infoTable);
        infoTable.setVisible(false);
        
        widgets = new Array<ResearchWidget>();
        int spaceX = 0;
        int spaceY = 0;
        int i = 0;
		for(ResearchType rt : ResearchType.values()) {
			if(rt != ResearchType.NONE && rt != ResearchType.UNIQUE) {
    			if(i%3 == 0 && i != 0) {
    				spaceY++;
    				spaceX = 0;
    			}
    			rect = GameConstants.coordsToRelative(35 + spaceX *  289, 529 - spaceY * 285, 235, 215);
    			rect.x += xOffset;
    			rect.y += yOffset;
				ResearchWidget widget = new ResearchWidget(rect, this, manager, stage, skin, rt);
				widgets.add(widget);
				i++;
				spaceX++;
			}
		}
	}
	public void show() {
		nameTable.setVisible(true);
		drawResearchInfo();
		for(ResearchWidget widget : widgets)
			widget.show();
	}
	public void hide() {
		nameTable.setVisible(false);
		infoTable.setVisible(false);
		for(ResearchWidget widget : widgets)
			widget.hide();
	}
	public void redrawWidgets() {
		for(ResearchWidget widget : widgets)
			widget.show();		
	}
	public void drawResearchInfo() {
		infoTable.clear();
		infoTable.add(StringDB.getString("RESEARCHPOINTS"), "mediumFont", normalColor);
		infoTable.row();
        Button.ButtonStyle bs  = new Button.ButtonStyle();
        Button button = new Button(bs);
		button.align(Align.center);
		button.setSkin(skin);
		BitmapFont font = skin.getFont("mediumFont"); 
		String text = StringDB.getString("TOTAL").toUpperCase() + ":";
		button.add(text, "mediumFont", markColor);
		float width = font.getBounds(text).width;
		text = String.format("%d %s", playerRace.getEmpire().getResearchPoints(), StringDB.getString("FP"));
		button.add(text, "mediumFont", markColor).spaceLeft(infoTable.getWidth() - width - font.getBounds(text).width);
		infoTable.add(button);
		infoTable.row();
		infoTable.add(StringDB.getString("RESEARCH_BONI"), "mediumFont", normalColor);
		for(ResearchType rt : ResearchType.values()) {
			if(rt != ResearchType.NONE && rt != ResearchType.UNIQUE) {
				infoTable.row();
		        button = new Button(bs);
				button.align(Align.center);
				button.setSkin(skin);
				text = StringDB.getString(rt.getShortName()).toUpperCase() + ":";
				button.add(text, "mediumFont", markColor);
				width = font.getBounds(text).width;
				text = String.format("%d%%", playerRace.getEmpire().getResearch().getResearchBoni(rt));
				button.add(text, "mediumFont", markColor).spaceLeft(infoTable.getWidth() - width - font.getBounds(text).width);
				infoTable.add(button);
			}
		}
		infoTable.setVisible(true);
	}
}
