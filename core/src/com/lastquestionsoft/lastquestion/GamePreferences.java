package com.lastquestionsoft.lastquestion;


public class GamePreferences {
	final public static int spriteSize = 128;
	public static int gridSizeX = 12;
	public static int gridSizeY = 12;
	public static int maxGridSize = 128;
								 	 // max android gridsize is 50. PC max recommended gridsize is 64 but up to 128 it's possible
	final public static int planetsInStarSystems = 9; // ought to be enough for everyone
	public static boolean drawGrid = false;
	public static boolean showStarSystemNames = true;
	final public static float sceneWidth = 1280;
	final public static float sceneHeight = 720;

	public static int starDensity = 35; // value in percents
	public static int minorDensity = 30;
	public static int anomalyDensity = 9;
	public static boolean generateFromShape = true;
	public static boolean seeAllofMap = true;
	public static String playerRace =  "MAJOR1";
	public static boolean gameLoaded = false;
}
