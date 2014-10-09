package com.lastquestionsoft.lastquestion.ui.systemview;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ActorGestureListener;
import com.badlogic.gdx.scenes.scene2d.utils.Align;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.IntArray;
import com.lastquestionsoft.lastquestion.ResourceManager;
import com.lastquestionsoft.lastquestion.general.StringDB;
import com.lastquestionsoft.lastquestion.ships.ShipInfo;
import com.lastquestionsoft.lastquestion.starsystem.BuildingInfo;
import com.lastquestionsoft.lastquestion.starsystem.StarSystem;
import com.lastquestionsoft.lastquestion.troops.TroopInfo;
import com.lastquestionsoft.lastquestion.utils.ScrollEvent;
import com.lastquestionsoft.lastquestion.utils.VerticalScroller;

public class SystemBuildList implements ScrollEvent {
	private StarSystem starSystem;
	private Table buildScrollTable;
	private VerticalScroller buildScroller;
	private Table productionTable;
	private Texture selectTexture;
	private Stage stage;
	private Skin skin;
    private IntArray buildList; //holds a pair of integers (index and building id)
    final private ResourceManager manager;
    private TextureAtlas uiAtlas;
    private Button buildSelection = null;
	private int selectedProduction;
	private float xOffset;

	public SystemBuildList(final ResourceManager manager,Stage stage, Skin skin, Rectangle position, int type) {
        this.manager = manager;
		this.stage = stage;
		this.skin = skin;
        buildList = new IntArray();
        uiAtlas = manager.getAssetManager().get("ui/general_ui.pack");
        buildScrollTable = new Table();
        buildScrollTable.align(Align.top);
		buildScroller = new VerticalScroller(buildScrollTable);
		productionTable = new Table();
		productionTable.debug();

		selectTexture = manager.getAssetManager().get("ui/listselect.png");

		buildScroller.setEventHandler(this);
		buildScroller.setScrollingDisabled(true, false);

		selectedProduction = 0;
		xOffset = position.getWidth();
		stage.addActor(buildScroller);
		stage.addActor(productionTable);
	}
	private void drawBuildingList() {
		BitmapFont font = skin.getFont("normalFont");
		float width = 420/1440.0f * Gdx.graphics.getWidth();
		float height = 380/810.0f * Gdx.graphics.getHeight();
		float x = 370/1440.0f * Gdx.graphics.getWidth();
		float y = 650/810.0f * Gdx.graphics.getHeight() - height;
		x += xOffset;
		buildScroller.setBounds(x, y, width, height);
		float hpadding = 80/1440.0f * Gdx.graphics.getWidth();
		float vpadding = 10/810.0f * Gdx.graphics.getHeight();

		buildList.clear();
		buildScrollTable.clear();
		if(selectedProduction == 0) {
	        for (int i = 0; i < starSystem.getBuildableUpdates().size; i++)
	            buildList.add(starSystem.getBuildableUpdates().get(i) * (-1));
	        for (int i = 0; i < starSystem.getBuildableBuildings().size; i++)
	            buildList.add(starSystem.getBuildableBuildings().get(i));
		} else if(selectedProduction == 1) {
	        for (int i = 0; i < starSystem.getBuildableShips().size; i++)
	            buildList.add(starSystem.getBuildableShips().get(i));
		} else {
	        for (int i = 0; i < starSystem.getBuildableTroops().size; i++)
	            buildList.add(starSystem.getBuildableTroops().get(i) + 20000);
		}

		for(int i = 0; i < buildList.size; i++) {
	        Button.ButtonStyle bs  = new Button.ButtonStyle();
	        Button button = new Button(bs);
			button.align(Align.top);
			button.setSkin(skin);
            Image symbol = new Image();
            symbol.setTouchable(Touchable.disabled);
            String text = "";
            if(selectedProduction == 0) {
	            BuildingInfo bi = manager.getBuildingInfo(Math.abs(buildList.get(i)));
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
	            if(buildList.get(i) < 0)
	            	text = StringDB.getString("UPGRADING", false, bi.getBuildingName());
	            else
	            	text = bi.getBuildingName();
            } else if(selectedProduction == 1) {
            	ShipInfo si = manager.getShipInfos().get(buildList.get(i)-10000);
            	text = si.getShipClass() + "-" + StringDB.getString("CLASS");
            } else if(selectedProduction == 2) {
            	TroopInfo ti = manager.getTroopInfos().get(buildList.get(i) - 20000);
            	text = ti.getName();
            }

            int nrounds = starSystem.neededRoundsToBuild(buildList.get(i), false, starSystem.getManager().isActive());
            boolean canAddToAssemblyList = starSystem.getAssemblyList().makeEntry(buildList.get(i), starSystem.getCoordinates(), manager.getUniverseMap().getStarSystems(), true);
            Color fontColor = canAddToAssemblyList ? Color.WHITE : new Color(1.0f, 1.0f, 1.0f, 100/255.0f);
            button.add().width(hpadding/2);
            button.setName(i+"");
            button.add(symbol).size(font.getLineHeight()).align(Align.left);
            Label info = new Label(text, skin, "normalFont", fontColor);
            info.setTouchable(Touchable.disabled);
			button.add(info).align(Align.left);
			String number = nrounds + "";
            Label turnsNeeded = new Label(number, skin, "normalFont", fontColor);
            turnsNeeded.setTouchable(Touchable.disabled);
			button.add(turnsNeeded).pad(0).spaceLeft((int)(width - font.getBounds(text).width - font.getBounds(number).width - hpadding*2 - symbol.getWidth())).align(Align.right);
			button.add().width(hpadding/2);
			button.setUserObject(info);
			info.setUserObject(turnsNeeded);

			ActorGestureListener gestureListener = new ActorGestureListener() {
				@Override
				public void tap(InputEvent event, float x, float y, int count, int button) {
					Button b = (Button)event.getTarget();
					int i = Integer.parseInt(b.getName());
					if(!starSystem.getAssemblyList().makeEntry(buildList.get(i), starSystem.getCoordinates(), manager.getUniverseMap().getStarSystems(), true))
						return; //nothing to do here

					if(buildSelection != null) {
						buildSelection.getStyle().up = null;
						buildSelection.getStyle().down = null;
	                    ((Label)buildSelection.getUserObject()).setColor(Color.WHITE);
	                    ((Label)((Label)buildSelection.getUserObject()).getUserObject()).setColor(Color.WHITE);
					}
                    Image shipSelection = new Image(selectTexture);
                    b.getStyle().up = shipSelection.getDrawable();
                    b.getStyle().down = shipSelection.getDrawable();
                    buildSelection = b;
                    Color c = manager.getRaceController().getPlayerRace().getRaceDesign().clrGalaxySectorText;
                    ((Label)b.getUserObject()).setColor(c);
                    ((Label)((Label)b.getUserObject()).getUserObject()).setColor(c);

    				if(count >= 2) {
    					if(selectedProduction == 0) {
	    					BuildingInfo bi = manager.getBuildingInfo(buildList.get(i));
	    					//TODO: add into assembly list!!!
	    					System.out.println("Double tapped: " + bi.getBuildingName());
    					}
    					show();
    				}
				}
			};
			button.addListener(gestureListener);
			buildScrollTable.add(button).spaceBottom(vpadding);
			buildScrollTable.row();
		}
	}
	private void drawProduction() {
		BitmapFont font = skin.getFont("normalFont");
		float width = 310/1440.0f * Gdx.graphics.getWidth();
		float height = 335/810.0f * Gdx.graphics.getHeight();
		float x = 830/1440.0f * Gdx.graphics.getWidth();
		float y = 745/810.0f * Gdx.graphics.getHeight() - height;
		x += xOffset;
		productionTable.setBounds(x, y, width, height);
		productionTable.clear();
		productionTable.add(new Image(new TextureRegion(uiAtlas.findRegion("foodSmall")))).size(font.getLineHeight()).align(Align.left);
		productionTable.row();
		productionTable.add(new Image(new TextureRegion(uiAtlas.findRegion("industrySmall")))).size(font.getLineHeight()).align(Align.left);
		productionTable.row();
		productionTable.add(new Image(new TextureRegion(uiAtlas.findRegion("energySmall")))).size(font.getLineHeight()).align(Align.left);
		productionTable.row();
		productionTable.add(new Image(new TextureRegion(uiAtlas.findRegion("securitySmall")))).size(font.getLineHeight()).align(Align.left);
		productionTable.row();
		productionTable.add(new Image(new TextureRegion(uiAtlas.findRegion("researchSmall")))).size(font.getLineHeight()).align(Align.left);
		productionTable.row();
		productionTable.add(new Image(new TextureRegion(uiAtlas.findRegion("titanSmall")))).size(font.getLineHeight()).align(Align.left);
		productionTable.row();
		productionTable.add(new Image(new TextureRegion(uiAtlas.findRegion("deuteriumSmall")))).size(font.getLineHeight()).align(Align.left);
		productionTable.row();
		productionTable.add(new Image(new TextureRegion(uiAtlas.findRegion("duraniumSmall")))).size(font.getLineHeight()).align(Align.left);
		productionTable.row();
		productionTable.add(new Image(new TextureRegion(uiAtlas.findRegion("crystalSmall")))).size(font.getLineHeight()).align(Align.left);
		productionTable.row();
		productionTable.add(new Image(new TextureRegion(uiAtlas.findRegion("Deritium")))).size(font.getLineHeight()).align(Align.left);
		productionTable.row();
		productionTable.add(new Image(new TextureRegion(uiAtlas.findRegion("moralSmall")))).size(font.getLineHeight()).align(Align.left);
		productionTable.row();
		productionTable.add(new Image(new TextureRegion(uiAtlas.findRegion("creditsSmall")))).size(font.getLineHeight()).align(Align.left);
	}
	public void show() {
		productionTable.setVisible(true);
		buildScroller.setVisible(true);
		drawBuildingList();
		drawProduction();
	}
	public void hide() {
		productionTable.setVisible(false);
		buildScroller.setVisible(false);
	}
	public void setStarSystem(StarSystem system) {
		this.starSystem = system;
	}
	@Override
	public void scrollEventY(float pixelsY) {
		//TODO:
	}
}
