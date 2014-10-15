package com.lastquestionsoft.lastquestion.ui.systemview;

import java.util.Arrays;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle;
import com.badlogic.gdx.scenes.scene2d.ui.VerticalGroup;
import com.badlogic.gdx.scenes.scene2d.utils.ActorGestureListener;
import com.badlogic.gdx.scenes.scene2d.utils.Align;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.IntArray;
import com.lastquestionsoft.lastquestion.ScreenManager;
import com.lastquestionsoft.lastquestion.constants.GameConstants;
import com.lastquestionsoft.lastquestion.constants.ResourceTypes;
import com.lastquestionsoft.lastquestion.constants.WorkerType;
import com.lastquestionsoft.lastquestion.galaxy.ResourceRoute;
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

public class SystemBuildList implements ScrollEvent {
	private StarSystem starSystem;
	private VerticalGroup buildScrollTable;
	private VerticalScroller buildScroller;
	private VerticalGroup assemblyListGroup;
	private Table productionTable;
	private Table starSystemNameTable;
	private Table resourcesTable;
	private Table workerTable;
	private Texture selectTexture;
	private Skin skin;
    private IntArray buildList; //holds a pair of integers (index and building id)
    final private ScreenManager manager;
    private TextureAtlas uiAtlas;
	private TextureAtlas shipAtlas; //TODO: add troop and building atlas
    private Button buildSelection = null;
	private int selectedProduction;
	private float xOffset;
    private Color normalColor;
    private Color secondColor;
    private Color markColor;
    private Color markPenColor;
    private Color smallBtnColor;
    private Color oldColor;
    private Label productionLabel;
    private Label storageLabel;
    private Label orderLabel;
    private Label turnLabel;
    private TextButton structuresButton;
    private TextButton shipyardButton;
    private TextButton barrackButton;
    private TextButton buyButton;
    private TextButton deleteButton;
    private TextButton infoButton;
    private TextButton descButton;
    private TextButton okButton;
    private TextButton cancelButton;
    private boolean clickedOnBuyButton;
    private boolean clickedOnDeleteButton;
    private Major playerRace;
    private Stage stage;

