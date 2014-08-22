package com.lastquestionsoft.lastquestion.starsystem;

import com.badlogic.gdx.utils.Array;
import com.lastquestionsoft.lastquestion.ResourceManager;
import com.lastquestionsoft.lastquestion.constants.SystemOwningStatus;
import com.lastquestionsoft.lastquestion.galaxy.ResourceRoute;
import com.lastquestionsoft.lastquestion.galaxy.Sector;
import com.lastquestionsoft.lastquestion.general.GameResources;
import com.lastquestionsoft.lastquestion.trade.TradeRoute;
import com.lastquestionsoft.lastquestion.troops.Troop;
import com.lastquestionsoft.lastquestion.utils.IntPoint;

public class StarSystem extends Sector {
	private SystemOwningStatus owningStatus;
	private double inhabitants;				//the inhabitants of the system
	private AssemblyList assemblyList;		//the production list of the system
	private SystemProd production;
	private Array<Building> buildings;
	private Array<Integer> buildableBuildings;
	private Array<Integer> buildableUpdates;
	private Array<Integer> buildableShips;
	private Array<Integer> buildableTroops;
	private Array<Integer> alwaysBuildableBuildings;
	private Array<Integer> buildableWithoutAssemblylistCheck;
	private Worker workers;
	private int morale;
	private int blockade;
	private boolean[] disabledProductions;
	private GameResources store;
	private Array<Integer> buildingDestroy;
	private int foodBuildings;
	private int industryBuildings;
	private int energyBuildings;
	private int securityBuildings;
	private int researchBuildings;
	private int titanMines;
	private int deuteriumMines;
	private int duraniumMines;
	private int crystalMines;
	private int iridiumMines;
	private Array<TradeRoute> tradeRoutes;
	private Array<ResourceRoute> resourceRoutes;
	private int maxTradeRoutesFromHab;
	private Array<Troop> troops;
	private boolean autoBuild;
	//TODO: private SystemManager manager;
	public StarSystem(String name, IntPoint position, ResourceManager res) {
		super(res);
		this.name = name;
		this.coordinates = position;
		assemblyList = new AssemblyList();
		production = new SystemProd();
		//TODO: initrest
	}
	public boolean isMajorized() {
		return (owningStatus == SystemOwningStatus.OWNING_STATUS_COLONIZED_MEMBERSHIP_OR_HOME
				|| owningStatus == SystemOwningStatus.OWNING_STATUS_TAKEN);
	}
	public boolean isTaken() {
		return (owningStatus == SystemOwningStatus.OWNING_STATUS_TAKEN);
	}
	public boolean hasRebelled() {
		return (owningStatus == SystemOwningStatus.OWNING_STATUS_REBELLED);
	}
	public boolean independentMinor() {
		return (owningStatus == SystemOwningStatus.OWNING_STATUS_INDEPENDENT_MINOR);
	}
	public double getInhabitants() {
		return inhabitants;
	}
}