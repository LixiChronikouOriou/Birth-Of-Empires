package com.lastquestionsoft.lastquestion;

import java.util.Arrays;

import com.lastquestionsoft.lastquestion.constants.Difficulties;
import com.lastquestionsoft.lastquestion.constants.GalaxyShapes;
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

	//stuff that can be modified only before starting the game and doesn't has to be serialized
	public transient int starDensity;		// value in percents
	public transient int minorDensity;	// value in percents
	public transient int anomalyDensity;	// value in percents
    public transient int nearbySystems;
    public transient String gameLoaded;
	//debug stuff
	public transient boolean seeAllofMap;
	public transient int autoTurns; // number of automated turns

	//stuff that has to be serialized
	public GalaxyShapes generateFromShape; //for savegame info
	public Difficulties difficulty;
	public ExpansionSpeed expansionSpeed;
	public double researchSpeedFactor;

	public int gridSizeX;
	public int gridSizeY;
    public int alienFrequency;
    public boolean[] victoryTypes;
    public int majorJoinTimesShouldOccur;

    //random events
    public int randomGlobalProb;
    public int randomProbPerSystem;
    public int randomProbPerMinor;
    public boolean randomIsActivated;

	public GamePreferences() {
        gameLoaded = "";
        gridSizeX = 30;
        gridSizeY = 20;
        starDensity = 35; // value in percents
        minorDensity = 30;
        anomalyDensity = 9;
        generateFromShape = GalaxyShapes.IRREGULAR;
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