	public SystemBuildList(final ScreenManager manager,Stage stage, Skin skin, Rectangle position, int type) {
        this.manager = manager;
		this.skin = skin;
		this.stage = stage;
        buildList = new IntArray();
        uiAtlas = manager.getAssetManager().get("ui/general_ui.pack");
        shipAtlas = manager.getAssetManager().get("data/ships/ships.pack");
        playerRace = manager.getRaceController().getPlayerRace();
        buildScrollTable = new VerticalGroup();
        buildScrollTable.align(Align.top);
		buildScroller = new VerticalScroller(buildScrollTable);
		productionTable = new Table();
        starSystemNameTable = new Table();
		xOffset = position.getWidth();
        Rectangle rect = GameConstants.coordsToRelative(366, 810, 425, 60);
        starSystemNameTable.setBounds((int)(rect.x  + xOffset), (int)rect.y, (int)rect.width, (int)rect.height);
        starSystemNameTable.align(Align.center);
        starSystemNameTable.setSkin(skin);

		selectTexture = manager.getAssetManager().get("ui/listselect.png");
        normalColor = playerRace.getRaceDesign().clrNormalText;
        secondColor = playerRace.getRaceDesign().clrSecondText;
        markPenColor = playerRace.getRaceDesign().clrListMarkPenColor;
        markColor =  playerRace.getRaceDesign().clrListMarkTextColor;
        smallBtnColor = playerRace.getRaceDesign().clrSmallBtn;

		buildScroller.setEventHandler(this);
		buildScroller.setScrollingDisabled(true, false);

		selectedProduction = 0;

        String text = "";
        text = StringDB.getString("PRODUCTION");
        productionLabel = new Label(text, skin, "normalFont", markPenColor);
        productionLabel.setPosition((int) GameConstants.wToRelative(960) + xOffset, (int) GameConstants.hToRelative(765));
        productionLabel.setAlignment(Align.center);
        text = StringDB.getString("STORAGE");
        storageLabel = new Label(text, skin, "normalFont", markPenColor);
        storageLabel.setPosition((int) GameConstants.wToRelative(1076) + xOffset, (int) productionLabel.getY());
        storageLabel.setAlignment(Align.center);
        text = StringDB.getString("JOB");
        orderLabel = new Label(text, skin, "normalFont", markColor);
        orderLabel.setPosition((int) GameConstants.wToRelative(478) + xOffset, (int) GameConstants.hToRelative(670));
        orderLabel.setAlignment(Align.center);
        text = StringDB.getString("ROUND");
        turnLabel = new Label(text, skin, "normalFont", markColor);
        turnLabel.setPosition((int) GameConstants.wToRelative(750) + xOffset, (int) orderLabel.getY());
        turnLabel.setAlignment(Align.center);

        if(!skin.has("button_small", Sprite.class)) {
        	TextureAtlas buttonAtlas = manager.getAssetManager().get("ui/" + playerRace.getPrefix() + "ui.pack");
        	TextureRegion buttonTex = new TextureRegion(buttonAtlas.findRegion(playerRace.getPrefix() + "button_small"));
        	buttonTex.getTexture().setFilter(TextureFilter.MipMapLinearLinear, TextureFilter.Linear);
        	skin.add("button_small", new Sprite(buttonTex));
        }
        TextButtonStyle style = new TextButtonStyle(skin.get("default", TextButtonStyle.class));
		style.font = skin.getFont("normalFont");
        style.fontColor = smallBtnColor;
        style.disabledFontColor = Color.DARK_GRAY;
        style.up = skin.getDrawable("button_small");
        style.down = skin.newDrawable("button_small", Color.LIGHT_GRAY);
        style.over = skin.newDrawable("button_small");
        style.disabled = skin.newDrawable("button_small", Color.DARK_GRAY);
        structuresButton = new TextButton(StringDB.getString("BTN_BAUHOF"), style);
        rect = GameConstants.coordsToRelative(363, 260, 133, 30);
        float buttonpadding = GameConstants.wToRelative(15);
        structuresButton.setBounds((int)(rect.x + xOffset), (int)rect.y, (int)rect.width, (int)rect.height);
        shipyardButton = new TextButton(StringDB.getString("BTN_DOCKYARD"), style);
        shipyardButton.setBounds((int)(structuresButton.getX() + structuresButton.getWidth() + buttonpadding), (int)rect.y, (int)rect.width, (int)rect.height);
        barrackButton = new TextButton(StringDB.getString("BTN_BARRACK"), style);
        barrackButton.setBounds((int)(shipyardButton.getX() + shipyardButton.getWidth() + buttonpadding), (int)rect.y, (int)rect.width, (int)rect.height);
        ClickListener structuresListener = new ClickListener() {
        	@Override
			public boolean touchDown (InputEvent event, float x, float y, int pointer, int button) {
        		TextButton tb = (TextButton)event.getTarget();
        		if(!tb.isDisabled()) {
	        		if(tb.equals(structuresButton))
	        			selectedProduction = 0;
	        		else if(tb.equals(shipyardButton))
	        			selectedProduction = 1;
	        		else
	        			selectedProduction = 2;
	        		drawBuildingList();
	        		drawResourceTable();
        		}
        		return true;
        	}
        };
        for(Actor a : structuresButton.getChildren())
        	a.setTouchable(Touchable.disabled);
        structuresButton.addListener(structuresListener);
        for(Actor a : shipyardButton.getChildren())
        	a.setTouchable(Touchable.disabled);
        shipyardButton.addListener(structuresListener);
        for(Actor a : barrackButton.getChildren())
        	a.setTouchable(Touchable.disabled);
        barrackButton.addListener(structuresListener);

        assemblyListGroup = new VerticalGroup();
        buyButton = new TextButton(StringDB.getString("BTN_BUY"), style);
        //830, 375, 320, 240
        rect = GameConstants.coordsToRelative(855, 130, 133, 30);
        buyButton.setBounds((int)(rect.x + xOffset), (int)rect.y, (int)rect.width, (int)rect.height);
        deleteButton = new TextButton(StringDB.getString("BTN_CANCEL"), style);
        rect = GameConstants.coordsToRelative(1002, 130, 133, 30);
        deleteButton.setBounds((int)(rect.x + xOffset), (int)rect.y, (int)rect.width, (int)rect.height);
        //TODO: add button actions

        resourcesTable = new Table();
        workerTable = new Table();

        stage.addActor(buildScroller);
		stage.addActor(productionTable);
        stage.addActor(starSystemNameTable);
        stage.addActor(productionLabel);
        stage.addActor(storageLabel);
        stage.addActor(orderLabel);
        stage.addActor(turnLabel);
        stage.addActor(structuresButton);
        stage.addActor(shipyardButton);
        stage.addActor(barrackButton);
        stage.addActor(assemblyListGroup);
        stage.addActor(buyButton);
        stage.addActor(deleteButton);
        stage.addActor(resourcesTable);
        stage.addActor(workerTable);

        clickedOnDeleteButton = false;
        clickedOnBuyButton = false;
	}
	/**
	 * Function draws the buildable building/ships/troops
	 */
	private void drawBuildingList() {
		starSystemNameTable.clear();
		starSystemNameTable.add(starSystem.getName(), "hugeFont", secondColor);
		BitmapFont font = skin.getFont("normalFont");
        Rectangle rect = GameConstants.coordsToRelative(360, 640, 440, 360);
        rect.x += xOffset;
        buildScroller.setBounds((int)rect.x, (int)rect.y, (int)rect.width, (int)rect.height);
		float hpadding = GameConstants.wToRelative(30);
		float vpadding = GameConstants.hToRelative(10);
		if(starSystem.getBuildableShips().size > 0)
			shipyardButton.setDisabled(false);
		else
			shipyardButton.setDisabled(true);
		if(starSystem.getBuildableTroops().size > 0)
			barrackButton.setDisabled(false);
		else
			barrackButton.setDisabled(true);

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
		Button sel = null;

		for(int i = 0; i < buildList.size; i++) {
	        Button.ButtonStyle bs  = new Button.ButtonStyle();
	        Button button = new Button(bs);
			button.align(Align.center);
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
            int spaceLeft = (int)(rect.width - font.getBounds(text).width - font.getBounds(number).width - hpadding*2 - symbol.getWidth() - hpadding/4);
			button.add(turnsNeeded).pad(0).spaceLeft(spaceLeft < 0 ? 0 : spaceLeft).align(Align.right);
			button.add().width(hpadding/2).height(font.getLineHeight() + vpadding);
			button.setUserObject(info);
			info.setUserObject(turnsNeeded);
			if(buildSelection != null) {
				int oldIdx = Integer.parseInt(buildSelection.getName());
				if(oldIdx == i)
					sel = button;
			}
			if(i == 0 && sel == null) {
				sel = button;
			}

			ActorGestureListener gestureListener = new ActorGestureListener() {
				@Override
				public void tap(InputEvent event, float x, float y, int count, int button) {
					Button b = (Button)event.getTarget();
					int i = Integer.parseInt(b.getName());

					markBuildListSelected(b);
					drawResourceTable();

    				if(count >= 2) {
    					int id = buildList.get(i);
    					int runningNumber = Math.abs(id);

    					if(id < 10000)
    						starSystem.getAssemblyList().calculateNeededResources(manager.getBuildingInfo(runningNumber), null, null, starSystem.getAllBuildings(), id, playerRace.getEmpire().getResearch().getResearchInfo());
    					else if(id < 20000 && starSystem.getBuildableShips().size > 0)
    						starSystem.getAssemblyList().calculateNeededResources(null, manager.getShipInfos().get(id - 10000), null, starSystem.getAllBuildings(), id, playerRace.getEmpire().getResearch().getResearchInfo());
    					else if(starSystem.getBuildableTroops().size > 0)
    						starSystem.getAssemblyList().calculateNeededResources(null, null, manager.getTroopInfos().get(id - 20000), starSystem.getAllBuildings(), id, playerRace.getEmpire().getResearch().getResearchInfo());

    					if(starSystem.getAssemblyList().makeEntry(id, starSystem.getCoordinates(), manager.getUniverseMap().getStarSystems(), false)) {
    						if(runningNumber < 10000 && manager.getBuildingInfo(runningNumber).getMaxInEmpire() > 0) {
    							manager.getGlobalBuildings().addGlobalBuilding(playerRace.getRaceId(), runningNumber);

    							for(int k = 0; k < playerRace.getEmpire().getSystemList().size; k++) {
    								StarSystem other = manager.getUniverseMap().getStarSystemAt(playerRace.getEmpire().getSystemList().get(k));
    								other.assemblyListCheck(manager.getBuildingInfos());
    							}
    						} else if(id < 0 || runningNumber < 10000 && manager.getBuildingInfo(runningNumber).getMaxInSystem().number > 0)
    							starSystem.assemblyListCheck(manager.getBuildingInfos());
    							playerRace.reflectPossibleResearchOrSecurityWorkerChange(starSystem.getCoordinates(), true, true);
    						show();
    					}
    				}
				}
			};
			button.addListener(gestureListener);
			buildScrollTable.addActor(button);
		}

		stage.draw(); //this is needed to validate layout before marking selection
		markBuildListSelected(sel);
	}
	private void markBuildListSelected(Button b) {
		if(buildSelection != null) {
			buildSelection.getStyle().up = null;
			buildSelection.getStyle().down = null;
            ((Label)buildSelection.getUserObject()).setColor(oldColor);
            ((Label)((Label)buildSelection.getUserObject()).getUserObject()).setColor(oldColor);
		}
		if(b == null)
			b = buildSelection;
		Image itemSelection = new Image(selectTexture);
        b.getStyle().up = itemSelection.getDrawable();
        b.getStyle().down = itemSelection.getDrawable();
        oldColor = new Color(((Label)b.getUserObject()).getColor());
        ((Label)b.getUserObject()).setColor(markColor);
        ((Label)((Label)b.getUserObject()).getUserObject()).setColor(markColor);
        buildSelection = b;
	}
	/**
	 * Helper function to add an item in the productiontable
	 */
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
	/**
	 * Function draws the production table - info about the system's production
	 */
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
	/**
	 * Function draws the current build queue
	 */
	private void drawAssemblyList() {
		BitmapFont font = skin.getFont("smallFont");
		float hpadding = GameConstants.wToRelative(20);
		float vpadding = GameConstants.hToRelative(30);
        Rectangle rect = GameConstants.coordsToRelative(830, 375, 320, 240);
        rect.x += xOffset;
        assemblyListGroup.setBounds((int)rect.x, (int)rect.y, (int)rect.width, (int)rect.height);
        assemblyListGroup.clear();
        for(int i = 0; i < GameConstants.ALE; i++) {
        	int assemblyListEntry = starSystem.getAssemblyList().getAssemblyListEntry(i);
    		String graphicName = "";
    		String text = "";
    		String turns = "";
            Image symbol = new Image();
            symbol.setTouchable(Touchable.disabled);

            if(assemblyListEntry != 0) {
            	if(i == 0) {
            		//TODO: check that it's not some neverready, or shipyard is active etc...
            		buyButton.setVisible(true);
            		deleteButton.setVisible(true);
            	}
        		TextureAtlas atlas = null;
        		if(assemblyListEntry < 0) {
        			text = StringDB.getString("UPGRADING", false, manager.getBuildingInfo(Math.abs(assemblyListEntry)).getBuildingName());
        			//FIXME: enable when graphics are added graphicName = manager.getBuildingInfo(assemblyListEntry).getGraphicFileName();
        		} else if(assemblyListEntry < 10000) {
        			text = manager.getBuildingInfo(assemblyListEntry).getBuildingName();
        			//FIXME: graphicName = manager.getBuildingInfo(assemblyListEntry).getGraphicFileName();
        		} else if(assemblyListEntry < 20000) {
        			text = manager.getShipInfos().get(assemblyListEntry - 10000).getShipClass() + "-" + StringDB.getString("CLASS");
        			graphicName = manager.getShipInfos().get(assemblyListEntry - 10000).getShipClass();
        			atlas = shipAtlas;
        		} else {
        			text = manager.getTroopInfos().get(assemblyListEntry - 20000).getName();
        			//FIXME: graphicName = manager.getTroopInfos().get(assemblyListEntry - 20000).getGraphicFile();
        		}
        		turns = "" + starSystem.neededRoundsToBuild(i, true);
                if(!graphicName.equals(""))
                	symbol.setDrawable(new TextureRegionDrawable(atlas.findRegion(graphicName)));
        	} else if(i == 0) {
        		text = StringDB.getString("COMMODITIES");
        		buyButton.setVisible(false);
        		deleteButton.setVisible(false);
        	}
            Button.ButtonStyle bs  = new Button.ButtonStyle();
            Button button = new Button(bs);
            button.setName(i+"");
    		button.align(Align.center);
    		button.setSkin(skin);
    		button.add(symbol).size(vpadding).spaceLeft(hpadding).align(Align.left);
    		Color fontColor = i != 0 ? normalColor : markColor;
    		Label textLabel = new Label(text, skin, "smallFont", fontColor);
    		textLabel.setTouchable(Touchable.disabled);
    		button.add(textLabel).spaceLeft(hpadding/4);
    		Label turnLabel = new Label(turns, skin, "smallFont", fontColor);
    		turnLabel.setTouchable(Touchable.disabled);
    		int spaceLeft = (int)(rect.width - font.getBounds(text).width - hpadding*2 - font.getBounds(turns).width - symbol.getWidth());
    		button.add(turnLabel).pad(0).spaceLeft(spaceLeft < 0 ? 0 : spaceLeft).align(Align.right);

    		ActorGestureListener gestureListener = new ActorGestureListener() {
				@Override
				public void tap(InputEvent event, float x, float y, int count, int button) {
					Button b = (Button)event.getTarget();
					int index = Integer.parseInt(b.getName());
					int assemblyListEntry = starSystem.getAssemblyList().getAssemblyListEntry(index);
					int runningNumber = Math.abs(assemblyListEntry);

					if(count >= 2) {
						if(assemblyListEntry != 0) {
							if(index == 0) {
								//TODO: move this to confirm button
						        clickedOnDeleteButton = false;
						        clickedOnBuyButton = false;
						        for(int j = ResourceTypes.TITAN.getType(); j <= ResourceTypes.DERITIUM.getType(); j++) {
						        	int getBackRes = starSystem.getAssemblyList().getNeededResourceInAssemblyList(0, j);
						        	for(int k = 0; k < playerRace.getEmpire().getSystemList().size; k++) {
						        		IntPoint coord = playerRace.getEmpire().getSystemList().get(k);
						        		if(!coord.equals(starSystem.getCoordinates())) {
						        			StarSystem other = manager.getUniverseMap().getStarSystemAt(coord);
						        			for(int l = 0; l < other.getResourceRoutes().size; l++) {
						        				ResourceRoute rl = other.getResourceRoutes().get(l);
						        				if(rl.getCoord().equals(starSystem.getCoordinates()))
						        					if(rl.getResource() == j)
						        						if(rl.getPercent() > 0) {
							        						int back = starSystem.getAssemblyList().getNeededResourceInAssemblyList(0, j) * rl.getPercent()/100;
							        						other.addResourceStore(j, back);
							        						getBackRes -= back;
							        					}
						        			}
						        		}
						        	}
						        	starSystem.addResourceStore(j, getBackRes);
						        }
						        if(starSystem.getAssemblyList().getWasBuildingBought()) {
						        	playerRace.getEmpire().setCredits(starSystem.getAssemblyList().getBuildCosts());
						        	//Correct the prices on the market
						        	//also call with notAtMarket == true!!!
						        	for(int j = ResourceTypes.TITAN.getType(); j <= ResourceTypes.IRIDIUM.getType(); j++)
						        		playerRace.getTrade().sellResource(j, starSystem.getAssemblyList().getNeededResourceInAssemblyList(0, j), starSystem.getCoordinates(), true);
						        	starSystem.getAssemblyList().setWasBuildingBought(false);
						        }
						        starSystem.getAssemblyList().clearAssemblyList(starSystem.getCoordinates(), manager.getUniverseMap().getStarSystems());
						        playerRace.reflectPossibleResearchOrSecurityWorkerChange(starSystem.getCoordinates(), true, true);
							} else {
								starSystem.getAssemblyList().adjustAssemblyList(index);
							}

							if(runningNumber < 10000) { //if a building was removed
								if(manager.getBuildingInfo(runningNumber).getMaxInEmpire() > 0) {
									manager.getGlobalBuildings().deleteGlobalBuilding(playerRace.getRaceId(), runningNumber);
									for(int i = 0; i < playerRace.getEmpire().getSystemList().size; i++) {
										StarSystem other = manager.getUniverseMap().getStarSystemAt(playerRace.getEmpire().getSystemList().get(i));
										other.assemblyListCheck(manager.getBuildingInfos());
									}

								} else if(assemblyListEntry < 0 || manager.getBuildingInfo(runningNumber).getMaxInSystem().number > 0)
									starSystem.assemblyListCheck(manager.getBuildingInfos());
							}

							show();
						}
					}
				}
			};
			button.addListener(gestureListener);
    		assemblyListGroup.addActor(button);
        }
	}
	private void drawResourceTable() {
		if(buildSelection != null) {
			int index = Integer.parseInt(buildSelection.getName());
			int runningNumber = Math.abs(buildList.get(index));
			if(buildList.get(index) < 10000) {
				starSystem.getAssemblyList().calculateNeededResources(manager.getBuildingInfo(runningNumber), null, null, starSystem.getAllBuildings(), buildList.get(index), playerRace.getEmpire().getResearch().getResearchInfo());
			} else if(buildList.get(index) < 20000 && starSystem.getBuildableShips().size > 0){
				starSystem.getAssemblyList().calculateNeededResources(null, manager.getShipInfos().get(runningNumber - 10000), null, starSystem.getAllBuildings(), buildList.get(index), playerRace.getEmpire().getResearch().getResearchInfo());
			} else if(starSystem.getBuildableTroops().size > 0){
				starSystem.getAssemblyList().calculateNeededResources(null, null, manager.getTroopInfos().get(runningNumber - 20000), starSystem.getAllBuildings(), buildList.get(index), playerRace.getEmpire().getResearch().getResearchInfo());
			}
	        Rectangle rect = GameConstants.coordsToRelative(380, 205, 390, 10);
	        resourcesTable.setBounds((int)rect.x + xOffset, (int)rect.y, (int)rect.width, (int)rect.height);
	        resourcesTable.clear();
	        resourcesTable.align(Align.top);
	        resourcesTable.setSkin(skin);
	        Label bc = new Label(StringDB.getString("BUILD_COSTS"), skin, "normalFont", markColor);
	        bc.setAlignment(Align.center);
	        resourcesTable.add(bc).width(rect.width).align(Align.center);
	        resourcesTable.row();
	        Table container = new Table();
	        //container.debugAll();
	        container.setSkin(skin);
	        String text = "";
	        text = StringDB.getString("INDUSTRY") + ": " + starSystem.getAssemblyList().getNeededIndustryForBuild();
	        container.add(text, "normalFont", normalColor).align(Align.center).expand();
	        text = StringDB.getString("TITAN") + ": " + starSystem.getAssemblyList().getNeededTitanForBuild();
	        container.add(text, "normalFont", normalColor).align(Align.center).expand();
	        text = StringDB.getString("DEUTERIUM") + ": " + starSystem.getAssemblyList().getNeededDeuteriumForBuild();
	        container.add(text, "normalFont", normalColor).align(Align.center).expand();
	        container.row();
	        text = StringDB.getString("DURANIUM") + ": " + starSystem.getAssemblyList().getNeededDuraniumForBuild();
	        container.add(text, "normalFont", normalColor);
	        text = StringDB.getString("CRYSTAL") + ": " + starSystem.getAssemblyList().getNeededCrystalForBuild();
	        container.add(text, "normalFont", normalColor);
	        text = StringDB.getString("IRIDIUM") + ": " + starSystem.getAssemblyList().getNeededIridiumForBuild();
	        container.add(text, "normalFont", normalColor);
	        resourcesTable.add(container).fill();
	        if(starSystem.getAssemblyList().getNeededDeritiumForBuild() > 0) {
	        	text = StringDB.getString("DERITIUM") + ": " + starSystem.getAssemblyList().getNeededDeritiumForBuild();
	        	resourcesTable.row();
	        	resourcesTable.add(text, "normalFont", normalColor);
	        }
		}
	}
	private void drawWorkerTable() {
		BitmapFont font = skin.getFont("normalFont");
        Rectangle rect = GameConstants.coordsToRelative(78, 562, 221, 125);
        float hpadding = GameConstants.wToRelative(40);
        workerTable.setBounds((int)rect.x + xOffset, (int)rect.y, (int)rect.width, (int)rect.height);
        workerTable.clear();
        workerTable.align(Align.center);
        workerTable.setSkin(skin);
        workerTable.clear();
        for(int i = WorkerType.FOOD_WORKER.getType(); i <= WorkerType.IRIDIUM_WORKER.getType(); i++) {
        	WorkerType worker = WorkerType.fromWorkerType(i);
            workerTable.add(new Image(new TextureRegion(uiAtlas.findRegion(worker.getGraphic())))).size(font.getLineHeight()).align(Align.left).spaceRight(hpadding/4);
            workerTable.add(new Label(starSystem.getWorker(worker) + "/" + starSystem.getNumberOfWorkBuildings(worker, 0), skin, "normalFont", normalColor)).spaceRight(i % 2 == 0 ? hpadding : 0);
            if(i % 2 != 0)
            	workerTable.row().fill();
        }
	}
	public void show() {
		starSystemNameTable.setVisible(true);
		productionTable.setVisible(true);
		buildScroller.setVisible(true);
        productionLabel.setVisible(true);
        storageLabel.setVisible(true);
        orderLabel.setVisible(true);
        turnLabel.setVisible(true);
        structuresButton.setVisible(true);
        shipyardButton.setVisible(true);
        barrackButton.setVisible(true);
        assemblyListGroup.setVisible(true);
        buyButton.setVisible(true);
        deleteButton.setVisible(true);
        resourcesTable.setVisible(true);
        workerTable.setVisible(true);
		drawBuildingList();
		drawProduction();
		drawAssemblyList();
		drawResourceTable();
		drawWorkerTable();
	}
	public void hide() {
		selectedProduction = 0;
		starSystemNameTable.setVisible(false);
		productionTable.setVisible(false);
		buildScroller.setVisible(false);
        productionLabel.setVisible(false);
        storageLabel.setVisible(false);
        orderLabel.setVisible(false);
        turnLabel.setVisible(false);
        structuresButton.setVisible(false);
        shipyardButton.setVisible(false);
        barrackButton.setVisible(false);
        assemblyListGroup.setVisible(false);
        buyButton.setVisible(false);
        deleteButton.setVisible(false);
        resourcesTable.setVisible(false);
        workerTable.setVisible(false);
	}
	public void setStarSystem(StarSystem system) {
		this.starSystem = system;
	}
	@Override
	public void scrollEventY(float pixelsY) {
		//TODO:
	}
}
