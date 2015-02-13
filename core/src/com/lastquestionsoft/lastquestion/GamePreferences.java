package com.lastquestionsoft.lastquestion;

import com.lastquestionsoft.lastquestion.constants.Difficulties;
import com.lastquestionsoft.lastquestion.races.starmap.ExpansionSpeed;



public class GamePreferences {
	final public static int spriteSize = 128;

	final public static int planetsInStarSystems = 8; // ought to be enough for everyone
	public static boolean drawGrid = false;
    public static boolean drawRoutes = true;
	public static boolean showStarSystemNames = true;
	final public static float sceneWidth = 1280;
	final public static float sceneHeight = 720;

	public static int starDensity = 60; // value in percents
	public static int minorDensity = 30;
	public static int anomalyDensity = 9;
	public static boolean generateFromShape = true;
	public static boolean seeAllofMap = false;
	public static ExpansionSpeed expansionSpeed = ExpansionSpeed.CLASSIC;
	public static Difficulties difficulty = Difficulties.NORMAL;
	public static int autoTurns = 0; // number of automated turns
}
