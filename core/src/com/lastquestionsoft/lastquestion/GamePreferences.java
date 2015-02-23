package com.lastquestionsoft.lastquestion;

import com.lastquestionsoft.lastquestion.constants.Difficulties;
import com.lastquestionsoft.lastquestion.races.starmap.ExpansionSpeed;



public class GamePreferences {
	final public static int spriteSize = 128;
	final public static int planetsInStarSystems = 8; // ought to be enough for everyone
	final public static float sceneWidth = 1280;
	final public static float sceneHeight = 720;

	public boolean drawGrid;
    public boolean drawRoutes;
	public boolean showStarSystemNames;
	public int starDensity;		// value in percents
	public int minorDensity;	// value in percents
	public int anomalyDensity;	// value in percents
	public boolean generateFromShape;
	public boolean seeAllofMap;
	public ExpansionSpeed expansionSpeed;
	public Difficulties difficulty;
	public int autoTurns; // number of automated turns
	public double researchSpeedFactor;
	
    public boolean gameLoaded;
	public int gridSizeX;
	public int gridSizeY;
	
	public GamePreferences() {
        gameLoaded = false;
        gridSizeX = 30;
        gridSizeY = 30;
        starDensity = 60; // value in percents
        minorDensity = 30;
        anomalyDensity = 9;
        generateFromShape = true;
        seeAllofMap = false;
        expansionSpeed = ExpansionSpeed.CLASSIC;
        difficulty = Difficulties.BABY;
        autoTurns = 0;
        researchSpeedFactor = 1.25;
    	drawGrid = false;
        drawRoutes = true;
    	showStarSystemNames = true;
	}
	public GamePreferences(GamePreferences prefs) {
		gridSizeX = prefs.gridSizeX;
		gridSizeY = prefs.gridSizeY;
        starDensity = prefs.starDensity;
        minorDensity = prefs.minorDensity;
        anomalyDensity = prefs.anomalyDensity;
        generateFromShape = prefs.generateFromShape;
        seeAllofMap = prefs.seeAllofMap;
        expansionSpeed = prefs.expansionSpeed;
        difficulty = prefs.difficulty;
        autoTurns = prefs.autoTurns;
        researchSpeedFactor = prefs.researchSpeedFactor;
    	drawGrid = prefs.drawGrid;
        drawRoutes = prefs.drawRoutes;
    	showStarSystemNames = prefs.showStarSystemNames;
	}
}
