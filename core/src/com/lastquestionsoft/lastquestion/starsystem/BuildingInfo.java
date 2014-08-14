package com.lastquestionsoft.lastquestion.starsystem;

import java.util.Arrays;

import com.lastquestionsoft.lastquestion.constants.GameConstants;
import com.lastquestionsoft.lastquestion.constants.PlanetType;
import com.lastquestionsoft.lastquestion.constants.ResourceTypes;
import com.lastquestionsoft.lastquestion.constants.ShipSize;


public class BuildingInfo {
	public class NumberOfId {
		public int runningNumber;
		public int number;
		NumberOfId() {
			runningNumber = 0;
			number = 0;
		}
	}
	private int runningNumber;	//ID of the building
	private int ownerOfBuilding;
	private String buildingName;
	private String buildingDescription;
	private boolean upgradeable;
	private String graphicFileName;
	private NumberOfId maxInSystem; // max number which may be built in the system
	private NumberOfId maxInEmpire;	// max number of buildings of this type which have to be built in the empire
	private boolean onlyHomePlanet; // can be built only in home system
	private boolean onlyOwnColony;	// can be built only in colonies founded by the empire or home system
	private boolean onlyMinorRace;	// can be built only in the system of a minor race
	private boolean onlyTakenSystem; // can be built only in a taken system
	private String onlyInSystemWithName;	// can be built only in system with the specified name (for example minor race home system)
	private int minInhabitants;		// minimum population of the system (in billions)
	private NumberOfId minInSystem;	// minimum number which has to be built in the system
	private NumberOfId minInEmpire;	// minimum number which have to be built in the empire
	private boolean onlyRace;		// only the race whom this belongs to can build it (if conquered the conqueror can't build new ones)
	private int planetTypes;		// planent types on which we can build the building
	// research needed for the building:
	private int bioTech;
	private int energyTech;
	private int computerTech;
	private int propulsionTech;
	private int constructionTech;
	private int weaponTech;
	// resources needed to build building
	private int neededIndustry;
	private int neededTitan;
	private int neededDeuterium;
	private int neededDuranium;
	private int neededCrystal;
	private int neededIridium;
	private int neededDeritium;
	private int predecessorId;		// runningNumber (ID) of the predecessor, needed for upgrades
	private int buildingEquivalent[];	// equivalent to other races, stores the equivalent's runningNumber
	private int neededEnergy;		// energy needed to run the building
	private boolean alwaysOnline;	// is the building always on?
	// production
	private int food;
	private int industryPoints;
	private int energy;
	private int securityPoints;
	private int researchPoints;
	private int titan;
	private int deuterium;
	private int duranium;
	private int crystal;
	private int iridium;
	private int deritium;
	private int credits;
	private int morale;
	private int moraleEmpire;
	//production bonus/malus
	private int foodBonus;
	private int industryBonus;
	private int energyBonus;
	private int securityBonus;
	private int researchBonus;
	private int titanBonus;
	private int deuteriumBonus;
	private int duraniumBonus;
	private int crystalBonus;
	private int iridiumBonus;
	private int deritiumBonus;
	private int allResourceBonus;
	private int creditsBonus;
	//research bonus
	private int bioTechBonus;
	private int energyTechBonus;
	private int computerTechBonus;
	private int propulsionTechBonus;
	private int constructionTechBonus;
	private int weaponTechBonus;
	//security bonus
	private int innerSecurityBonus;
	private int economySpyBonus;
	private int economySabotageBonus;
	private int researchSpyBonus;
	private int researchSabotageBonus;
	private int militarySpyBonus;
	private int militarySabogateBonus;
	//other info
	private boolean shipYard;
	private ShipSize buildableShipSizes;
	private int shipYardSpeed;
	private boolean barrack;
	private int barrackSpeed;
	private int hitPoints;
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
	private boolean worker; //does the building need workers?
	private boolean neverReady; // is the building never ready (ie tribunal)
	private boolean[] resourceDistributor;
	private int neededSystems;	//number of systems needed to build the building
	public BuildingInfo() {
		runningNumber = 0;
		ownerOfBuilding = 0;
		buildingName = "";
		buildingDescription ="";
		upgradeable = false;
		graphicFileName = "";
		maxInSystem =  new NumberOfId();
		maxInEmpire = new NumberOfId();
		onlyHomePlanet = false;
		onlyOwnColony = false;
		onlyMinorRace = false;
		onlyInSystemWithName = "";
		minInhabitants = 0;
		minInSystem = new NumberOfId();
		minInEmpire = new NumberOfId();
		onlyRace = 	false;
		planetTypes = 0;
		bioTech = 0;
		energyTech = 0;
		computerTech = 0;
		propulsionTech = 0;
		constructionTech = 0;
		weaponTech = 0;
		neededIndustry = 0;
		neededTitan = 0;
		neededDeuterium = 0;
		neededDuranium = 0;
		neededCrystal = 0;
		neededIridium = 0;
		neededDeritium = 0;
		predecessorId = 0;
		buildingEquivalent = new int[7];
		Arrays.fill(buildingEquivalent, 0);
		neededEnergy = 0;
		alwaysOnline = false;
		food = 0;
		industryPoints = 0;
		energy = 0;
		securityPoints = 0;
		researchPoints = 0;
		titan = 0;
		deuterium = 0;
		duranium = 0;
		crystal = 0;
		iridium = 0;
		deritium = 0;
		credits = 0;
		morale = 0;
		moraleEmpire = 0;
		foodBonus = 0;
		industryBonus = 0;
		energyBonus = 0;
		securityBonus = 0;
		researchBonus = 0;
		titanBonus = 0;
		deuteriumBonus = 0;
		duraniumBonus = 0;
		crystalBonus = 0;
		iridiumBonus = 0;
		deritiumBonus = 0;
		allResourceBonus = 0;
		creditsBonus = 0;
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
		militarySabogateBonus = 0;
		shipYard = false;
		buildableShipSizes = ShipSize.HUGE;
		shipYardSpeed = 0;
		barrack = false;
		barrackSpeed = 0;
		hitPoints = 0;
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
		worker = false;
		neverReady = false;
		resourceDistributor = new boolean[ResourceTypes.DERITIUM.getType() + 1];
		Arrays.fill(resourceDistributor, false);
		neededSystems = 0;
	}
	public int getRunningNumber() {
		return runningNumber;
	}
	public int getOwnerOfBuilding() {
		return ownerOfBuilding;
	}
	public String getBuildingName() {
		return buildingName;
	}
	public String getBuildingDescription() {
		return buildingDescription;
	}
	public boolean isUpgradeable() {
		return upgradeable;
	}
	public String getGraphicFileName() {
		return graphicFileName;
	}
	public NumberOfId getMaxInSystem() {
		return maxInSystem;
	}
	public NumberOfId getMaxInEmpire() {
		return maxInEmpire;
	}
	public boolean isOnlyHomePlanet() {
		return onlyHomePlanet;
	}
	public boolean isOnlyOwnColony() {
		return onlyOwnColony;
	}
	public boolean isOnlyMinorRace() {
		return onlyMinorRace;
	}
	public boolean isOnlyTakenSystem() {
		return onlyTakenSystem;
	}
	public String getOnlyInSystemWithName() {
		return onlyInSystemWithName;
	}
	public int getMinInhabitants() {
		return minInhabitants;
	}
	public NumberOfId getMinInSystem() {
		return minInSystem;
	}
	public boolean isOnlyRace() {
		return onlyRace;
	}
	public boolean getPlanetTypes(int planetClass) {
		PlanetType pt = PlanetType.fromPlanetClass(planetClass);
		return ((planetTypes & pt.getType()) == pt.getType());
	}
	public int getBioTech() {
		return bioTech;
	}
	public int getEnergyTech() {
		return energyTech;
	}
	public int getComputerTech() {
		return computerTech;
	}
	public int getPropulsionTech() {
		return propulsionTech;
	}
	public int getConstructionTech() {
		return constructionTech;
	}
	public int getWeaponTech() {
		return weaponTech;
	}
	public int getNeededIndustry() {
		return neededIndustry;
	}
	public int getNeededTitan() {
		return neededTitan;
	}
	public int getNeededDeuterium() {
		return neededDeuterium;
	}
	public int getNeededDuranium() {
		return neededDuranium;
	}
	public int getNeededCrystal() {
		return neededCrystal;
	}
	public int getNeededIridium() {
		return neededIridium;
	}
	public int getNeededDeritium() {
		return neededDeritium;
	}
	public int getNeededResource(int type) {
		ResourceTypes res = ResourceTypes.fromResourceTypes(type);
		switch(res) {
			case TITAN:
				return getNeededTitan();
			case DEUTERIUM:
				return getNeededDeuterium();
			case DURANIUM:
				return getNeededDuranium();
			case CRYSTAL:
				return getNeededCrystal();
			case IRIDIUM:
				return getNeededIridium();
			case DERITIUM:
				return getNeededDeritium();
			default:
				return 0;
		}
	}
	public int getPredecessorId() {
		return predecessorId;
	}
	public int getBuildingEquivalent(int race) {
		return buildingEquivalent[race];
	}
	public int getNeededEnergy() {
		return neededEnergy;
	}
	public int getFoodProd() {
		return food;
	}
	public int getIndustryPointsProd() {
		return industryPoints;
	}
	public int getEnergyProd() {
		return energy;
	}
	public int getSecurityPointsProd() {
		return securityPoints;
	}
	public int getResearchPointsProd() {
		return researchPoints;
	}
	public int getTitanProd() {
		return titan;
	}
	public int getDeuteriumProd() {
		return deuterium;
	}
	public int getDuraniumProd() {
		return duranium;
	}
	public int getCrystalProd() {
		return crystal;
	}
	public int getIridiumProd() {
		return iridium;
	}
	public int getDeritiumProd() {
		return deritium;
	}
	public int getResourceProd(int type) {
		ResourceTypes res = ResourceTypes.fromResourceTypes(type);
		switch(res) {
			case TITAN:
				return getTitanProd();
			case DEUTERIUM:
				return getDeuteriumProd();
			case DURANIUM:
				return getDuraniumProd();
			case CRYSTAL:
				return getCrystalProd();
			case IRIDIUM:
				return getIridiumProd();
			case DERITIUM:
				return getDeritiumProd();
			default:
				return 0;
		}
	}
	public int getCredits() {
		return credits;
	}
	public int getMoraleProd() {
		return morale;
	}
	public int getMoraleProdEmpire() {
		return moraleEmpire;
	}
	public int getFoodBonus() {
		return foodBonus;
	}
	public int getIndustryBonus() {
		return industryBonus;
	}
	public int getEnergyBonus() {
		return energyBonus;
	}
	public int getSecurityBonus() {
		return securityBonus;
	}
	public int getResearchBonus() {
		return researchBonus;
	}
	public int getTitanBonus() {
		return titanBonus;
	}
	public int getDeuteriumBonus() {
		return deuteriumBonus;
	}
	public int getDuraniumBonus() {
		return duraniumBonus;
	}
	public int getCrystalBonus() {
		return crystalBonus;
	}
	public int getIridiumBonus() {
		return iridiumBonus;
	}
	public int getDeritiumBonus() {
		return deritiumBonus;
	}
	public int getAllResourceBonus() {
		return allResourceBonus;
	}
	public int getCreditsBonus() {
		return creditsBonus;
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
	public int getMilitarySabogateBonus() {
		return militarySabogateBonus;
	}
	public boolean getHasShipYard() {
		return shipYard;
	}
	public ShipSize getMaxBuildableShipSize() {
		return buildableShipSizes;
	}
	public int getShipYardSpeed() {
		return shipYardSpeed;
	}
	public boolean getHasBarrack() {
		return barrack;
	}
	public int getBarrackSpeed() {
		return barrackSpeed;
	}
	public int getHitPoints() {
		return hitPoints;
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
	public boolean getWorker() {
		return worker;
	}
	public boolean getNeverReady() {
		return neverReady;
	}
	public boolean getAlwaysOnline() {
		return alwaysOnline;
	}
	public boolean getResourceDistributor(int res) {
		return resourceDistributor[res];
	}
	public int getNeededSystems() {
		return neededSystems;
	}
	//setters
	public void setRunningNumber(int runningNumber) {
		this.runningNumber = runningNumber;
	}
	public void setOwnerOfBuilding(int ownerOfBuilding) {
		this.ownerOfBuilding = ownerOfBuilding;
	}
	public void setBuildingName(String buildingName) {
		this.buildingName = buildingName;
	}
	public void setBuildingDescription(String buildingDescription) {
		this.buildingDescription = buildingDescription;
	}
	public void setUpgradeable(boolean upgradeable) {
		this.upgradeable = upgradeable;
	}
	public void setGraphicFileName(String graphicFileName) {
		this.graphicFileName = graphicFileName;
	}
	public void setMaxInSystem(int number, int runningNumber) {
		maxInSystem.number = number;
		maxInSystem.runningNumber = runningNumber;
	}
	public void setMaxInEmpire(int number, int runningNumber) {
		maxInEmpire.number = number;
		maxInEmpire.runningNumber = runningNumber;
	}
	public void setOnlyHomePlanet(boolean onlyHomePlanet) {
		this.onlyHomePlanet = onlyHomePlanet;
	}
	public void setOnlyOwnColony(boolean onlyOwnColony) {
		this.onlyOwnColony = onlyOwnColony;
	}
	public void setOnlyMinorRace(boolean onlyMinorRace) {
		this.onlyMinorRace = onlyMinorRace;
	}
	public void setOnlyTakenSystem(boolean onlyTakenSystem) {
		this.onlyTakenSystem = onlyTakenSystem;
	}
	public void setOnlyInSystemWithName(String onlyInSystemWithName) {
		this.onlyInSystemWithName = onlyInSystemWithName;
	}
	public void setMinInhabitants(int minInhabitants) {
		this.minInhabitants = minInhabitants;
	}
	public void setMinInSystem(int number, int runningNumber) {
		minInSystem.number = number;
		minInSystem.runningNumber = runningNumber;
	}
	public void setMinInEmpire(int number, int runningNumber) {
		minInEmpire.number = number;
		minInEmpire.runningNumber = runningNumber;
	}
	public void setOnlyRace(boolean onlyRace) {
		this.onlyRace = onlyRace;
	}
	public void setPlanetTypes(int planetClass, boolean allow) {
		PlanetType pt = PlanetType.fromPlanetClass(planetClass);
		GameConstants.setAttributes(allow, pt.getType(), planetTypes);
	}
	public void setBioTech(int bioTech) {
		this.bioTech = bioTech;
	}
	public void setEnergyTech(int energyTech) {
		this.energyTech = energyTech;
	}
	public void setComputerTech(int computerTech) {
		this.computerTech = computerTech;
	}
	public void setPropulsionTech(int propulsionTech) {
		this.propulsionTech = propulsionTech;
	}
	public void setConstructionTech(int constructionTech) {
		this.constructionTech = constructionTech;
	}
	public void setWeaponTech(int weaponTech) {
		this.weaponTech = weaponTech;
	}
	public void setNeededIndustry(int neededIndustry) {
		this.neededIndustry = neededIndustry;
	}
	public void setNeededTitan(int neededTitan) {
		this.neededTitan = neededTitan;
	}
	public void setNeededDeuterium(int neededDeuterium) {
		this.neededDeuterium = neededDeuterium;
	}
	public void setNeededDuranium(int neededDuranium) {
		this.neededDuranium = neededDuranium;
	}
	public void setNeededCrystal(int neededCrystal) {
		this.neededCrystal = neededCrystal;
	}
	public void setNeededIridium(int neededIridium) {
		this.neededIridium = neededIridium;
	}
	public void setNeededDeritium(int neededDeritium) {
		this.neededDeritium = neededDeritium;
	}
	public void setPredecessorId(int predecessorId) {
		this.predecessorId = predecessorId;
	}
	public void setBuildingEquivalent(int race, int equivalentID) {
		buildingEquivalent[race] = equivalentID;
	}
	public void setNeededEnergy(int neededEnergy) {
		this.neededEnergy = neededEnergy;
	}
	public void setFoodProd(int food) {
		this.food = food;
	}
	public void setIndustryPointsProd(int industryPoints) {
		this.industryPoints = industryPoints;
	}
	public void setEnergyProd(int energy) {
		this.energy = energy;
	}
	public void setSecurityPointsProd(int securityPoints) {
		this.securityPoints = securityPoints;
	}
	public void setResearchPointsProd(int researchPoints) {
		this.researchPoints = researchPoints;
	}
	public void setTitanProd(int titan) {
		this.titan = titan;
	}
	public void setDeuteriumProd(int deuterium) {
		this.deuterium = deuterium;
	}
	public void setDuraniumProd(int duranium) {
		this.duranium = duranium;
	}
	public void setCrystalProd(int crystal) {
		this.crystal = crystal;
	}
	public void setIridiumProd(int iridium) {
		this.iridium = iridium;
	}
	public void setDeritiumProd(int deritium) {
		this.deritium = deritium;
	}
	public void setCreditsProd(int credits) {
		this.credits = credits;
	}
	public void setMoraleProd(int morale) {
		this.morale = morale;
	}
	public void setMoraleProdEmpire(int moraleEmpire) {
		this.moraleEmpire = moraleEmpire;
	}
	public void setFoodBonus(int foodBonus) {
		this.foodBonus = foodBonus;
	}
	public void setIndustryBonus(int industryBonus) {
		this.industryBonus = industryBonus;
	}
	public void setEnergyBonus(int energyBonus) {
		this.energyBonus = energyBonus;
	}
	public void setSecurityBonus(int securityBonus) {
		this.securityBonus = securityBonus;
	}
	public void setResearchBonus(int researchBonus) {
		this.researchBonus = researchBonus;
	}
	public void setTitanBonus(int titanBonus) {
		this.titanBonus = titanBonus;
	}
	public void setDeuteriumBonus(int deuteriumBonus) {
		this.deuteriumBonus = deuteriumBonus;
	}
	public void setDuraniumBonus(int duraniumBonus) {
		this.duraniumBonus = duraniumBonus;
	}
	public void setCrystalBonus(int crystalBonus) {
		this.crystalBonus = crystalBonus;
	}
	public void setIridiumBonus(int iridiumBonus) {
		this.iridiumBonus = iridiumBonus;
	}
	public void setDeritiumBonus(int deritiumBonus) {
		this.deritiumBonus = deritiumBonus;
	}
	public void setAllResourceBonus(int allResourceBonus) {
		this.allResourceBonus = allResourceBonus;
	}
	public void setCreditsBonus(int creditsBonus) {
		this.creditsBonus = creditsBonus;
	}
	public void setBioTechBonus(int bioTechBonus) {
		this.bioTechBonus = bioTechBonus;
	}
	public void setEnergyTechBonus(int energyTechBonus) {
		this.energyTechBonus = energyTechBonus;
	}
	public void setComputerTechBonus(int computerTechBonus) {
		this.computerTechBonus = computerTechBonus;
	}
	public void setPropulsionTechBonus(int propulsionTechBonus) {
		this.propulsionTechBonus = propulsionTechBonus;
	}
	public void setConstructionTechBonus(int constructionTechBonus) {
		this.constructionTechBonus = constructionTechBonus;
	}
	public void setWeaponTechBonus(int weaponTechBonus) {
		this.weaponTechBonus = weaponTechBonus;
	}
	public void setInnerSecurityBonus(int innerSecurityBonus) {
		this.innerSecurityBonus = innerSecurityBonus;
	}
	public void setEconomySpyBonus(int economySpyBonus) {
		this.economySpyBonus = economySpyBonus;
	}
	public void setEconomySabotageBonus(int economySabotageBonus) {
		this.economySabotageBonus = economySabotageBonus;
	}
	public void setResearchSpyBonus(int researchSpyBonus) {
		this.researchSpyBonus = researchSpyBonus;
	}
	public void setResearchSabotageBonus(int researchSabotageBonus) {
		this.researchSabotageBonus = researchSabotageBonus;
	}
	public void setMilitarySpyBonus(int militarySpyBonus) {
		this.militarySpyBonus = militarySpyBonus;
	}
	public void setMilitarySabogateBonus(int militarySabogateBonus) {
		this.militarySabogateBonus = militarySabogateBonus;
	}
	public void setShipYard(boolean shipYard) {
		this.shipYard = shipYard;
	}
	public void setBuildableShipSizes(ShipSize buildableShipSizes) {
		this.buildableShipSizes = buildableShipSizes;
	}
	public void setShipYardSpeed(int shipYardSpeed) {
		this.shipYardSpeed = shipYardSpeed;
	}
	public void setBarrack(boolean barrack) {
		this.barrack = barrack;
	}
	public void setBarrackSpeed(int barrackSpeed) {
		this.barrackSpeed = barrackSpeed;
	}
	public void setHitPoints(int hitPoints) {
		this.hitPoints = hitPoints;
	}
	public void setShieldPower(int shieldPower) {
		this.shieldPower = shieldPower;
	}
	public void setShieldPowerBonus(int shieldPowerBonus) {
		this.shieldPowerBonus = shieldPowerBonus;
	}
	public void setShipDefend(int shipDefend) {
		this.shipDefend = shipDefend;
	}
	public void setShipDefendBonus(int shipDefendBonus) {
		this.shipDefendBonus = shipDefendBonus;
	}
	public void setGroundDefend(int groundDefend) {
		this.groundDefend = groundDefend;
	}
	public void setGroundDefendBonus(int groundDefendBonus) {
		this.groundDefendBonus = groundDefendBonus;
	}
	public void setScanPower(int scanPower) {
		this.scanPower = scanPower;
	}
	public void setScanPowerBonus(int scanPowerBonus) {
		this.scanPowerBonus = scanPowerBonus;
	}
	public void setScanRange(int scanRange) {
		this.scanRange = scanRange;
	}
	public void setScanRangeBonus(int scanRangeBonus) {
		this.scanRangeBonus = scanRangeBonus;
	}
	public void setShipTraining(int shipTraining) {
		this.shipTraining = shipTraining;
	}
	public void setTroopTraining(int troopTraining) {
		this.troopTraining = troopTraining;
	}
	public void setResistance(int resistance) {
		this.resistance = resistance;
	}
	public void setAddedTradeRoutes(int addedTradeRoutes) {
		this.addedTradeRoutes = addedTradeRoutes;
	}
	public void setIncomeOnTradeRoutes(int incomeOnTradeRoutes) {
		this.incomeOnTradeRoutes = incomeOnTradeRoutes;
	}
	public void setShipRecycling(int shipRecycling) {
		this.shipRecycling = shipRecycling;
	}
	public void setBuildingBuildSpeed(int buildingBuildSpeed) {
		this.buildingBuildSpeed = buildingBuildSpeed;
	}
	public void setUpdateBuildSpeed(int updateBuildSpeed) {
		this.updateBuildSpeed = updateBuildSpeed;
	}
	public void setShipBuildSpeed(int shipBuildSpeed) {
		this.shipBuildSpeed = shipBuildSpeed;
	}
	public void setTroopBuildSpeed(int troopBuildSpeed) {
		this.troopBuildSpeed = troopBuildSpeed;
	}
	public void setWorker(boolean worker) {
		this.worker = worker;
	}
	public void setNeverReady(boolean neverReady) {
		this.neverReady = neverReady;
	}
	public void setAlwaysOnline(boolean alwaysOnline) {
		this.alwaysOnline = alwaysOnline;
	}
	public void setResourceDistributor(int res, boolean is) {
		resourceDistributor[res] = is;
	}
	public void setNeededSystems(int neededSystems) {
		this.neededSystems = neededSystems;
	}
	public String getProductionAsString() {
		return getProductionAsString(1);
	}
	public String getProductionAsString(int number) {
		return ""; //TODO: CONTINUE
	}
}