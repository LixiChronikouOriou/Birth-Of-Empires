package com.lastquestionsoft.lastquestion.ui.diplomacyview;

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
import com.lastquestionsoft.lastquestion.general.StringDB;
import com.lastquestionsoft.lastquestion.races.Major;

public class DiplomacyBottomView {
	private ScreenManager manager;
	private Skin skin;
	private Major playerRace;
	private Color normalColor;
	private Color markColor;
	private Table bottomTable;
	
	public DiplomacyBottomView(ScreenManager manager, Stage stage, Skin skin, float xOffset) {
		this.manager = manager;
		this.skin = skin;
		playerRace = manager.getRaceController().getPlayerRace();
		normalColor = playerRace.getRaceDesign().clrNormalText;
		markColor = playerRace.getRaceDesign().clrListMarkTextColor;
		
		bottomTable = new Table();
		bottomTable.align(Align.left);
		Rectangle rect = GameConstants.coordsToRelative(40, 170, 915, 150);
		bottomTable.setBounds((int)(rect.x + xOffset), (int)rect.y, (int)rect.width, (int)rect.height);
		stage.addActor(bottomTable);
		bottomTable.setVisible(false);
	}
    public void show() {
        show("", "");
    }
	public void show(String headline, String text) {
		bottomTable.clear();
		float headHeight = GameConstants.hToRelative(30);
        if(headline.equals(""))
            headline = StringDB.getString("NO_DIPLOMATIC_NEWS");
		Label head = new Label(headline, skin, "largeFont", markColor); 
		bottomTable.add(head).align(Align.topLeft).height((int)headHeight);
		bottomTable.row();
		
		Label txt = new Label(text, skin, "normalFont", normalColor);
		txt.setWrap(true);
		bottomTable.add(txt).width((int)bottomTable.getWidth()).height((int)(bottomTable.getHeight()-headHeight));
		bottomTable.setVisible(true);
	}
	public void hide() {
		bottomTable.setVisible(false);
	}
}
