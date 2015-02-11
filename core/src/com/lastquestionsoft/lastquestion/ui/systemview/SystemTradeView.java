package com.lastquestionsoft.lastquestion.ui.systemview;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle;
import com.badlogic.gdx.scenes.scene2d.utils.Align;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.lastquestionsoft.lastquestion.ScreenManager;
import com.lastquestionsoft.lastquestion.constants.*;
import com.lastquestionsoft.lastquestion.galaxy.ResourceRoute;
import com.lastquestionsoft.lastquestion.galaxy.UniverseRenderer;
import com.lastquestionsoft.lastquestion.general.StringDB;
import com.lastquestionsoft.lastquestion.races.Major;
import com.lastquestionsoft.lastquestion.races.ResearchInfo;
import com.lastquestionsoft.lastquestion.starsystem.StarSystem;
import com.lastquestionsoft.lastquestion.trade.TradeRoute;
import com.lastquestionsoft.lastquestion.utils.IntPoint;

public class SystemTradeView {
	private ScreenManager manager;
	private Skin skin;
    private StarSystem starSystem;
	private Major playerRace;
	private Color normalColor;
    private Color markTextColor;
    private Table nameTable;
    private Table tradeAndResourceHeader;
    private Table globalStorageHeader;
    private Table stellarStorageHeader;
    private Table systemStorageHeader;
    private Table numTotalRoutes;
    private Table numActiveRoutes;
    private Table routesHeader;
    private ScrollPane routesPane;
    private Table routesTable;
    private TextButton tradeRouteBtn;
    private TextButton resourceRouteBtn;
    private TextButton resourceTypeBtn;
    private ResourceTypes selectedResource;

