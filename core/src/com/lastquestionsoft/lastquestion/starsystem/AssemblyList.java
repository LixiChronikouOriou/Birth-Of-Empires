package com.lastquestionsoft.lastquestion.starsystem;

import java.util.Arrays;

import com.badlogic.gdx.utils.Array;
import com.lastquestionsoft.lastquestion.constants.GameConstants;
import com.lastquestionsoft.lastquestion.constants.ResearchComplexType;
import com.lastquestionsoft.lastquestion.constants.ResearchStatus;
import com.lastquestionsoft.lastquestion.constants.ResourceTypes;
import com.lastquestionsoft.lastquestion.constants.ShipType;
import com.lastquestionsoft.lastquestion.races.ResearchInfo;
import com.lastquestionsoft.lastquestion.races.StarMap;
import com.lastquestionsoft.lastquestion.ships.ShipInfo;
import com.lastquestionsoft.lastquestion.troops.TroopInfo;
import com.lastquestionsoft.lastquestion.utils.IntPoint;

public class AssemblyList {
	private int[] listEntry;

	//variables which give the remaining costs of the elements in the buildlist
	private int[] neededIndustryInAssemblyList;
	private int[] neededTitanInAssemblyList;
	private int[] neededDeuteriumInAssemblyList;
	private int[] neededDuraniumInAssemblyList;
	private int[] neededCrystalInAssemblyList;
	private int[] neededIridiumInAssemblyList;
	private int[] neededDeritiumInAssemblyList;
	//variables which show how many resources are needed to build
	private int neededIndustryForBuild;
	private int neededTitanForBuild;
	private int neededDeuteriumForBuild;
	private int neededDuraniumForBuild;
	private int neededCrystalForBuild;
	private int neededIridiumForBuild;
	private int neededDeritiumForBuild;
	//was the building bought in this turn?
	private boolean wasBuildingBought;
	//costs of an order
	private int buildCosts;
	public AssemblyList() {
		listEntry = new int[GameConstants.ALE];
		Arrays.fill(listEntry, 0);
		neededIndustryInAssemblyList = new int[GameConstants.ALE];
		Arrays.fill(neededIndustryInAssemblyList, 0);
		neededTitanInAssemblyList = new int[GameConstants.ALE];
		Arrays.fill(neededTitanInAssemblyList, 0);
		neededDeuteriumInAssemblyList = new int[GameConstants.ALE];
		Arrays.fill(neededDeuteriumInAssemblyList, 0);
		neededDuraniumInAssemblyList = new int[GameConstants.ALE];
		Arrays.fill(neededDuraniumInAssemblyList, 0);
		neededCrystalInAssemblyList = new int[GameConstants.ALE];
		Arrays.fill(neededCrystalInAssemblyList, 0);
		neededIridiumInAssemblyList = new int[GameConstants.ALE];
		Arrays.fill(neededIridiumInAssemblyList, 0);
		neededDeritiumInAssemblyList = new int[GameConstants.ALE];
		Arrays.fill(neededDeritiumInAssemblyList, 0);
		neededIndustryForBuild = 0;
		neededTitanForBuild = 0;
		neededDeuteriumForBuild = 0;
		neededDuraniumForBuild = 0;
		neededCrystalForBuild = 0;
		neededIridiumForBuild = 0;
		neededDeritiumForBuild = 0;
		wasBuildingBought = false;
		buildCosts = 0;
	}
	public void reset() {
		Arrays.fill(listEntry, 0);
		Arrays.fill(neededIndustryInAssemblyList, 0);
		Arrays.fill(neededTitanInAssemblyList, 0);
		Arrays.fill(neededDeuteriumInAssemblyList, 0);
		Arrays.fill(neededDuraniumInAssemblyList, 0);
		Arrays.fill(neededCrystalInAssemblyList, 0);
		Arrays.fill(neededIridiumInAssemblyList, 0);
		Arrays.fill(neededDeritiumInAssemblyList, 0);
		neededIndustryForBuild = 0;
		neededTitanForBuild = 0;
		neededDeuteriumForBuild = 0;
		neededDuraniumForBuild = 0;
		neededCrystalForBuild = 0;
		neededIridiumForBuild = 0;
		neededDeritiumForBuild = 0;
		wasBuildingBought = false;
		buildCosts = 0;
	}
	public boolean isEmpty() {
		return listEntry[0] == 0;
	}
	public int getAssemblyListEntry(int pos) {
		return listEntry[pos];
	}
	public int getNeededIndustryInAssemblyList(int entry) {
		return neededIndustryInAssemblyList[entry];
	}
	public int getNeededTitanInAssemblyList(int entry) {
		return neededTitanInAssemblyList[entry];
	}
	public int getNeededDeuteriumInAssemblyList(int entry) {
		return neededDeuteriumInAssemblyList[entry];
	}
	public int getNeededDuraniumInAssemblyList(int entry) {
		return neededDuraniumInAssemblyList[entry];
	}
	public int getNeededCrystalInAssemblyList(int entry) {
		return neededCrystalInAssemblyList[entry];
	}
	public int getNeededIridiumInAssemblyList(int entry) {
		return neededIridiumInAssemblyList[entry];
	}
	public int getNeededDeritiumInAssemblyList(int entry) {
		return neededDeritiumInAssemblyList[entry];
	}
	public int getNeededResourceInAssemblyList(int entry, int resType){
		ResourceTypes res = ResourceTypes.fromResourceTypes(resType);
		switch(res) {
			case TITAN:
				return getNeededTitanInAssemblyList(entry);
			case DEUTERIUM:
				return getNeededDeuteriumInAssemblyList(entry);
			case DURANIUM:
				return getNeededDuraniumInAssemblyList(entry);
			case CRYSTAL:
				return getNeededCrystalInAssemblyList(entry);
			case IRIDIUM:
				return getNeededIridiumInAssemblyList(entry);
			case DERITIUM:
				return getNeededDeritiumInAssemblyList(entry);
			default:
				return 0;
		}
	}
	public int getNeededIndustryForBuild() {
		return neededIndustryForBuild;
	}
	public int getNeededTitanForBuild() {
		return neededTitanForBuild;
	}
	public int getNeededDeuteriumForBuild() {
		return neededDeuteriumForBuild;
	}
	public int getNeededDuraniumForBuild() {
		return neededDuraniumForBuild;
	}
	public int getNeededCrystalForBuild() {
		return neededCrystalForBuild;
	}
	public int getNeededIridiumForBuild() {
		return neededIridiumForBuild;
	}
	public int getNeededDeritiumForBuild() {
		return neededDeritiumForBuild;
	}
	public int getNeededResourceForBuild(int resType) {
		ResourceTypes res = ResourceTypes.fromResourceTypes(resType);
		switch(res) {
			case TITAN:
				return getNeededTitanForBuild();
			case DEUTERIUM:
				return getNeededDeuteriumForBuild();
			case DURANIUM:
				return getNeededDuraniumForBuild();
			case CRYSTAL:
				return getNeededCrystalForBuild();
			case IRIDIUM:
				return getNeededIridiumForBuild();
			case DERITIUM:
				return getNeededDeritiumForBuild();
			default:
				return 0;
		}
	}
	public boolean getWasBuildingBought() {
		return wasBuildingBought;
	}
	public int getBuildCosts() {
		return buildCosts;
	}
	public void setWasBuildingBought(boolean was) {
		wasBuildingBought = was;
	}
	private void resetBuildCosts() {
		neededIndustryForBuild = 0;
		neededTitanForBuild = 0;
		neededDeuteriumForBuild = 0;
		neededDuraniumForBuild = 0;
		neededCrystalForBuild = 0;
		neededIridiumForBuild = 0;
		neededDeritiumForBuild = 0;
	}
	private void applyBonus(int bonus) {
		neededIndustryForBuild -= (int)(bonus * neededIndustryForBuild/100.0);
		neededTitanForBuild -= (int)(bonus * neededTitanForBuild/100.0);
		neededDeuteriumForBuild -= (int)(bonus * neededDeuteriumForBuild/100.0);
		neededDuraniumForBuild -= (int)(bonus * neededDuraniumForBuild/100.0);
		neededCrystalForBuild -= (int)(bonus * neededCrystalForBuild/100.0);
		neededIridiumForBuild -= (int)(bonus * neededIridiumForBuild/100.0);
		neededDeritiumForBuild -= (int)(bonus * neededDeritiumForBuild/100.0);
	}
	private void applyInfoForUpgrade(BuildingInfo buildingInfo) {
		neededIndustryForBuild += (int)(buildingInfo.getNeededIndustry() * 0.6);
		neededTitanForBuild += (int)(buildingInfo.getNeededTitan() * 0.8);
		neededDeuteriumForBuild += (int)(buildingInfo.getNeededDeuterium() * 0.8);
		neededDuraniumForBuild += (int)(buildingInfo.getNeededDuranium() * 0.8);
		neededCrystalForBuild += (int)(buildingInfo.getNeededCrystal() * 0.8);
		neededIridiumForBuild += (int)(buildingInfo.getNeededIridium() * 0.8);
		neededDeritiumForBuild += (int)(buildingInfo.getNeededDeritium() * 0.8);
	}
	public void calculateNeededResources(BuildingInfo buildingInfo, ShipInfo shipInfo, TroopInfo troopInfo,
			Array<Building> buildings, int runningNumber, ResearchInfo researchInfo) {
		calculateNeededResources(buildingInfo, shipInfo, troopInfo, buildings, runningNumber, researchInfo, 1.0f);
	}
	/**
	 * Function calculates the resources needed for building something.
	 * @param buildingInfo Info about the building which we want to build (null if not building)
	 * @param shipInfo Info about the ship which we want to build (null if not ship)
	 * @param troopInfo Info about the troop which we want to build (null if not troop)
	 * @param buildings Array with all buildings in the sector
	 * @param runningNumber Number of the the build order
	 * @param researchInfo Research status
	 * @param modifier
	 */
	public void calculateNeededResources(BuildingInfo buildingInfo, ShipInfo shipInfo, TroopInfo troopInfo,
										Array<Building> buildings, int runningNumber, ResearchInfo researchInfo, float modifier) {
		if(runningNumber > 0 && runningNumber < 10000) { // not an upgrade, but a real building
			neededIndustryForBuild = buildingInfo.getNeededIndustry();
			neededTitanForBuild = buildingInfo.getNeededTitan();
			neededDeuteriumForBuild = buildingInfo.getNeededDeuterium();
			neededDuraniumForBuild = buildingInfo.getNeededDuranium();
			neededCrystalForBuild = buildingInfo.getNeededCrystal();
			neededIridiumForBuild = buildingInfo.getNeededIridium();
			neededDeritiumForBuild = buildingInfo.getNeededDeritium();
		} else if(runningNumber < 0) {//we want to upgrade
			int numberOfBuildings = buildings.size;
			runningNumber *= (-1);
			resetBuildCosts(); // set build costs to 0
			for(int i = 0; i < numberOfBuildings; i++) {
				if(buildings.get(i).getRunningNumber() == buildingInfo.getPredecessorId()) {
					// use 80% of the resources and 60% of the industry
					applyInfoForUpgrade(buildingInfo);
				}
			}
		} else if(runningNumber >= 10000 && runningNumber < 20000) { //it's a ship
			neededIndustryForBuild = shipInfo.getNeededIndustry();
			neededTitanForBuild = shipInfo.getNeededTitan();
			neededDeuteriumForBuild = shipInfo.getNeededDeuterium();
			neededDuraniumForBuild = shipInfo.getNeededDuranium();
			neededCrystalForBuild = shipInfo.getNeededCrystal();
			neededIridiumForBuild = shipInfo.getNeededIridium();
			neededDeritiumForBuild = shipInfo.getNeededDeritium();
			// Apply unique research if necessary
			if(researchInfo.getResearchComplex(ResearchComplexType.GENERAL_SHIP_TECHNOLOGY).getFieldStatus(3) == ResearchStatus.RESEARCHED) {
				int bonus = researchInfo.getResearchComplex(ResearchComplexType.GENERAL_SHIP_TECHNOLOGY).getBonus(3);
				applyBonus(bonus);
			}
			// Also on transport ships the friendly ship research
			if(researchInfo.getResearchComplex(ResearchComplexType.PEACEFUL_SHIP_TECHNOLOGY).getFieldStatus(3) == ResearchStatus.RESEARCHED && shipInfo.getShipType().getType() <= ShipType.COLONYSHIP.getType()) {
				int bonus = researchInfo.getResearchComplex(ResearchComplexType.PEACEFUL_SHIP_TECHNOLOGY).getBonus(3);
				applyBonus(bonus);
			}
		} else if(runningNumber >= 20000) { // it's all about the troops :)
			neededIndustryForBuild = troopInfo.getNeededIndustry();
			neededTitanForBuild = troopInfo.getNeededResources()[ResourceTypes.TITAN.getType()];
			neededDeuteriumForBuild = troopInfo.getNeededResources()[ResourceTypes.DEUTERIUM.getType()];
			neededDuraniumForBuild = troopInfo.getNeededResources()[ResourceTypes.DURANIUM.getType()];
			neededCrystalForBuild = troopInfo.getNeededResources()[ResourceTypes.CRYSTAL.getType()];
			neededIridiumForBuild = troopInfo.getNeededResources()[ResourceTypes.IRIDIUM.getType()];
			neededDeritiumForBuild = 0;
			// check for research
			if(researchInfo.getResearchComplex(ResearchComplexType.TROOPS).getFieldStatus(3) == ResearchStatus.RESEARCHED) {
				int bonus = researchInfo.getResearchComplex(ResearchComplexType.TROOPS).getBonus(3);
				applyBonus(bonus);
			}
		}
		// apply global unique research bonus
		if(researchInfo.getResearchComplex(ResearchComplexType.ECONOMY).getFieldStatus(2) == ResearchStatus.RESEARCHED) {
			int bonus = researchInfo.getResearchComplex(ResearchComplexType.ECONOMY).getBonus(2);
			applyBonus(bonus);
		}
		neededIndustryForBuild = (int)(neededIndustryForBuild * modifier);
		neededTitanForBuild = (int)(neededTitanForBuild * modifier);
		neededDeuteriumForBuild = (int)(neededDeuteriumForBuild * modifier);
		neededDuraniumForBuild = (int)(neededDuraniumForBuild * modifier);
		neededCrystalForBuild = (int)(neededCrystalForBuild * modifier);
		neededIridiumForBuild = (int)(neededIridiumForBuild * modifier);
		neededDeritiumForBuild = (int)(neededDeritiumForBuild * modifier);
	}
	/**
	 * Function calculates the resources needed for each update in the building list. Is called in NextRound().
	 * Because in the mean time the player could've bought the building, which could modify the costs of some updates
	 * @param buildingInfo Global building info
	 * @param buildings All buildings in the system
	 * @param researchInfo The empire's research info
	 */
	public void calculateNeededResourcesForUpdate(BuildingInfo[] buildingInfos, Array<Building> buildings, ResearchInfo researchInfo) {
		int numberOfBuildings = buildings.size;
		for(int j = 0; j < GameConstants.ALE; j++)
			if(listEntry[j] < 0) {
				// the runningnumber of the building which has to be updated here
				// this is the number of the previous entry
				int runningNumber = buildingInfos[buildingInfos[listEntry[j]*(-1) - 1].getPredecessorId() - 1].getRunningNumber();
				resetBuildCosts(); // set build costs to 0
				for(int i = 0; i < numberOfBuildings; i++)
					if(buildings.get(i).getRunningNumber() == runningNumber) {
						BuildingInfo buildingInfo = buildingInfos[listEntry[j]*(-1) - 1];
						applyInfoForUpgrade(buildingInfo);
						// Total Cost == (Cost of Level X+1 Building) - ((Cost of Level X Building) * Recycle factor)
					}
				// apply global unique research bonus
				if(researchInfo.getResearchComplex(ResearchComplexType.ECONOMY).getFieldStatus(2) == ResearchStatus.RESEARCHED) {
					int bonus = researchInfo.getResearchComplex(ResearchComplexType.ECONOMY).getBonus(2);
					applyBonus(bonus);
				}
				//if the order is the first in the assembly list then we can't simply consider it newly inserted, so we have to consider that it has already progressed
				if(j == 0) {
					if(neededIndustryInAssemblyList[j] > neededIndustryForBuild)
						neededIndustryInAssemblyList[j] = neededIndustryForBuild;
					if(neededTitanInAssemblyList[j] > neededTitanForBuild)
						neededTitanInAssemblyList[j] = neededTitanForBuild;
					if(neededDeuteriumInAssemblyList[j] > neededDeuteriumForBuild)
						neededDeuteriumInAssemblyList[j] = neededDeuteriumForBuild;
					if(neededDuraniumInAssemblyList[j] > neededDuraniumForBuild)
						neededDuraniumInAssemblyList[j] = neededDuraniumForBuild;
					if(neededCrystalInAssemblyList[j] > neededCrystalForBuild)
						neededCrystalInAssemblyList[j] = neededCrystalForBuild;
					if(neededIridiumInAssemblyList[j] > neededIridiumForBuild)
						neededIridiumInAssemblyList[j] = neededIridiumForBuild;
					if(neededDeritiumInAssemblyList[j] > neededDeritiumForBuild)
						neededDeritiumInAssemblyList[j] = neededDeritiumForBuild;
				} else { // if it's not first, then consider it newly introduced
					neededIndustryInAssemblyList[j] = neededIndustryForBuild;
					neededTitanInAssemblyList[j] = neededTitanForBuild;
					neededDeuteriumInAssemblyList[j] = neededDeuteriumForBuild;
					neededDuraniumInAssemblyList[j] = neededDuraniumForBuild;
					neededCrystalInAssemblyList[j] = neededCrystalForBuild;
					neededIridiumInAssemblyList[j] = neededIridiumForBuild;
					neededDeritiumInAssemblyList[j] = neededDeritiumForBuild;
				}
			}
	}
	/**
	 * This function removes the resources from them local storage of the system and in case
	 * there are resource routes assigned, also from the starsystems on the route. But only if necessary
	 * @param res
	 * @param coord
	 * @param systems
	 * @param routesFrom
	 */
	private void removeResourceFromStorage(int res, IntPoint coord, Array<StarSystem> systems, Array<IntPoint> routesFrom){
		if(coord.equals(new IntPoint(-1, -1)))
			return;
		StarSystem system = systems.get(StarMap.coordsToIndex(coord));
		//deritium has no resource route
		if(res != ResourceTypes.DERITIUM.getType()) {
//TODO:			int remainingRes = getNeededResourceInAssemblyList(0, res) - system.getResourceStore(res);
		}
	}
}
