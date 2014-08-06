package com.lastquestionsoft.lastquestion;

import java.text.NumberFormat;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.utils.Array;
import com.lastquestionsoft.lastquestion.galaxy.UniverseMap;
import com.lastquestionsoft.lastquestion.races.RaceController;
import com.lastquestionsoft.lastquestion.ships.ShipInfo;
import com.lastquestionsoft.lastquestion.utils.StarNameGenerator;

public abstract class ResourceManager extends Game {
	private RaceController raceController;
	private StarNameGenerator starNameGenerator;
	private UniverseMap universeMap;
	private int currentRound;
	private Array<ShipInfo> shipInfos;

	private boolean initialized;
	public ResourceManager() {
		initialized = false;
		currentRound = 0;
	}
	public void Init() {
		if(!initialized) {
			raceController = new RaceController(this);
			starNameGenerator = new StarNameGenerator();
			raceController.Init();
			universeMap = new UniverseMap(this);
			shipInfos = new Array<ShipInfo>(false, 16);
			//TODO: ReadShipInfosFromFile()
		}
	}
	public RaceController getRaceController() {
		return raceController;
	}
	public StarNameGenerator getStarNameGenerator() {
		return starNameGenerator;
	}
	public UniverseMap getUniverseMap() {
		return universeMap;
	}
	public Array<ShipInfo> getShipInfos() {
		return shipInfos;
	}
	public int getCurrentRound() {
		return currentRound;
	}
	public void memInfo() {
	    Runtime runtime = Runtime.getRuntime();

	    NumberFormat format = NumberFormat.getInstance();

	    StringBuilder sb = new StringBuilder();
	    long maxMemory = runtime.maxMemory();
	    long allocatedMemory = runtime.totalMemory();
	    long freeMemory = runtime.freeMemory();

	    sb.append("free memory: " + format.format(freeMemory / 1024) + "<br/>");
	    sb.append("allocated memory: " + format.format(allocatedMemory / 1024) + "<br/>");
	    sb.append("max memory: " + format.format(maxMemory / 1024) + "<br/>");
	    sb.append("total free memory: " + format.format((freeMemory + (maxMemory - allocatedMemory)) / 1024) + "<br/>");
	    System.out.println(sb);
	}
}
