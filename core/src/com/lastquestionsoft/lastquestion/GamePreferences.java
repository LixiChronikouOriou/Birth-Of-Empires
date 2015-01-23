package com.lastquestionsoft.lastquestion;

import com.lastquestionsoft.lastquestion.constants.Difficulties;
import com.lastquestionsoft.lastquestion.races.starmap.ExpansionSpeed;



public class GamePreferences {
	final public static int spriteSize = 128;
	public static int gridSizeX = 30;
	public static int gridSizeY = 30;
	public static int maxGridSize = 128;
								 	 // max gridsize should be around 32, on android 64, but on pc 128 should be possible
	final public static int planetsInStarSystems = 8; // ought to be enough for everyone
	public static boolean drawGrid = false;
	public static boolean showStarSystemNames = true;
	final public static float sceneWidth = 1280;
	final public static float sceneHeight = 720;

	public static int starDensity = 60; // value in percents
	public static int minorDensity = 30;
	public static int anomalyDensity = 9;
	public static boolean generateFromShape = true;
	public static boolean seeAllofMap = false;
	public static String playerRace =  "MAJOR1";
	public static ExpansionSpeed expansionSpeed = ExpansionSpeed.CLASSIC;
	public static Difficulties difficulty = Difficulties.NORMAL;
	public static boolean gameLoaded = false;
	public static int autoTurns = 0; // number of automated turns
}
