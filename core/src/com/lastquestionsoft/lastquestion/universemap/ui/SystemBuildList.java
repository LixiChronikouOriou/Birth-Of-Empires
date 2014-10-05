package com.lastquestionsoft.lastquestion.universemap.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.Align;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.IntArray;
import com.lastquestionsoft.lastquestion.ResourceManager;
import com.lastquestionsoft.lastquestion.starsystem.BuildingInfo;
import com.lastquestionsoft.lastquestion.starsystem.StarSystem;

public class SystemBuildList implements ScrollEvent {
	private StarSystem starSystem;
	private Table scrollTable;
	private VerticalScroller scroller;
	private Stage stage;
    private IntArray buildList; //holds a pair of integers (index and building id)
    private ResourceManager manager;
    private TextureAtlas uiAtlas;

	public SystemBuildList(ResourceManager manager, StarSystem starSystem, Stage stage, Skin skin, Rectangle position, int type) {
        this.manager = manager;
		this.starSystem = starSystem;
		this.stage = stage;
        buildList = new IntArray();
        uiAtlas = manager.getAssetManager().get("ui/general_ui.pack");
		scrollTable = new Table();
		scrollTable.align(Align.top);
		scrollTable.setSkin(skin);
		float width = 420/1440.0f * Gdx.graphics.getWidth();
		float height = 650/1440.0f * Gdx.graphics.getHeight();
		float x = position.width + 370/1440.0f * Gdx.graphics.getWidth();
		float y = 650/810.0f * Gdx.graphics.getHeight() - height;
		float vpadding = 80/1440.0f * Gdx.graphics.getWidth();
		scroller = new VerticalScroller(scrollTable);
		scroller.setEventHandler(this);
		scroller.setScrollingDisabled(true, false);
		scroller.setBounds(x, y, width, height);
		BitmapFont font = skin.getFont("normalFont");
        if(type == 0) {
            for (int i = 0; i < starSystem.getBuildableUpdates().size; i++)
                buildList.add(starSystem.getBuildableUpdates().get(i));
            for (int i = 0; i < starSystem.getBuildableBuildings().size; i++)
                buildList.add(starSystem.getBuildableBuildings().get(i));
        }
		for(int i = 0; i < buildList.size; i++) {
            //TODO: handle other types too
            Image symbol = new Image();
            BuildingInfo bi = manager.getBuildingInfo(buildList.get(i));
            if(bi.getFoodProd() > 0 || bi.getFoodBonus() > 0)
                symbol.setDrawable(new TextureRegionDrawable(uiAtlas.findRegion("foodSmall")));
            else if(bi.getIndustryPointsProd() > 0 || bi.getIndustryBonus() > 0)
                symbol.setDrawable(new TextureRegionDrawable(uiAtlas.findRegion("industrySmall")));
            else if(bi.getEnergyProd() > 0 || bi.getEnergyBonus() > 0)
                symbol.setDrawable(new TextureRegionDrawable(uiAtlas.findRegion("energySmall")));
            else if(bi.getSecurityPointsProd() > 0 || bi.getSecurityBonus() > 0)
                symbol.setDrawable(new TextureRegionDrawable(uiAtlas.findRegion("securitySmall")));
            else if(bi.getResearchPointsProd() > 0 || bi.getResearchBonus() > 0)
                symbol.setDrawable(new TextureRegionDrawable(uiAtlas.findRegion("researchSmall")));
            else if(bi.getTitanProd() > 0 || bi.getTitanBonus() > 0)
                symbol.setDrawable(new TextureRegionDrawable(uiAtlas.findRegion("titanSmall")));
            else if(bi.getDeuteriumProd() > 0 || bi.getDeuteriumBonus() > 0)
                symbol.setDrawable(new TextureRegionDrawable(uiAtlas.findRegion("deuteriumSmall")));
            else if(bi.getDuraniumProd() > 0 || bi.getDuraniumBonus() > 0)
                symbol.setDrawable(new TextureRegionDrawable(uiAtlas.findRegion("duraniumSmall")));
            else if(bi.getCrystalProd() > 0 || bi.getCrystalBonus() > 0)
                symbol.setDrawable(new TextureRegionDrawable(uiAtlas.findRegion("crystalSmall")));
            else if(bi.getIridiumProd() > 0 || bi.getIridiumBonus() > 0)
                symbol.setDrawable(new TextureRegionDrawable(uiAtlas.findRegion("iridiumSmall")));
            else if(bi.getDeritiumProd() > 0 || bi.getDeritiumBonus() > 0)
                symbol.setDrawable(new TextureRegionDrawable(uiAtlas.findRegion("Deritium")));
            else if(bi.getCredits() > 0 || bi.getCreditsBonus() > 0)
                symbol.setDrawable(new TextureRegionDrawable(uiAtlas.findRegion("creditsSmall")));

            scrollTable.add(symbol).pad(0).spaceLeft(0).spaceRight(vpadding/8).spaceBottom((int)(height/25)).align(Align.left);
			String text = bi.getBuildingName();
            Label info = new Label(text, skin, "normalFont", Color.WHITE);
            info.setName(i +"");
			scrollTable.add(info).pad(0).spaceLeft(0).spaceBottom((int)(height/25)).align(Align.left);
			String number = i + ""; //TODO: calculate number of turns needed
            Label turnsNeeded = new Label(number, skin, "normalFont", Color.WHITE);
            info.setUserObject(turnsNeeded);
			scrollTable.add(turnsNeeded).pad(0).spaceLeft((int)(width - font.getBounds(text).width - font.getBounds(number).width - vpadding*2 - symbol.getWidth())).spaceBottom((int)(height/25)).align(Align.right);
			scrollTable.row();
		}
        //TODO: continue
		scrollTable.debug();
		scroller.debug();
		stage.addActor(scroller);
	}

	@Override
	public void scrollEventY(float pixelsY) {
		//TODO:
	}
}
