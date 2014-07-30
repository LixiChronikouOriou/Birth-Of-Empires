package com.lastquestionsoft.lastquestion;


public class GamePreferences {
	final public static int spriteSize = 128;
	public static int gridSizeX = 12;
	public static int gridSizeY = 12;
	public static int maxGridSize = 128;
								 	 //> max android gridsize is 50. PC max recommended gridsize is 64 but up to 128 it's possible
	public static int starDensity = 60; //> value in percents
	final public static int planetsInStarSystems = 9; //> ought to be enough for everyone
	public static boolean drawGrid = false;
	public static boolean showStarSystemNames = true;
	public static int numMajorRaces = 6; //> Temporary define, max number should never exceed gridsize
	public static int numMinorRaces = 10; //> temporary defines
	final public static float sceneWidth = 1280;
	final public static float sceneHeight = 720;
	public static boolean seeAllofMap = true;

	public static String playerRace =  "MAJOR1";
}
