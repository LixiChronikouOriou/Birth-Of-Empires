package com.lastquestionsoft.lastquestion.starsystem;

import com.badlogic.gdx.utils.Array;
import com.lastquestionsoft.lastquestion.constants.ResourceTypes;
import com.lastquestionsoft.lastquestion.races.ResearchInfo;
import com.lastquestionsoft.lastquestion.ships.ShipInfo;
import com.lastquestionsoft.lastquestion.troops.TroopInfo;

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
		// TODO Auto-generated constructor stub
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
			//TODO rest
		}
	}
}
