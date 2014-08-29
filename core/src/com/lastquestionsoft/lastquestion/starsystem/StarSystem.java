package com.lastquestionsoft.lastquestion.starsystem;

import java.util.Arrays;

import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.IntArray;
import com.lastquestionsoft.lastquestion.ResourceManager;
import com.lastquestionsoft.lastquestion.constants.GameConstants;
import com.lastquestionsoft.lastquestion.constants.ResearchComplexType;
import com.lastquestionsoft.lastquestion.constants.ResearchStatus;
import com.lastquestionsoft.lastquestion.constants.ResourceTypes;
import com.lastquestionsoft.lastquestion.constants.SystemOwningStatus;
import com.lastquestionsoft.lastquestion.constants.WorkerType;
import com.lastquestionsoft.lastquestion.galaxy.ResourceRoute;
import com.lastquestionsoft.lastquestion.galaxy.Sector;
import com.lastquestionsoft.lastquestion.general.GameResources;
import com.lastquestionsoft.lastquestion.races.ResearchInfo;
import com.lastquestionsoft.lastquestion.trade.TradeRoute;
import com.lastquestionsoft.lastquestion.troops.Troop;
import com.lastquestionsoft.lastquestion.utils.IntPoint;

public class StarSystem extends Sector {
	private SystemOwningStatus owningStatus;
	private double inhabitants;				//the inhabitants of the system
	private AssemblyList assemblyList;		//the production list of the system
	private SystemProd production;
	private Array<Building> buildings;
	private IntArray buildableBuildings;
	private IntArray buildableUpdates;
	private IntArray buildableShips;
	private IntArray buildableTroops;
	private IntArray alwaysBuildableBuildings;
	private IntArray buildableWithoutAssemblylistCheck;
	private Worker workers;
	private int morale;
	private int blockade;
	private boolean[] disabledProductions;
	private GameResources store;
	private IntArray buildingDestroy;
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
	private SystemManager manager;
    public StarSystem() {
        this("", new IntPoint(-1, -1), null);
    }
	public StarSystem(String name, IntPoint position, ResourceManager res) {
		super(res);
		this.name = name;
		this.coordinates = position;
		owningStatus = SystemOwningStatus.OWNING_STATUS_EMPTY;
		inhabitants = 0.0f;

		assemblyList = new AssemblyList();
		production = new SystemProd();
		buildings = new Array<Building>();
		buildableBuildings = new IntArray();
		buildableUpdates = new IntArray();
		buildableShips = new IntArray();
		buildableTroops = new IntArray();
		alwaysBuildableBuildings = new IntArray();
		buildableWithoutAssemblylistCheck = new IntArray();

		workers = new Worker();
		morale = 100;
		blockade = 0;
		disabledProductions = new boolean[WorkerType.IRIDIUM_WORKER.getType() + 1];
		Arrays.fill(disabledProductions, false);
		store = new GameResources();
		buildingDestroy = new IntArray();

		foodBuildings = 0;
		industryBuildings = 0;
		energyBuildings = 0;
		securityBuildings = 0;
		researchBuildings = 0;
		titanMines = 0;
		deuteriumMines = 0;
		duraniumMines = 0;
		iridiumMines = 0;
		crystalMines = 0;

		tradeRoutes = new Array<TradeRoute>();
		resourceRoutes = new Array<ResourceRoute>();
		maxTradeRoutesFromHab = 0;
		troops = new Array<Troop>();

		autoBuild = false;
		manager = new SystemManager();
	}
	@Override
	public void reset(boolean callUp) {
		if(callUp)
			super.reset();
		owningStatus = SystemOwningStatus.OWNING_STATUS_EMPTY;
		inhabitants = 0.0f;
		morale = 100;
		blockade = 0;

		foodBuildings = 0;
		industryBuildings = 0;
		energyBuildings = 0;
		securityBuildings = 0;
		researchBuildings = 0;
		titanMines = 0;
		deuteriumMines = 0;
		duraniumMines = 0;
		iridiumMines = 0;
		crystalMines = 0;

		store.reset();
		buildingDestroy.clear();
		production.reset();
		assemblyList.reset();
		buildings.clear();
		buildableBuildings.clear();
		alwaysBuildableBuildings.clear();
		buildableUpdates.clear();
		buildableWithoutAssemblylistCheck.clear();
		buildableShips.clear();
		buildableTroops.clear();
		tradeRoutes.clear();
		resourceRoutes.clear();
		maxTradeRoutesFromHab = 0;
		troops.clear();
		autoBuild = false;
		Arrays.fill(disabledProductions, false);
		manager.reset();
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
	public IntArray getBuildableBuildings() {
		return buildableBuildings;
	}
	public IntArray getBuildableUpdates() {
		return buildableUpdates;
	}
	public IntArray getBuildableShips() {
		return buildableShips;
	}
	public IntArray getBuildableTroops() {
		return buildableTroops;
	}
	/**
	 * Returns the either runningnumber of the building or the number of buildings
	 * @param worker
	 * @param mode if 0 then we return the number of buildings of the type, otherwise the runningnumber
	 * @return
	 */
	public int getNumberOfWorkingBuildings(WorkerType worker, int mode) {
		if(mode == 0) {
			switch(worker) {
				case FOOD_WORKER: return foodBuildings;
				case INDUSTRY_WORKER: return industryBuildings;
				case ENERGY_WORKER: return energyBuildings;
				case SECURITY_WORKER: return securityBuildings;
				case RESEARCH_WORKER: return researchBuildings;
				case TITAN_WORKER: return titanMines;
				case DEUTERIUM_WORKER: return deuteriumMines;
				case DURANIUM_WORKER: return duraniumMines;
				case CRYSTAL_WORKER: return crystalMines;
				case IRIDIUM_WORKER: return iridiumMines;
				case ALL_WORKER: return workers.getWorker(WorkerType.ALL_WORKER);
				default: return 0;
			}
		} else if(mode == 1){
			for(Building building : buildings) {
				BuildingInfo info = resourceManager.getBuildingInfos().get(building.getRunningNumber() - 1);
				if(info.getWorker()) {
					int runningNumber = 0;
					if(worker == WorkerType.FOOD_WORKER) {
						if(info.getFoodProd() != 0)
							runningNumber = building.getRunningNumber();
					} else if(worker == WorkerType.INDUSTRY_WORKER) {
						if(info.getIndustryPointsProd() != 0)
							runningNumber = building.getRunningNumber();
					} else if(worker == WorkerType.ENERGY_WORKER) {
						if(info.getEnergyProd() != 0)
							runningNumber = building.getRunningNumber();
					} else if (worker == WorkerType.SECURITY_WORKER) {
						if(info.getSecurityPointsProd() != 0)
							runningNumber = building.getRunningNumber();
					} else if(worker == WorkerType.RESEARCH_WORKER) {
						if(info.getResearchPointsProd() != 0)
							runningNumber = building.getRunningNumber();
					} else if (worker == WorkerType.TITAN_WORKER) {
						if(info.getTitanProd() != 0)
							runningNumber = building.getRunningNumber();
					} else if(worker == WorkerType.DEUTERIUM_WORKER) {
						if(info.getDeuteriumProd() != 0)
							runningNumber = building.getRunningNumber();
					} else if(worker == WorkerType.DURANIUM_WORKER) {
						if(info.getDuraniumProd() != 0)
							runningNumber = building.getRunningNumber();
					} else if(worker == WorkerType.CRYSTAL_WORKER) {
						if(info.getCrystalProd() != 0)
							runningNumber = building.getRunningNumber();
					} else if(worker == WorkerType.IRIDIUM_WORKER) {
						if(info.getIridiumProd() != 0)
							runningNumber = building.getRunningNumber();
					}
					return runningNumber;
				}
			}
		}
		return 0;
	}
	/**
	 * Returns the count of buildings with the given runningnumber
	 * @param runningNumber
	 * @return
	 */
	public int getNumberofBuilding(int runningNumber) {
		int count = 0;
		for(Building building : buildings)
			if(runningNumber == building.getRunningNumber())
				count++;
		return count;
	}
	/**
	 * Returns the number of active workers of given type
	 * @param worker
	 * @return
	 */
	public int getWorker(WorkerType worker) {
		return workers.getWorker(worker);
	}
	public int getMorale() {
		return morale;
	}
	/**
	 * Returns the blockade value (percentage) in the system, 0 meaning no blockade
	 * @return
	 */
	public int getBlockade() {
		return blockade;
	}
	public boolean[] getDisabledProductions() {
		return disabledProductions;
	}
	public int getFoodStore() {
		return store.food;
	}
	public int getTitanStore() {
		return store.titan;
	}
	public int getDeuteriumStore() {
		return store.deuterium;
	}
	public int getDuraniumStore() {
		return store.duranium;
	}
	public int getCrystalStore() {
		return store.crystal;
	}
	public int getIridiumStore() {
		return store.iridium;
	}
	public int getDeritiumStore() {
		return store.deritium;
	}
	static public int getFoodStoreMax() {
		return GameConstants.MAX_FOOD_STORE;
	}
	static public int getTitanStoreMax() {
		return GameConstants.MAX_RES_STORE;
	}
	static public int getDeuteriumStoreMax() {
		return GameConstants.MAX_RES_STORE;
	}
	static public int getDuraniumStoreMax() {
		return GameConstants.MAX_RES_STORE;
	}
	static public int getCrystalStoreMax() {
		return GameConstants.MAX_RES_STORE;
	}
	static public int getIridiumStoreMax() {
		return GameConstants.MAX_RES_STORE;
	}
	public int getDeritiumStoreMax() {
		int multi = 1;
		ResearchInfo info = resourceManager.getRaceController().getRace(ownerID).getEmpire().getResearch().getResearchInfo();
		if(info.getResearchComplex(ResearchComplexType.STORAGE_AND_TRANSPORT).getFieldStatus(1) == ResearchStatus.RESEARCHED)
			multi = info.getResearchComplex(ResearchComplexType.STORAGE_AND_TRANSPORT).getBonus(1);
		return GameConstants.MAX_DERITIUM_STORE * multi;
	}
	public int getXStoreMax(ResourceTypes x) {
		switch(x) {
			case TITAN: return getTitanStoreMax();
			case DEUTERIUM: return getDeuteriumStoreMax();
			case DURANIUM: return getDuraniumStoreMax();
			case CRYSTAL: return getCrystalStoreMax();
			case IRIDIUM: return getIridiumStoreMax();
			case DERITIUM: return getDeritiumStoreMax();
			case FOOD: return getFoodStoreMax();
		}
		return 0;
	}
	public int getXStoreMax(WorkerType x) {
		if(hasStore(x))
			return getXStoreMax(x.getResource());
		else
			return 0;
	}
	/**
	 * Function returns the number of stored resources of a type
	 * @param res
	 * @return
	 */
	public int getResourceStore(int res) {
		ResourceTypes type = ResourceTypes.fromResourceTypes(res);
		switch(type) {
			case TITAN: return getTitanStore();
			case DEUTERIUM: return getDeuteriumStore();
			case DURANIUM: return getDuraniumStore();
			case CRYSTAL: return getCrystalStore();
			case IRIDIUM: return getIridiumStore();
			case DERITIUM: return getDeritiumStore();
			case FOOD: return getFoodStore();
		}
		return 0;
	}
	public int getResourceStore(WorkerType type) {
		if(hasStore(type))
			return getResourceStore(type.getResource().getType());
		else
			return 0;
	}
	/**
	 * Function returns the number of the buildings with runningnumber which have to be destroyed in the next turn
	 * @param runningNumber
	 * @return
	 */
	public int getBuildingDestroy(int runningNumber) {
		int count = 0;
		for(int i = 0; i < buildingDestroy.size; i++)
			if(i == runningNumber)
				count++;
		return count;
	}
	private int getXBuildings(WorkerType x) {
		switch(x) {
			case FOOD_WORKER: return foodBuildings;
			case INDUSTRY_WORKER: return industryBuildings;
			case ENERGY_WORKER: return energyBuildings;
			case SECURITY_WORKER: return securityBuildings;
			case RESEARCH_WORKER: return researchBuildings;
			case TITAN_WORKER: return titanMines;
			case DEUTERIUM_WORKER: return deuteriumMines;
			case DURANIUM_WORKER: return duraniumMines;
			case CRYSTAL_WORKER: return crystalMines;
			case IRIDIUM_WORKER: return iridiumMines;
		}
		return 0;
	}
	public int getResourceStorage(int res) {
		return store.getResource(res);
	}
	public void addResourceStorage(int res, int add) {
		store.addResource(res, add);
	}
	public AssemblyList getAssemblyList() {
		return assemblyList;
	}
	public SystemManager getManager() {
		return manager;
	}
	public SystemProd getProduction() {
		return production;
	}
	public Array<Building> getAllBuildings() {
		return buildings;
	}
	public Array<TradeRoute> getTradeRoutes() {
		return tradeRoutes;
	}
	public Array<ResourceRoute> getResourceRoutes() {
		return resourceRoutes;
	}
	public Array<Troop> getTroops() {
		return troops;
	}
	/**
	 * Sets the number of inhabitants
	 * @param inhabitants
	 * @return true if a new traderoute can be opened, false otherwise
	 */
	public boolean setInhabitants(double inhabitants) {
		this.inhabitants = inhabitants;
		if((int)(inhabitants / GameConstants.TRADEROUTEHAB) > maxTradeRoutesFromHab) {
			maxTradeRoutesFromHab++;
			if(isMajorized())
				return true;
		}
		return false;
	}
	/**
	 * Function decides if a building in a sector buildable is or not
	 * @param runningNumber
	 * @param val
	 */
	public void setBuildableBuildings(int runningNumber, boolean val) {
		if(val == false) {
			for(int i = 0; i < buildableBuildings.size; i++)
				if(buildableBuildings.get(i) == runningNumber) {
					buildableBuildings.removeIndex(i);
					break;
				}
		} else
			buildableBuildings.add(runningNumber);
	}
	public void setBuildableUpdates(int runningNumber, boolean val) {
		if(val == false) {
			for(int i = 0; i < buildableUpdates.size; i++)
				if(buildableUpdates.get(i) == runningNumber) {
					buildableUpdates.removeIndex(i);
					break;
				}
		} else
			buildableUpdates.add(runningNumber);
	}
	public void setIsBuildingOnline(int index, boolean newStatus) {
		buildings.get(index).setIsBuildingOnline(newStatus);
	}
	public void setMorale(int moraleAdd) {
		if(morale + moraleAdd >= 0)
			morale += moraleAdd;
		if(morale > GameConstants.MAX_MORALE)
			morale = GameConstants.MAX_MORALE;
	}
	public void setBlockade(int blockadeValue) {
		blockade = Math.min(blockadeValue, 100);
	}
	public void setDisabledProduction(int type) {
		disabledProductions[type] = true;
	}
	public void setFoodStore(int food) {
		store.food = food;
	}
	public void setTitanStore(int titanAdd) {
		store.titan += titanAdd;
	}
	public void setDeuteriumStore(int deuteriumAdd) {
		store.deuterium += deuteriumAdd;
	}
	public void setDuraniumStore(int duraniumAdd) {
		store.duranium += duraniumAdd;
	}
	public void setCrystalStore(int crystalAdd) {
		store.crystal += crystalAdd;
	}
	public void setIridiumStore(int iridiumAdd) {
		store.iridium += iridiumAdd;
	}
	public void setDeritiumStore(int deritiumAdd) {
		store.deritium += deritiumAdd;
	}
	public void setStores(GameResources add) {
		store.add(add);
	}
	public void setResourceStore(int res, int resAdd) {
		//make sure the resourcestorage won't go into the negative
		if(resAdd < 0)
			if(resAdd + getResourceStore(res) < 0)
				resAdd = getResourceStore(res) * (-1);
		addResourceStorage(res, resAdd);
	}
	/**
	 * @param runningNumber
	 * @param add true if set the building to the list of the buildings which have to be deleted
	 */
	public void setBuildingDestroy(int runningNumber, boolean add) {
		if(add == true) {
			int maxDestroy = getNumberofBuilding(runningNumber);
			if(blockade > 0)
				maxDestroy -= maxDestroy * blockade/100;
			if(maxDestroy > getBuildingDestroy(runningNumber))
				buildingDestroy.add(runningNumber);
		} else {
			for(int i = 0; i < buildingDestroy.size; i++)
				if(buildingDestroy.get(i) == runningNumber) {
					buildingDestroy.removeIndex(i);
					break;
				}
		}
	}
	public void setAutoBuild(boolean autoBuild) {
		this.autoBuild = autoBuild;
	}
	public void clearDisabledProductions() {
		Arrays.fill(disabledProductions, false);
	}
	//////////////////////////////////////////
	//Worker stuff
	////////////////////////////////////////
	public enum SetWorkerMode {
		SET_WORKER_MODE_INCREMENT,
		SET_WORKER_MODE_DECREMENT,
		SET_WORKER_MODE_SET
	}
	public void setWorker() {
		//TODO:
	}
	public boolean hasStore(WorkerType type) {
		return type.getResource() != null;
	}
}