package com.lastquestionsoft.lastquestion.starsystem;

import java.util.HashSet;

import com.badlogic.gdx.utils.ObjectMap;
import com.lastquestionsoft.lastquestion.constants.WorkerType;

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
	private HashSet<Integer> ignoredBuildings;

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
		ignoredBuildings = new HashSet<Integer>();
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
	public HashSet<Integer> getIgnoredBuildings() {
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
	public void setIgnoredBuildings(HashSet<Integer> ignoredBuildings) {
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