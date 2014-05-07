package com.lastquestionsoft.lastquestion;

public class GamePreferences {
	final public static int spriteSize = 128;
	public static int gridSize = 16; //> should be always an even number. minimum should be 12
	public static int maxGridSize = 128;
								 	 //> max android gridsize is 50. PC max recommended gridsize is 64 but up to 128 it's possible
	public static int starDensity = 60; //> value in percents
	final public static int planetsInStarSystems = 9; //> ought to be enough for everyone
	public static boolean drawGrid = false;
	public static boolean showStarSystemNames = false;
	public static int numMajorRaces = 5;
	public static int numMinorRaces = 10;
}
