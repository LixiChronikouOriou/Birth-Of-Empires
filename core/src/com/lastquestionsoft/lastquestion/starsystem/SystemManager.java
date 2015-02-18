package com.lastquestionsoft.lastquestion.starsystem;

import com.badlogic.gdx.utils.IntSet;
import com.badlogic.gdx.utils.ObjectMap;
import com.lastquestionsoft.lastquestion.constants.WorkerType;
import com.lastquestionsoft.lastquestion.starsystem.StarSystem.SetWorkerMode;

public class SystemManager {
	final static int max_priority = 40;
	final static int min_priority = 0;

	final static int max_min_morale = 200;
	final static int min_min_morale = 0;
	final static int max_min_morale_prod = 8;
	final static int min_min_morale_prod = -8;

	private boolean active;
	private boolean safeMorale;
	private boolean maxIndustry;
	private boolean neglectFood;
	private int minMorale;
	private int minMoraleProd;
	private boolean bombWarning;
	private boolean onOffline;
	private ObjectMap<WorkerType, Integer> priorityMap; //min_priority + 1 till max_priority each, borders included
	private IntSet ignoredBuildings;

	private class WorkersDistributionCalculator {
		private StarSystem system;
		private SystemProd prod;

		//currently remaining workers
		//At the start of the algorithm all workers are unset, thus this is the same as system population at that point.
		private int workersLeftToSet;

		public WorkersDistributionCalculator(StarSystem system) {
			this.system = system;
			this.prod = system.getProduction();
			workersLeftToSet = system.getWorker(WorkerType.ALL_WORKER);
		}

