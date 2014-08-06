package com.lastquestionsoft.lastquestion.ships;

import com.lastquestionsoft.lastquestion.ResourceManager;
import com.lastquestionsoft.lastquestion.constants.ResourceTypes;
import com.lastquestionsoft.lastquestion.general.GameResources;

/**
 * @author dragon
 * @version 1.1
 */
public class ShipInfo extends Ship {
	private int race;	// which race can build the ship
	// necessary research
	private int bioTech;
	private int energyTech;
	private int compTech;
	private int propulsionTech;
	private int constructionTech;
	private int weaponTech;
	// resources needed to build ship
	private int neededIndustry;
	private int neededTitan;
	private int neededDeuterium;
	private int neededDuranium;
	private int neededCrystal;
	private int neededIridium;
	private int neededDeritium;
	// base costs, as the needed costs vary over time
	private int baseIndustry;
	private int baseTitan;
	private int baseDeuterium;
	private int baseDuranium;
	private int baseCrystal;
	private int baseIridium;
	private int baseDeritium;
	// restricted to build in system == name?
	private String onlyInSystem;
	// ship class which is replaced by this one.
	private String obsoletesClass;

	public ShipInfo(ResourceManager res) {
		super(res);
		race = 0;
		bioTech = 0;
		energyTech = 0;
		compTech = 0;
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
		baseIndustry = 0;
		baseTitan = 0;
		baseDeuterium = 0;
		baseDuranium = 0;
		baseCrystal = 0;
		baseIridium = 0;
		baseDeritium = 0;
	}
	public int getRace() {
		return race;
	}
	public int getBioTech() {
		return bioTech;
	}
	public int getEnergyTech() {
		return energyTech;
	}
	public int getCompTech() {
		return compTech;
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
	public int getBaseIndustry() {
		return baseIndustry;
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
	public GameResources getNeededResource() {
		return new GameResources(0, neededTitan, neededDeuterium, neededDuranium, neededCrystal, neededIridium, neededDeritium);
	}
	public int getNeededResource(int res) {

		if (res == ResourceTypes.TITAN.getType()) {
			return getNeededTitan();
		} else if (res == ResourceTypes.DEUTERIUM.getType()) {
			return getNeededDeuterium();
		} else if (res == ResourceTypes.DURANIUM.getType()) {
			return getNeededDuranium();
		} else if (res == ResourceTypes.CRYSTAL.getType()) {
			return getNeededCrystal();
		} else if (res == ResourceTypes.IRIDIUM.getType()) {
			return getNeededIridium();
		} else if (res == ResourceTypes.DERITIUM.getType()) {
			return getNeededDeritium();
		} else {
			return 0;
		}
	}
	public String getOnlyInSystem() {
		return onlyInSystem;
	}
	public String getObsoletesClass() {
		return obsoletesClass;
	}
	public void setRace(int race) {
		this.race = race;
	}
	public void setBioTech(int bioTech) {
		this.bioTech = bioTech;
	}
	public void setEnergyTech(int energyTech) {
		this.energyTech = energyTech;
	}
	public void setCompTech(int compTech) {
		this.compTech = compTech;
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
		baseIndustry = neededIndustry;
	}
	public void setNeededTitan(int neededTitan) {
		this.neededTitan = neededTitan;
		baseTitan = neededTitan;
	}
	public void setNeededDeuterium(int neededDeuterium) {
		this.neededDeuterium = neededDeuterium;
		baseDeuterium = neededDeuterium;
	}
	public void setNeededDuranium(int neededDuranium) {
		this.neededDuranium = neededDuranium;
		baseDuranium = neededDuranium;
	}
	public void setNeededCrystal(int neededCrystal) {
		this.neededCrystal = neededCrystal;
		baseCrystal = neededCrystal;
	}
	public void setNeededIridium(int neededIridium) {
		this.neededIridium = neededIridium;
		baseIridium = neededIridium;
	}
	public void setNeededDeritium(int neededDeritium) {
		this.neededDeritium = neededDeritium;
		baseDeritium = neededDeritium;
	}
	public void setOnlyInSystem(String onlyInSystem) {
		this.onlyInSystem = onlyInSystem;
	}
	public void setObsoletesClass(String obsoletesClass) {
		this.obsoletesClass = obsoletesClass;
	}
	public void deleteWeapons() {
		torpedoWeapons.clear();
		beamWeapons.clear();
	}
	/**
	 * Calculates the final resource costs of the ship
	 */
	public void calculateFinalCosts() {
		neededIndustry = 0;
		neededTitan = 0;
		neededDeuterium = 0;
		neededDuranium = 0;
		neededCrystal = 0;
		neededIridium = 0;
		neededDeritium = 0;
		int beamTypeAdd = 0;
		for(BeamWeapons bw : beamWeapons)
			beamTypeAdd += (bw.getBeamPower() *
							bw.getBeamNumber() *
							bw.getBeamType() * 3);
		if(beamWeapons.size > 1)
			beamTypeAdd /= beamWeapons.size;
		neededIndustry += beamTypeAdd;
		neededIndustry += getCompleteOffensivePower();
		// a double hull grows industry costs by 25%
		if(hull.isDoubleHull())
			neededIndustry += (int)(getCompleteDefensivePower() / 1.5f);
		else
			neededIndustry += getCompleteDefensivePower() / 2;
		neededIndustry += getShield().getMaxShield() / 200 * (int)(Math.pow(getShield().getShieldType(), 2.5f));
		neededIndustry /= 2;

		neededIndustry += baseIndustry;
		neededTitan += baseTitan;
		neededDeuterium += baseDeuterium;
		neededDuranium += baseDuranium;
		neededCrystal += baseCrystal;
		neededIridium += baseIridium;
		neededDeritium += baseDeritium;

		int hullMaterial = hull.getHullMaterial();
		if (hullMaterial == ResourceTypes.TITAN.getType()) {
			neededTitan += hull.getBaseHull() * (hull.isDoubleHull() ? 2 :1);
		} else if (hullMaterial == ResourceTypes.DURANIUM.getType()) {
			neededDuranium += hull.getBaseHull() * (hull.isDoubleHull() ? 2 :1);
		} else if (hullMaterial == ResourceTypes.IRIDIUM.getType()) {
			neededIridium += hull.getBaseHull() * (hull.isDoubleHull() ? 2 :1);
		}
		// for torpedoes with power over 500 we need extra deuterium
		for(TorpedoWeapons tw : torpedoWeapons)
			if(tw.getTorpedoPower() >= 500)
				neededDeuterium += tw.getTorpedoPower() * tw.getNumber() * tw.getNumberOfTubes();
	}
	/**
	 * Function sets the first order of the ship after being built based in its type
	 */
	public void setStartOrder() {
		setCurrentOrderAccordingToType();
	}
	public void setStartTactics() {
		setCombatTacticsAccordingToType();
	}
	public boolean isThisShipBuildableNow(int[] researchLevels) {
		if(researchLevels[5] < getWeaponTech())
			return false;
		if(researchLevels[4] < getConstructionTech())
			return false;
		if(researchLevels[3] < getPropulsionTech())
			return false;
		if(researchLevels[2] < getCompTech())
			return false;
		if(researchLevels[1] < getEnergyTech())
			return false;
		if(researchLevels[0] < getBioTech())
			return false;

		return true;
	}
}
