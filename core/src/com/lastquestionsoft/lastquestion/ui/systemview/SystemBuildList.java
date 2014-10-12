package com.lastquestionsoft.lastquestion.ui.systemview;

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
import com.lastquestionsoft.lastquestion.constants.GameConstants;
import com.lastquestionsoft.lastquestion.constants.ResourceTypes;
import com.lastquestionsoft.lastquestion.general.StringDB;
import com.lastquestionsoft.lastquestion.races.Major;
import com.lastquestionsoft.lastquestion.ships.ShipInfo;
import com.lastquestionsoft.lastquestion.starsystem.BuildingInfo;
import com.lastquestionsoft.lastquestion.starsystem.StarSystem;
import com.lastquestionsoft.lastquestion.starsystem.SystemProd;
import com.lastquestionsoft.lastquestion.troops.TroopInfo;
import com.lastquestionsoft.lastquestion.utils.IntPoint;
import com.lastquestionsoft.lastquestion.utils.ScrollEvent;
import com.lastquestionsoft.lastquestion.utils.VerticalScroller;

import java.util.Arrays;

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
    private Color normalColor;
    private Color markColor;
    private Color secondColor;
    private Color oldColor;
    private Label productionLabel;
    private Label storageLabel;
    private Major playerRace;

	public SystemBuildList(final ResourceManager manager,Stage stage, Skin skin, Rectangle position, int type) {
        this.manager = manager;
		this.stage = stage;
		this.skin = skin;
        BitmapFont font = skin.getFont("normalFont");
        buildList = new IntArray();
        uiAtlas = manager.getAssetManager().get("ui/general_ui.pack");
        playerRace = manager.getRaceController().getPlayerRace();
        buildScrollTable = new Table();
        buildScrollTable.align(Align.top);
		buildScroller = new VerticalScroller(buildScrollTable);
		productionTable = new Table();

		selectTexture = manager.getAssetManager().get("ui/listselect.png");
        normalColor = playerRace.getRaceDesign().clrNormalText;
        secondColor = playerRace.getRaceDesign().clrListMarkPenColor;
        markColor =  playerRace.getRaceDesign().clrListMarkTextColor;

		buildScroller.setEventHandler(this);
		buildScroller.setScrollingDisabled(true, false);

		selectedProduction = 0;
		xOffset = position.getWidth();

        String text = "";
        text = StringDB.getString("PRODUCTION");
        productionLabel = new Label(text, skin, "normalFont", secondColor);
        productionLabel.setPosition((int) GameConstants.wToRelative(960) + xOffset, (int) GameConstants.hToRelative(765));
        productionLabel.setAlignment(Align.center);
        text = StringDB.getString("STORAGE");
        storageLabel = new Label(text, skin, "normalFont", secondColor);
        storageLabel.setPosition((int) GameConstants.wToRelative(1076) + xOffset, (int) GameConstants.hToRelative(765));
        storageLabel.setAlignment(Align.center);

        stage.addActor(productionLabel);
        stage.addActor(storageLabel);
        stage.addActor(buildScroller);
		stage.addActor(productionTable);
	}
	private void drawBuildingList() {
		BitmapFont font = skin.getFont("normalFont");
        Rectangle rect = GameConstants.coordsToRelative(370, 640, 420, 360);
        rect.x += xOffset;
        buildScroller.setBounds((int)rect.x, (int)rect.y, (int)rect.width, (int)rect.height);
		float hpadding = GameConstants.wToRelative(80);
		float vpadding = GameConstants.hToRelative(10);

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
            Color fontColor = canAddToAssemblyList ? normalColor : new Color(1.0f, 1.0f, 1.0f, 100/255.0f);
            button.add().width(hpadding/2);
            button.setName(i+"");
            button.add(symbol).size(font.getLineHeight()).spaceRight(hpadding/4).align(Align.left);
            Label info = new Label(text, skin, "normalFont", fontColor);
            info.setTouchable(Touchable.disabled);
			button.add(info).align(Align.left);
			String number = nrounds + "";
            Label turnsNeeded = new Label(number, skin, "normalFont", fontColor);
            turnsNeeded.setTouchable(Touchable.disabled);
			button.add(turnsNeeded).pad(0).spaceLeft((int)(rect.width - font.getBounds(text).width - font.getBounds(number).width - hpadding*2 - symbol.getWidth() - hpadding/4)).align(Align.right);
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
	                    ((Label)buildSelection.getUserObject()).setColor(oldColor);
	                    ((Label)((Label)buildSelection.getUserObject()).getUserObject()).setColor(oldColor);
					}
                    Image shipSelection = new Image(selectTexture);
                    b.getStyle().up = shipSelection.getDrawable();
                    b.getStyle().down = shipSelection.getDrawable();
                    buildSelection = b;
                    oldColor = new Color(((Label)b.getUserObject()).getColor());
                    ((Label)b.getUserObject()).setColor(markColor);
                    ((Label)((Label)b.getUserObject()).getUserObject()).setColor(markColor);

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
    private void addToProdTable(String image, String info, int prod, String store) {
        BitmapFont font = skin.getFont("normalFont");
        Label prodLabel;
        Label storeLabel;
        float hpadding = GameConstants.wToRelative(80);
        String text;
        Color c1 = normalColor;
        Color c2 = normalColor;
        Rectangle rect = new Rectangle(productionTable.getX(), productionTable.getY(), productionTable.getWidth(), productionTable.getHeight());
        productionTable.add(new Image(new TextureRegion(uiAtlas.findRegion(image)))).size(font.getLineHeight()).align(Align.left).spaceRight((int) (hpadding / 4));
        productionTable.add(new Label(StringDB.getString(info) + ":", skin, "normalFont", normalColor)).width((int)(rect.width - hpadding/4 - font.getLineHeight() - productionLabel.getWidth() - storageLabel.getWidth() - (storageLabel.getX() - productionLabel.getX() - productionLabel.getWidth())));
        if(info.equals("FOOD") || info.equals("ENERGY"))
            c1 = prod < 0 ? Color.RED : normalColor;
        if(info.equals("MORAL")) {
            if (prod > 0)
                c1 = Color.GREEN;
            int morale = starSystem.getMorale();
            if(morale > 174) c2 = new Color(0, 250/255.0f, 0, 1.0f); //Fanatic
            else if(morale > 154) c2 = new Color(20/255.0f, 150/255.0f, 20/255.0f, 1.0f); //Loyal
            else if(morale > 130) c2 = new Color(20/255.0f, 150/255.0f, 100/255.0f, 1.0f); //Pleased
            else if(morale > 99) c2 = new Color(150/255.0f, 150/255.0f, 200/255.0f, 1.0f); //Satisfied
            else if(morale > 75) c2 = new Color(160/255.0f, 160/255.0f, 160/255.0f, 1.0f); //Apathetic
            else if(morale > 49) c2 = new Color(200/255.0f, 100/255.0f, 50/255.0f, 1.0f); //Angry
            else if(morale > 29) c2 = new Color(210/255.0f, 80/255.0f, 50/255.0f, 1.0f); //Furious
            else c1 = Color.RED; //Rebellious
        }
        text = prod + "";
        prodLabel = new Label(text, skin, "normalFont", c1);
        prodLabel.setAlignment(Align.center);
        prodLabel.setWidth(productionLabel.getWidth());
        productionTable.add(prodLabel).width(productionLabel.getWidth()).align(Align.center).spaceRight((int)(storageLabel.getX() - productionLabel.getX() - productionLabel.getWidth()));
        storeLabel = new Label(store, skin, "normalFont", c2);
        storeLabel.setAlignment(Align.center);
        storeLabel.setWidth(storeLabel.getWidth());
        productionTable.add(storeLabel).width(storageLabel.getWidth()).align(Align.center);
        productionTable.row();
    }
	private void drawProduction() {
        Rectangle rect = GameConstants.coordsToRelative(824, 755, 310, 350);
		rect.x += xOffset;

        productionTable.setBounds((int)rect.x, (int)rect.y, (int)rect.width, (int)rect.height);
		productionTable.clear();
        SystemProd prod = starSystem.getProduction();
        addToProdTable("foodSmall", "FOOD", prod.getFoodProd(), starSystem.getFoodStore() + "");
        String text = "";
        if(selectedProduction == 0) { //industry menu
            if(prod.getUpdateBuildSpeed() == prod.getBuildingBuildSpeed())
                text = (100 + prod.getBuildingBuildSpeed()) + "%";
            else
                text = (100 + prod.getBuildingBuildSpeed()) + "% " + (100 + prod.getUpdateBuildSpeed()) + "%";
        } else if(selectedProduction == 1) { //ship menu
            text = (prod.getShipYardEfficiency() * (100 + prod.getShipBuildSpeed())/100) + "%";
        } else { //troop menu
            text = (prod.getBarrackEfficiency() * (100 + prod.getTroopBuildSpeed())/100) + "%";
        }
        addToProdTable("industrySmall", "INDUSTRY", prod.getIndustrialProductionByType(selectedProduction), text);
        addToProdTable("energySmall", "ENERGY", prod.getEnergyProd(), "");
        addToProdTable("securitySmall", "SECURITY", prod.getSecurityProd(), "");
        addToProdTable("researchSmall", "RESEARCH", prod.getResearchProd(), "");
        int[] resFromRoutes = new int[ResourceTypes.DERITIUM.getType() + 1];
        Arrays.fill(resFromRoutes, 0);
        int[] resInDistSys = new int[ResourceTypes.DERITIUM.getType() + 1];
        Arrays.fill(resInDistSys, 0);
        if(starSystem.getBlockade() == 0)
            for(int j = 0; j < playerRace.getEmpire().getSystemList().size; j++) {
                StarSystem system = manager.getUniverseMap().getStarSystemAt(playerRace.getEmpire().getSystemList().get(j));
                if(!system.getCoordinates().equals(starSystem.getCoordinates())) {
                    if(system.getBlockade() > 0)
                        continue;
                    for(int i = 0; i < system.getResourceRoutes().size; i++) {
                        IntPoint target = system.getResourceRoutes().get(i).getCoord();
                        if(target.equals(starSystem.getCoordinates())) {
                            int res = system.getResourceRoutes().get(i).getResource();
                            resFromRoutes[res] += system.getResourceStore(res);
                        }
                    }
                    for(int res = ResourceTypes.TITAN.getType(); res <= ResourceTypes.DERITIUM.getType(); res++)
                        if(system.getProduction().getResourceDistributor(res))
                            resInDistSys[res] = system.getResourceStore(res);
                }
            }

        for(int res = ResourceTypes.TITAN.getType(); res <= ResourceTypes.DERITIUM.getType(); res++) {
            ResourceTypes rt = ResourceTypes.fromResourceTypes(res);
            if(resInDistSys[res] > resFromRoutes[res] + starSystem.getResourceStore(res))
                text = "[" + resInDistSys + "]";
            else if (resFromRoutes[res] > 0)
                text = "(" + (starSystem.getResourceStore(res) + resFromRoutes[res]) + ")";
            else
                text = "" + starSystem.getResourceStore(res);
            addToProdTable(rt.getImgName(), rt.getName(), prod.getResourceProd(rt), text);
        }
        addToProdTable("moralSmall", "MORAL", prod.getMoraleProd(), starSystem.getMorale() + "");
        addToProdTable("creditsSmall", "CREDITS", prod.getCreditsProd(), "");
	}
	public void show() {
		productionTable.setVisible(true);
		buildScroller.setVisible(true);
        productionLabel.setVisible(true);
        storageLabel.setVisible(true);
		drawBuildingList();
		drawProduction();
	}
	public void hide() {
		productionTable.setVisible(false);
		buildScroller.setVisible(false);
        productionLabel.setVisible(false);
        storageLabel.setVisible(false);
	}
	public void setStarSystem(StarSystem system) {
		this.starSystem = system;
	}
	@Override
	public void scrollEventY(float pixelsY) {
		//TODO:
	}
}
