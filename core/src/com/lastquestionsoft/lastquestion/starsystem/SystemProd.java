package com.lastquestionsoft.lastquestion.starsystem;

import java.util.Arrays;

import com.lastquestionsoft.lastquestion.constants.ResourceTypes;
import com.lastquestionsoft.lastquestion.constants.ShipSize;
import com.lastquestionsoft.lastquestion.constants.WorkerType;

public class SystemProd {
	public class ResearchBonus {
		public int[] bonuses;
		public ResearchBonus() {
			this(0, 0, 0, 0, 0, 0);
		}
		public ResearchBonus(int bio, int energy, int computer, int propulsion, int construction, int weapon) {
			bonuses = new int[6];
			bonuses[0] = bio;
			bonuses[1] = energy;
			bonuses[2] = computer;
			bonuses[3] = propulsion;
			bonuses[4] = construction;
			bonuses[5] = weapon;
		}
	}
	private int foodProd;				///< food production
	private int maxFoodProd;			///< food production without considering population
	private int industryProd;			///< industrial production
	private int potentialIndustryProd;	///< industrial production without considering population
	private int energyProd;				///< energy production of the system
	private int maxEnergyProd;			///< energy production without the energy requirements of some buildings
	private int potentialEnergyProd;	///< all energy buildings filled as far as workers available;
	private int securityProd;			///< security production of the system
	private int researchProd;			///< research production of the system
	private int titanProd;
	private int deuteriumProd;
	private int duraniumProd;
	private int crystalProd;
	private int iridiumProd;
	private int deritiumProd;
	private int creditsProd;
	private int moraleProd;
	// Technology bonuses
	private int bioTechBonus;
	private int energyTechBonus;
	private int computerTechBonus;
	private int propulsionTechBonus;
	private int constructionTechBonus;
	private int	weaponTechBonus;
	// security bonuses
	private int innerSecurityBonus;
	private int economySpyBonus;
	private int economySabotageBonus;
	private int researchSpyBonus;
	private int researchSabotageBonus;
	private int militarySpyBonus;
	private int militarySabotageBonus;
	// misc info
	private boolean shipyard;
	private ShipSize buildableShipSizes;
	private int shipYardEfficiency;
	private boolean barrack;
	private int barrackEfficiency;
	private int shieldPower;
	private int shieldPowerBonus;
	private int shipDefend;
	private int shipDefendBonus;
	private int groundDefend;
	private int groundDefendBonus;
	private int scanPower;
	private int scanPowerBonus;
	private int scanRange;
	private int scanRangeBonus;
	private int shipTraining;
	private int troopTraining;
	private int resistance;
	private int addedTradeRoutes;
	private int incomeOnTradeRoutes;
	private int shipRecycling;
	private int buildingBuildSpeed;
	private int updateBuildSpeed;
	private int shipBuildSpeed;
	private int troopBuildSpeed;
	private boolean[] resourceDistributor;
	public SystemProd() {
		potentialIndustryProd = 0;
		potentialEnergyProd = 0;
	}
	public void reset() {
		foodProd = 10;
		maxFoodProd = 0;
		industryProd = 5;
		potentialIndustryProd = industryProd;
		energyProd = 0;
		maxEnergyProd = 0;
		potentialEnergyProd = energyProd;
		securityProd = 0;
		researchProd = 0;
		titanProd = 0;
		deuteriumProd = 0;
		duraniumProd = 0;
		crystalProd = 0;
		iridiumProd = 0;
		deritiumProd = 0;
		creditsProd = 0;
		moraleProd = 0;
		bioTechBonus = 0;
		energyTechBonus = 0;
		computerTechBonus = 0;
		propulsionTechBonus = 0;
		constructionTechBonus = 0;
		weaponTechBonus = 0;
		innerSecurityBonus = 0;
		economySpyBonus = 0;
		economySabotageBonus = 0;
		researchSpyBonus = 0;
		researchSabotageBonus = 0;
		militarySpyBonus = 0;
		shipyard = false;
		buildableShipSizes = ShipSize.HUGE;
		shipYardEfficiency = 0;
		barrack = false;
		barrackEfficiency = 0;
		shieldPower = 0;
		shieldPowerBonus = 0;
		shipDefend = 0;
		shipDefendBonus = 0;
		groundDefend = 0;
		groundDefendBonus = 0;
		scanPower = 0;
		scanPowerBonus = 0;
		scanRange = 0;
		scanRangeBonus = 0;
		shipTraining = 0;
		troopTraining = 0;
		resistance = 0;
		addedTradeRoutes = 0;
		incomeOnTradeRoutes = 0;
		shipRecycling = 0;
		buildingBuildSpeed = 0;
		updateBuildSpeed = 0;
		shipBuildSpeed = 0;
		troopBuildSpeed = 0;
		resourceDistributor = new boolean[ResourceTypes.DERITIUM.getType() + 1];
		Arrays.fill(resourceDistributor, false);
	}
	public int getFoodProd() {
		return foodProd;
	}
	public int getMaxFoodProd() {
		return maxFoodProd;
	}
	public int getIndustryProd() {
		return industryProd;
	}
	public int getPotentialIndustryProd() {
		return potentialIndustryProd;
	}
	public int getEnergyProd() {
		return energyProd;
	}
	public int getMaxEnergyProd() {
		return maxEnergyProd;
	}
	public int getPotentialEnergyProd() {
		return potentialEnergyProd;
	}
	public int getEnergyConsumption() {
		return maxEnergyProd - energyProd;
	}
	public int getAvailableEnergy() {
		return potentialEnergyProd - getEnergyConsumption();
	}
	public int getSecurityProd() {
		return securityProd;
	}
	public int getResearchProd() {
		return researchProd;
	}
	public int getTitanProd() {
		return titanProd;
	}
	public int getDeuteriumProd() {
		return deuteriumProd;
	}
	public int getDuraniumProd() {
		return duraniumProd;
	}
	public int getCrystalProd() {
		return crystalProd;
	}
	public int getIridiumProd() {
		return iridiumProd;
	}
	public int getDeritiumProd() {
		return deritiumProd;
	}
	public int getCreditsProd() {
		return creditsProd;
	}
	public int getMoraleProd() {
		return moraleProd;
	}
	public int getBioTechBonus() {
		return bioTechBonus;
	}
	public int getEnergyTechBonus() {
		return energyTechBonus;
	}
	public int getComputerTechBonus() {
		return computerTechBonus;
	}
	public int getPropulsionTechBonus() {
		return propulsionTechBonus;
	}
	public int getConstructionTechBonus() {
		return constructionTechBonus;
	}
	public int getWeaponTechBonus() {
		return weaponTechBonus;
	}
	public int getInnerSecurityBonus() {
		return innerSecurityBonus;
	}
	public int getEconomySpyBonus() {
		return economySpyBonus;
	}
	public int getEconomySabotageBonus() {
		return economySabotageBonus;
	}
	public int getResearchSpyBonus() {
		return researchSpyBonus;
	}
	public int getResearchSabotageBonus() {
		return researchSabotageBonus;
	}
	public int getMilitarySpyBonus() {
		return militarySpyBonus;
	}
	public int getMilitarySabotageBonus() {
		return militarySabotageBonus;
	}
	public boolean isShipyard() {
		return shipyard;
	}
	public ShipSize getBuildableShipSizes() {
		return buildableShipSizes;
	}
	public int getShipYardEfficiency() {
		return shipYardEfficiency;
	}
	public boolean isBarrack() {
		return barrack;
	}
	public int getBarrackEfficiency() {
		return barrackEfficiency;
	}
	public int getShieldPower() {
		return shieldPower;
	}
	public int getShieldPowerBonus() {
		return shieldPowerBonus;
	}
	public int getShipDefend() {
		return shipDefend;
	}
	public int getShipDefendBonus() {
		return shipDefendBonus;
	}
	public int getGroundDefend() {
		return groundDefend;
	}
	public int getGroundDefendBonus() {
		return groundDefendBonus;
	}
	public int getScanPower() {
		return scanPower;
	}
	public int getScanPowerBonus() {
		return scanPowerBonus;
	}
	public int getScanRange() {
		return scanRange;
	}
	public int getScanRangeBonus() {
		return scanRangeBonus;
	}
	public int getShipTraining() {
		return shipTraining;
	}
	public int getTroopTraining() {
		return troopTraining;
	}
	public int getResistance() {
		return resistance;
	}
	public int getAddedTradeRoutes() {
		return addedTradeRoutes;
	}
	public int getIncomeOnTradeRoutes() {
		return incomeOnTradeRoutes;
	}
	public int getShipRecycling() {
		return shipRecycling;
	}
	public int getBuildingBuildSpeed() {
		return buildingBuildSpeed;
	}
	public int getUpdateBuildSpeed() {
		return updateBuildSpeed;
	}
	public int getShipBuildSpeed() {
		return shipBuildSpeed;
	}
	public int getTroopBuildSpeed() {
		return troopBuildSpeed;
	}
	public boolean getResourceDistributor(int res) {
		return resourceDistributor[res];
	}
	int getXProd(WorkerType x){
		switch(x) {
			case FOOD_WORKER: return foodProd;
			case INDUSTRY_WORKER: return industryProd;
			case ENERGY_WORKER: return energyProd;
			case SECURITY_WORKER: return securityProd;
			case RESEARCH_WORKER: return researchProd;
			case TITAN_WORKER: return titanProd;
			case DEUTERIUM_WORKER: return deuteriumProd;
			case DURANIUM_WORKER: return duraniumProd;
			case CRYSTAL_WORKER: return crystalProd;
			case IRIDIUM_WORKER: return iridiumProd;
			default: return 0;
		}
	}
	public ResearchBonus getResearchBonus() {
		return new ResearchBonus(bioTechBonus, energyTechBonus, computerTechBonus, propulsionTechBonus, constructionTechBonus, weaponTechBonus);
	}
	public void addMoraleProd(int moraleAdd) {
		moraleProd += moraleAdd;
	}
	public void calculateProduction(BuildingInfo buildingInfo, boolean isOnline) {
		calculateProduction(buildingInfo, isOnline, false, false);
	}
	public void calculateProduction(BuildingInfo building, boolean isOnline, boolean indPot, boolean enPot) {
		if(indPot)
			potentialIndustryProd += building.getIndustryPointsProd();
		if(enPot)
			potentialEnergyProd += building.getEnergyProd();
		if(!isOnline)
			return;
		foodProd			+= building.getFoodProd();
		industryProd		+= building.getIndustryPointsProd();
		energyProd			+= building.getEnergyProd();
		securityProd		+= building.getSecurityPointsProd();
		researchProd		+= building.getResearchPointsProd();
		titanProd			+= building.getTitanProd();
		deuteriumProd		+= building.getDeuteriumProd();
		duraniumProd		+= building.getDuraniumProd();
		crystalProd			+= building.getCrystalProd();
		iridiumProd			+= building.getIridiumProd();
		deritiumProd		+= building.getDeritiumProd();
		creditsProd			+= building.getCredits();
		moraleProd			+= building.getMoraleProd();
		//tech bonuses
		bioTechBonus		+= building.getBioTechBonus();
		energyTechBonus		+= building.getEnergyTechBonus();
		computerTechBonus	+= building.getComputerTechBonus();
		propulsionTechBonus += building.getPropulsionTechBonus();
		constructionTechBonus += building.getConstructionTechBonus();
		weaponTechBonus		+= building.getWeaponTechBonus();
		//security bonuses
		innerSecurityBonus	+= building.getInnerSecurityBonus();
		economySpyBonus		+= building.getEconomySpyBonus();
		economySabotageBonus+= building.getEconomySabotageBonus();
		researchSpyBonus	+= building.getResearchSpyBonus();
		researchSabotageBonus += building.getResearchSabotageBonus();
		militarySpyBonus	+= building.getMilitarySpyBonus();
		militarySabotageBonus += building.getMilitarySabogateBonus();
		shipyard |= building.isShipYard();
		if(building.getMaxBuildableShipSize().getSize() > buildableShipSizes.getSize())
			buildableShipSizes = building.getMaxBuildableShipSize();
		if(building.getShipYardSpeed() > shipYardEfficiency)
			shipYardEfficiency = building.getShipYardSpeed();
		barrack |= building.isBarrack();
		if(building.getBarrackSpeed() > barrackEfficiency)
			barrackEfficiency = building.getBarrackSpeed();
		shieldPower			+= building.getShieldPower();
		shieldPowerBonus	+= building.getShieldPowerBonus();
		shipDefend			+= building.getShipDefend();
		shipDefendBonus		+= building.getShipDefendBonus();
		groundDefend		+= building.getGroundDefend();
		groundDefendBonus	+= building.getGroundDefendBonus();
		if(building.getScanPower() > scanPower)
			scanPower = building.getScanPower();
		scanPowerBonus		+= building.getScanPowerBonus();
		if(building.getScanRange() > scanRange)
			scanRange = building.getScanRange();
		scanRangeBonus		+= building.getScanRangeBonus();
		shipTraining		+= building.getShipTraining();
		troopTraining		+= building.getTroopTraining();
		resistance			+= building.getResistance();
		addedTradeRoutes	+= building.getAddedTradeRoutes();
		incomeOnTradeRoutes	+= building.getIncomeOnTradeRoutes();
		shipRecycling		+= building.getShipRecycling();
		buildingBuildSpeed	+= building.getBuildingBuildSpeed();
		updateBuildSpeed	+= building.getUpdateBuildSpeed();
		shipBuildSpeed		+= building.getShipBuildSpeed();
		troopBuildSpeed		+= building.getTroopBuildSpeed();
		for(int res = ResourceTypes.TITAN.getType(); res <= ResourceTypes.DERITIUM.getType(); res++)
			resourceDistributor[res] |= building.getResourceDistributor(res);
	}
	public void disableProduction(boolean[] disabledProduction) {
		if(disabledProduction[WorkerType.FOOD_WORKER.getType()])
			foodProd = maxFoodProd = 0;
		if(disabledProduction[WorkerType.INDUSTRY_WORKER.getType()])
			industryProd = potentialIndustryProd = 0;
		if(disabledProduction[WorkerType.ENERGY_WORKER.getType()])
			energyProd = maxEnergyProd = potentialEnergyProd = 0;
		if(disabledProduction[WorkerType.SECURITY_WORKER.getType()])
			securityProd = 0;
		if(disabledProduction[WorkerType.RESEARCH_WORKER.getType()])
			researchProd = 0;
		if(disabledProduction[WorkerType.TITAN_WORKER.getType()])
			titanProd = 0;
		if(disabledProduction[WorkerType.DEUTERIUM_WORKER.getType()])
			deuteriumProd = 0;
		if(disabledProduction[WorkerType.DURANIUM_WORKER.getType()])
			duraniumProd = 0;
		if(disabledProduction[WorkerType.CRYSTAL_WORKER.getType()])
			crystalProd = 0;
		if(disabledProduction[WorkerType.IRIDIUM_WORKER.getType()])
			iridiumProd = 0;
	}
	public void disableCreditsProduction() {
		creditsProd = Math.min(creditsProd, 0);
	}
	public void includeSystemMorale(int morale) {
		foodProd		= (int)(foodProd * morale/100.0);
		maxFoodProd		= foodProd;
		industryProd	= (int)(industryProd * morale/100.0);
		potentialIndustryProd = (int)(potentialIndustryProd * morale/100.0);
		securityProd	= (int)(securityProd * morale/100.0);
		researchProd	= (int)(researchProd * morale/100.0);
		titanProd		= (int)(titanProd * morale/100.0);
		deuteriumProd	= (int)(deuteriumProd * morale/100.0);
		duraniumProd	= (int)(duraniumProd * morale/100.0);
		crystalProd		= (int)(crystalProd * morale/100.0);
		iridiumProd		= (int)(iridiumProd * morale/100.0);
		creditsProd		= (int)(creditsProd * morale/100.0);
	}
}