		/**
		 * fills all remaining empty buildings of the given category, only considering available workers and buildings
		 */
		private boolean fillRemainingSlots(WorkerType type) {
			if(workersLeftToSet == 0)
				return false;
			workersLeftToSet += system.getWorker(type);
			system.setWorker(type, SetWorkerMode.SET_WORKER_MODE_SET, 0);
			int buildings = system.getNumberOfWorkBuildings(type, 0);
			int to_set = Math.min(buildings, workersLeftToSet);
			setWorker(type, SetWorkerMode.SET_WORKER_MODE_SET, to_set);
			return true;
		}
		/**
		 * removes workers from a cathegory which has a store until production + store <= store,
		 * so that nothing will be wasted on next turn change
		 */
		private int decrementDueToFullStore(WorkerType type) {
			int unset = 0;
			if(!system.hasStore(type))
				return unset;
			int store = system.getResourceStore(type);
			while(true) {
				int workers = system.getWorker(type);
				if(workers == 0)
					break;
				system.calculateVariables();
				int production = system.getProduction().getXProd(type);
				if(store + production <= system.getXStoreMax(type))
					break;
				setWorker(type, SetWorkerMode.SET_WORKER_MODE_DECREMENT);
				unset++;
			}
			return unset;
		}
		private int onBestIndustryWorkerCountFound(int unset) {
			setWorker(WorkerType.INDUSTRY_WORKER, SetWorkerMode.SET_WORKER_MODE_INCREMENT);
			unset--;
			return unset;
		}
		private int decrementDueToWastedIndustry(boolean maxIndustry) {
			system.calculateVariables();
			AssemblyList assemblyList = system.getAssemblyList();
			int unset = 0;
			if(assemblyList.isEmpty() || assemblyList.getWasBuildingBought())
				return unset;
			int minRounds = system.neededRoundsToBuild(0, true);
			if(maxIndustry && minRounds > 1 || system.getWorker(WorkerType.INDUSTRY_WORKER) == 0)
				return unset;
			while(true) {
				setWorker(WorkerType.INDUSTRY_WORKER, SetWorkerMode.SET_WORKER_MODE_DECREMENT);
				++unset;
				system.calculateVariables();
				int currentRounds = system.neededRoundsToBuild(0, true, false);
				if(system.getWorker(WorkerType.INDUSTRY_WORKER) == 0) {
					if(minRounds < currentRounds)
						unset = onBestIndustryWorkerCountFound(unset);
					return unset;
				}
				if(minRounds < currentRounds) {
					unset = onBestIndustryWorkerCountFound(unset);
					return unset;
				}
			}
		}
		/**
		 * worker setting function which makes according changes to m_WorkersLeftToSet, tracking how many
		 * we still have to distribute at all
		 */
		private void setWorker(WorkerType type, SetWorkerMode mode) {
			setWorker(type, mode, -1);
		}
		private void setWorker(WorkerType type, SetWorkerMode mode, int val) {
			if(mode == SetWorkerMode.SET_WORKER_MODE_INCREMENT) {
				system.setWorker(type, mode);
				--workersLeftToSet;
			} else if(mode == SetWorkerMode.SET_WORKER_MODE_DECREMENT) {
				system.setWorker(type, mode);
				++workersLeftToSet;
			} else if(mode == SetWorkerMode.SET_WORKER_MODE_SET) {
				system.setWorker(type, mode, val);
				workersLeftToSet -= val;
			}
		}
		//TODO: from here
	}
	public SystemManager() {
		active = false;
		safeMorale = false;
		maxIndustry = false;
		neglectFood = false;
		minMorale = max_min_morale;
		minMoraleProd = max_min_morale_prod;
		bombWarning = true;
		onOffline = true;
		ignoredBuildings = new IntSet();
		priorityMap = new ObjectMap<WorkerType, Integer>();
	}
	public void reset() {
		active = false;
		safeMorale = false;
		maxIndustry = false;
		neglectFood = false;
		minMorale = max_min_morale;
		minMoraleProd = max_min_morale_prod;
		bombWarning = true;
		onOffline = true;
		ignoredBuildings.clear();
		clearPriorities();
	}
	public boolean isActive() {
		return active;
	}
	public boolean isSafeMorale() {
		return safeMorale;
	}
	public boolean isMaxIndustry() {
		return maxIndustry;
	}
	public boolean isNeglectFood() {
		return neglectFood;
	}
	public int getMinMorale() {
		return minMorale;
	}
	public int getMinMoraleProd() {
		return minMoraleProd;
	}
	public boolean isBombWarning() {
		return bombWarning;
	}
	public boolean isOnOffline() {
		return onOffline;
	}
	public int getPriority(WorkerType type) {
		return priorityMap.get(type, min_priority);
	}
	public IntSet getIgnoredBuildings() {
		return ignoredBuildings;
	}
	public boolean isBuildingIgnored(int id) {
		return ignoredBuildings.contains(id);
	}
	public void setActive(boolean active) {
		this.active = active;
	}
	public void setSafeMorale(boolean safeMorale) {
		this.safeMorale = safeMorale;
	}
	public void setMaxIndustry(boolean maxIndustry) {
		this.maxIndustry = maxIndustry;
	}
	public void setNeglectFood(boolean neglectFood) {
		this.neglectFood = neglectFood;
	}
	public void setMinMorale(int minMorale) {
		this.minMorale = minMorale;
	}
	public void setMinMoraleProd(int minMoraleProd) {
		this.minMoraleProd = minMoraleProd;
	}
	public void setBombWarning(boolean bombWarning) {
		this.bombWarning = bombWarning;
	}
	public void setOnOffline(boolean onOffline) {
		this.onOffline = onOffline;
	}
	public void clearPriorities() {
		priorityMap.clear();
	}
	public void addPriority(WorkerType type, int value) {
		if(value > min_priority)
			priorityMap.put(type, value);
	}
	public void setIgnoredBuildings(IntSet ignoredBuildings) {
		this.ignoredBuildings = ignoredBuildings;
	}
	public void toggleBuildingIgnored(int id) {
		if(ignoredBuildings.contains(id))
			ignoredBuildings.remove(id);
		else
			ignoredBuildings.add(id);
	}
	public void upgradeIgnoredBuilding(int old_id, int new_id) {
		if(ignoredBuildings.contains(old_id)) {
			ignoredBuildings.remove(old_id);
			ignoredBuildings.add(new_id);
		}
	}
	public boolean distributeWorkers(StarSystem system) {
		//TODO
		return false;
	}
}