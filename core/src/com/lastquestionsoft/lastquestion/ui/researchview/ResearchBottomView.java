package com.lastquestionsoft.lastquestion.ui.researchview;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.Align;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.lastquestionsoft.lastquestion.ScreenManager;
import com.lastquestionsoft.lastquestion.constants.GameConstants;
import com.lastquestionsoft.lastquestion.constants.ResearchType;
import com.lastquestionsoft.lastquestion.races.Major;
import com.lastquestionsoft.lastquestion.races.Research;

public class ResearchBottomView {
	private ScreenManager manager;
	private Skin skin;
	private Major playerRace;
	private Color normalColor;
	private Color markColor;
	private Table bottomTable;
	
	public ResearchBottomView(ScreenManager manager, Stage stage, Skin skin, float xOffset) {
		this.manager = manager;
		this.skin = skin;
		playerRace = manager.getRaceController().getPlayerRace();
		normalColor = new Color(playerRace.getRaceDesign().clrNormalText);
		markColor = new Color(playerRace.getRaceDesign().clrListMarkTextColor);
		
		bottomTable = new Table();
		bottomTable.align(Align.left);
		Rectangle rect = GameConstants.coordsToRelative(40, 170, 1115, 150);
		bottomTable.setBounds((int)(rect.x + xOffset), (int)rect.y, (int)rect.width, (int)rect.height);
		stage.addActor(bottomTable);
		bottomTable.setVisible(false);
	}
	public void show(ResearchType type) {
		Research research = playerRace.getEmpire().getResearch(); 
		bottomTable.clear();
		Table info = new Table();
		String text;		
		if(type == ResearchType.UNIQUE)
			text = research.getResearchInfo().getCurrentResearchComplex().getComplexName();
		else
			text = research.getResearchInfo().getTechName(type.getType());
		Label head = new Label(text, skin, "largeFont", markColor); 
		info.add(head).align(Align.center);
		info.row();
		if(type == ResearchType.UNIQUE)
			text = research.getResearchInfo().getCurrentResearchComplex().getComplexDescription();
		else
			text = research.getResearchInfo().getTechDescription(type.getType());
		float imgWidth = bottomTable.getHeight()*1.2f;
		Label txt = new Label(text, skin, "mediumFont", normalColor);
		txt.setWrap(true);
		info.add(txt).align(Align.left).width(bottomTable.getWidth() - imgWidth);
		bottomTable.add(info);
		String path = "graphics/research/" + type.getImgName() + ".png";
		Image image = new Image(new TextureRegionDrawable(new TextureRegion(manager.loadTextureImmediate(path))));
		bottomTable.add(image).width(imgWidth).height(bottomTable.getHeight());
		bottomTable.setVisible(true);
	}
	public void hide() {
		bottomTable.setVisible(false);
	}
}
