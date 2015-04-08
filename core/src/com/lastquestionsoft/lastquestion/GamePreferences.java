package com.lastquestionsoft.lastquestion;

import java.util.Arrays;

import com.lastquestionsoft.lastquestion.constants.Difficulties;
import com.lastquestionsoft.lastquestion.constants.VictoryType;
import com.lastquestionsoft.lastquestion.races.starmap.ExpansionSpeed;


public class GamePreferences {
	final public static int spriteSize = 128;
	final public static int planetsInStarSystems = 8; // ought to be enough for everyone
	final public static float sceneWidth = 1280;
	final public static float sceneHeight = 720;

	//stuff that can be modified at any time
	public boolean drawGrid;
    public boolean drawRoutes;
	public boolean showStarSystemNames;

	//stuff that can't be modified only before starting the game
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
    public float alienFrequency;
    public boolean[] victoryTypes;
    public int nearbySystems;
    public int majorJoinTimesShouldOccur;

    //random events
    public int randomGlobalProb;
    public int randomProbPerSystem;
    public int randomProbPerMinor;
    public boolean randomIsActivated;

	public GamePreferences() {
        gameLoaded = false;
        gridSizeX = 32;
        gridSizeY = 32;
        starDensity = 35; // value in percents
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
        alienFrequency = 5;
        victoryTypes = new boolean[VictoryType.values().length];
        Arrays.fill(victoryTypes, true);
        nearbySystems = 2;
        randomGlobalProb = 2;
        randomProbPerSystem = 7;
        randomProbPerMinor = 7;
        randomIsActivated = true;
        majorJoinTimesShouldOccur = 0;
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
        alienFrequency = prefs.alienFrequency;
        victoryTypes = prefs.victoryTypes.clone();
        nearbySystems = prefs.nearbySystems;
        randomGlobalProb = prefs.randomGlobalProb;
        randomProbPerSystem = prefs.randomProbPerSystem;
        randomProbPerMinor = prefs.randomProbPerMinor;
        randomIsActivated = prefs.randomIsActivated;
        majorJoinTimesShouldOccur = prefs.majorJoinTimesShouldOccur;
	}
}
