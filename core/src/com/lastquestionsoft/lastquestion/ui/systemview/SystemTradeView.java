package com.lastquestionsoft.lastquestion.ui.systemview;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.Align;
import com.lastquestionsoft.lastquestion.ScreenManager;
import com.lastquestionsoft.lastquestion.constants.GameConstants;
import com.lastquestionsoft.lastquestion.constants.ResearchComplexType;
import com.lastquestionsoft.lastquestion.constants.ResearchStatus;
import com.lastquestionsoft.lastquestion.general.StringDB;
import com.lastquestionsoft.lastquestion.races.Major;
import com.lastquestionsoft.lastquestion.races.ResearchInfo;
import com.lastquestionsoft.lastquestion.starsystem.StarSystem;

public class SystemTradeView {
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

    public SystemTradeView(final ScreenManager manager, Stage stage, Skin skin, Rectangle position) {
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
    }
    public void setStarSystem(StarSystem ss) {
    	starSystem = ss;
    }
}