    public SystemTradeView(final ScreenManager manager, Stage stage, Skin skin, Rectangle position) {
    	this.manager = manager;
    	this.skin = skin;
    	playerRace = manager.getRaceController().getPlayerRace();
    	normalColor = playerRace.getRaceDesign().clrNormalText;
    	markTextColor = playerRace.getRaceDesign().clrListMarkTextColor;
    	float xOffset = position.getWidth();

		nameTable = new Table();
        Rectangle rect = GameConstants.coordsToRelative(285, 800, 602, 60);
        nameTable.setBounds((int)(rect.x  + xOffset), (int)rect.y, (int)rect.width, (int)rect.height);
        nameTable.align(Align.center);
        nameTable.setSkin(skin);
        nameTable.setVisible(false);
        stage.addActor(nameTable);

        tradeAndResourceHeader = new Table();
        rect = GameConstants.coordsToRelative(65, 720, 470, 25);
        tradeAndResourceHeader.setBounds((int)(rect.x  + xOffset), (int)rect.y, (int)rect.width, (int)rect.height);
        tradeAndResourceHeader.align(Align.center);
        tradeAndResourceHeader.setSkin(skin);
        tradeAndResourceHeader.setVisible(false);
        tradeAndResourceHeader.add(StringDB.getString("TRADE_AND_RESOURCEROUTES"), "normalFont", markTextColor);
        stage.addActor(tradeAndResourceHeader);

        globalStorageHeader = new Table();
        rect = GameConstants.coordsToRelative(660, 720, 470, 25);
        globalStorageHeader.setBounds((int)(rect.x  + xOffset), (int)rect.y, (int)rect.width, (int)rect.height);
        globalStorageHeader.align(Align.center);
        globalStorageHeader.setSkin(skin);
        globalStorageHeader.setVisible(false);
        globalStorageHeader.add(StringDB.getString("STELLAR_STORAGE"), "normalFont", markTextColor);
        stage.addActor(globalStorageHeader);

        systemStorageHeader = new Table();
        rect = GameConstants.coordsToRelative(650, 650, 250, 25);
        systemStorageHeader.setBounds((int)(rect.x  + xOffset), (int)rect.y, (int)rect.width, (int)rect.height);
        systemStorageHeader.align(Align.center);
        systemStorageHeader.setSkin(skin);
        systemStorageHeader.setVisible(false);
        systemStorageHeader.add(StringDB.getString("SYSTEM_STORAGE"), "normalFont", markTextColor);
        stage.addActor(systemStorageHeader);

        stellarStorageHeader = new Table();
        rect = GameConstants.coordsToRelative(890, 650, 250, 25);
        stellarStorageHeader.setBounds((int)(rect.x  + xOffset), (int)rect.y, (int)rect.width, (int)rect.height);
        stellarStorageHeader.align(Align.center);
        stellarStorageHeader.setSkin(skin);
        stellarStorageHeader.setVisible(false);
        stellarStorageHeader.add(StringDB.getString("STELLAR_STORAGE"), "normalFont", markTextColor);
        stage.addActor(stellarStorageHeader);
        
        numTotalRoutes = new Table();
        rect = GameConstants.coordsToRelative(75, 650, 250, 25);
        numTotalRoutes.setBounds((int)(rect.x  + xOffset), (int)rect.y, (int)rect.width, (int)rect.height);
        numTotalRoutes.align(Align.left);
        numTotalRoutes.setSkin(skin);
        numTotalRoutes.setVisible(false);
        stage.addActor(numTotalRoutes);

        numActiveRoutes = new Table();
        rect = GameConstants.coordsToRelative(75, 620, 250, 25);
        numActiveRoutes.setBounds((int)(rect.x  + xOffset), (int)rect.y, (int)rect.width, (int)rect.height);
        numActiveRoutes.align(Align.left);
        numActiveRoutes.setSkin(skin);
        numActiveRoutes.setVisible(false);
        stage.addActor(numActiveRoutes);

        routesHeader = new Table();
        rect = GameConstants.coordsToRelative(75, 570, 250, 25);
        routesHeader.setBounds((int)(rect.x  + xOffset), (int)rect.y, (int)rect.width, (int)rect.height);
        routesHeader.align(Align.left);
        routesHeader.setSkin(skin);
        routesHeader.setVisible(false);
        routesHeader.add(StringDB.getString("ROUTES_TO"), "normalFont", normalColor);
        stage.addActor(routesHeader);
        
        routesTable = new Table();
        rect = GameConstants.coordsToRelative(90, 540, 430, 360);
        routesTable.align(Align.topLeft);
        routesTable.setSkin(skin);
        routesPane = new ScrollPane(routesTable);
        routesPane.setBounds((int)(rect.x  + xOffset), (int)rect.y, (int)rect.width, (int)rect.height);
        routesPane.setScrollingDisabled(true, false);
        routesPane.setVisible(false);
        stage.addActor(routesPane);

        TextButtonStyle smallButtonStyle = new TextButtonStyle(skin.get("small-buttons", TextButtonStyle.class));
        tradeRouteBtn = new TextButton(StringDB.getString("BTN_TRADEROUTE"), smallButtonStyle);
        rect = GameConstants.coordsToRelative(70, 159, 140, 30);
        tradeRouteBtn.setBounds((int)(rect.x  + xOffset), (int)rect.y, (int)rect.width, (int)rect.height);
        tradeRouteBtn.setVisible(false);
        tradeRouteBtn.addListener(new ClickListener() {
            public void clicked(InputEvent event, float x, float y) {
                manager.getUniverseMap().setSelectedCoordValue(starSystem.getCoordinates());
                manager.setView(ViewTypes.GALAXY_VIEW);
                manager.getUniverseMap().getRenderer().setRouteType(UniverseRenderer.RouteType.TRADE);
            }
        });
        stage.addActor(tradeRouteBtn);

        resourceRouteBtn = new TextButton(StringDB.getString("BTN_RESOURCEROUTE"), smallButtonStyle);
        rect = GameConstants.coordsToRelative(395, 159, 140, 30);
        resourceRouteBtn.setBounds((int)(rect.x  + xOffset), (int)rect.y, (int)rect.width, (int)rect.height);
        resourceRouteBtn.setVisible(false);
        resourceRouteBtn.addListener(new ClickListener() {
            public void clicked(InputEvent event, float x, float y) {
                manager.getUniverseMap().setSelectedCoordValue(starSystem.getCoordinates());
                manager.setView(ViewTypes.GALAXY_VIEW);
                manager.getUniverseMap().getRenderer().setRouteType(UniverseRenderer.RouteType.RESOURCE, selectedResource);
            }
        });
        stage.addActor(resourceRouteBtn);

        selectedResource = ResourceTypes.TITAN;
        resourceTypeBtn = new TextButton(StringDB.getString(selectedResource.getName()), smallButtonStyle);
        rect = GameConstants.coordsToRelative(395, 119, 140, 30);
        resourceTypeBtn.setBounds((int)(rect.x  + xOffset), (int)rect.y, (int)rect.width, (int)rect.height);
        resourceTypeBtn.setVisible(false);
        resourceTypeBtn.addListener(new ClickListener() {
            public void clicked (InputEvent event, float x, float y) {
                TextButton button = (TextButton)event.getListenerActor();
                if(selectedResource.getType() < ResourceTypes.IRIDIUM.getType())
                	selectedResource = ResourceTypes.fromResourceTypes(selectedResource.getType() + 1);
                else
                	selectedResource = ResourceTypes.TITAN;
                button.setText(StringDB.getString(selectedResource.getName()));
            }
        });
        stage.addActor(resourceTypeBtn);
    }
    public void show() {
    	nameTable.setVisible(true);
    	nameTable.clear();
    	nameTable.add(String.format("%s %s", StringDB.getString("TRADEOVERVIEW_IN"), starSystem.getName()), "hugeFont", normalColor);
    	tradeAndResourceHeader.setVisible(true);
    	globalStorageHeader.setVisible(true);
    	systemStorageHeader.setVisible(true);
    	stellarStorageHeader.setVisible(true);
    	numTotalRoutes.clear();
    	numTotalRoutes.setVisible(true);

    	int maxTradeRoutes = (int)(starSystem.getInhabitants() / GameConstants.TRADEROUTEHAB) + starSystem.getProduction().getAddedTradeRoutes();
    	int addResRoute = 1;
    	///SPECIAL RESEARCH///
    	ResearchInfo ri = playerRace.getEmpire().getResearch().getResearchInfo();
    	if(ri.getResearchComplex(ResearchComplexType.TRADE).getFieldStatus(3) == ResearchStatus.RESEARCHED)
	    	if(maxTradeRoutes == 0){
	    		maxTradeRoutes += ri.getResearchComplex(ResearchComplexType.TRADE).getBonus(3);
	    		addResRoute += ri.getResearchComplex(ResearchComplexType.TRADE).getBonus(3);
	    	}
    	addResRoute += ri.isResearchedThenGetBonus(ResearchComplexType.STORAGE_AND_TRANSPORT, 3);
    	int maxResRoutes = (int)(starSystem.getInhabitants() / GameConstants.TRADEROUTEHAB) + starSystem.getProduction().getAddedTradeRoutes() + addResRoute;
    	numTotalRoutes.add(StringDB.getString("SYSTEM_SUPPORTS_ROUTES", false, ""+maxTradeRoutes, ""+maxResRoutes), "normalFont", normalColor);

    	numActiveRoutes.clear();
    	numActiveRoutes.setVisible(true);
    	String s = "" + starSystem.getTradeRoutes().size;
    	String s2 = "" + starSystem.getResourceRoutes().size;
    	numActiveRoutes.add(StringDB.getString("SYSTEM_HAS_ROUTES", false, s, s2), "normalFont", normalColor);

    	routesHeader.setVisible(true);
    	routesPane.setVisible(true);
    	drawRoutes();

    	tradeRouteBtn.setVisible(true);
    	resourceRouteBtn.setVisible(true);
    	resourceTypeBtn.setVisible(true);
    	resourceTypeBtn.setText(StringDB.getString(selectedResource.getName()));
    }
    private void drawRoutes() {
    	routesTable.clear();
        float columnWidth = routesPane.getWidth() / 3;
    	int cnt = 0;
    	for(int i = 0; i < starSystem.getTradeRoutes().size; i++, cnt++) {
    		if(cnt != 0)
    			routesTable.row();
    		TradeRoute tr = starSystem.getTradeRoutes().get(i);
    		IntPoint dest = tr.getDestCoord();
    		StarSystem destSS = manager.getUniverseMap().getStarSystemAt(dest);
    		String text = destSS.coordsName(destSS.getKnown(starSystem.getOwnerId()));
    		routesTable.add(text, "mediumFont", normalColor).width((int)columnWidth);
    		int lat = tr.getCredits(starSystem.getProduction().getIncomeOnTradeRoutes());
    		text = String.format("%s: %d %s", StringDB.getString("PROFIT"), lat, StringDB.getString("CREDITS"));
    		routesTable.add(text, "mediumFont", normalColor).width((int)columnWidth);
    		int duration = tr.getDuration();
    		if(duration < 0)
    			duration = 6 - Math.abs(duration);
    		if(duration > 1)
    			text = String.format("%s %d %s", StringDB.getString("STILL"), duration, StringDB.getString("ROUNDS"));
    		else
    			text = String.format("%s %d %s", StringDB.getString("STILL"), duration, StringDB.getString("ROUND"));
    		Label routesLabel = new Label(text, skin, "mediumFont", normalColor);
    		routesLabel.setAlignment(Align.center);
    		routesTable.add(routesLabel).width((int)columnWidth);
    	}

    	for(int i = 0; i < starSystem.getResourceRoutes().size; i++, cnt++) {
    		if(cnt != 0)
    			routesTable.row();
    		ResourceRoute rr = starSystem.getResourceRoutes().get(i);
    		IntPoint dest = rr.getCoord();
    		String text = manager.getUniverseMap().getStarSystemAt(dest).getName();
    		routesTable.add(text, "mediumFont", normalColor).width((int) columnWidth);
    		text = StringDB.getString(rr.getResource().getName());
    		routesTable.add(text, "mediumFont", normalColor).width((int) columnWidth);
            TextButtonStyle smallButtonStyle = new TextButtonStyle(skin.get("small-buttons", TextButtonStyle.class));
            TextButton cancelBtn = new TextButton(StringDB.getString("BTN_ANNUL"), smallButtonStyle);
            cancelBtn.setUserObject(i);
            cancelBtn.addListener(new ClickListener() {
                public void clicked (InputEvent event, float x, float y) {
                    TextButton button = (TextButton)event.getListenerActor();
                    int idx = (Integer)button.getUserObject();
                    starSystem.getResourceRoutes().removeIndex(idx);
                    show();
                }
            });
            routesTable.add(cancelBtn).width((int)columnWidth).height(GameConstants.hToRelative(30));
    	}    	
    }
    public void hide() {
    	nameTable.setVisible(false);
    	tradeAndResourceHeader.setVisible(false);
    	globalStorageHeader.setVisible(false);
    	systemStorageHeader.setVisible(false);
    	stellarStorageHeader.setVisible(false);
    	numTotalRoutes.setVisible(false);
    	numActiveRoutes.setVisible(false);
    	routesHeader.setVisible(false);
    	routesPane.setVisible(false);
    	tradeRouteBtn.setVisible(false);
    	resourceRouteBtn.setVisible(false);
    	resourceTypeBtn.setVisible(false);
    }
    public void setStarSystem(StarSystem ss) {
    	starSystem = ss;
    }
}
