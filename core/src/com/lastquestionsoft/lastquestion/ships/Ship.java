package com.lastquestionsoft.lastquestion.ships;

import com.badlogic.gdx.utils.Array;
import com.lastquestionsoft.lastquestion.ResourceManager;
import com.lastquestionsoft.lastquestion.constants.CombatTactics;
import com.lastquestionsoft.lastquestion.constants.DiplomaticAgreement;
import com.lastquestionsoft.lastquestion.constants.GameConstants;
import com.lastquestionsoft.lastquestion.constants.ShipOrder;
import com.lastquestionsoft.lastquestion.constants.ShipRange;
import com.lastquestionsoft.lastquestion.constants.ShipSize;
import com.lastquestionsoft.lastquestion.constants.ShipSpecial;
import com.lastquestionsoft.lastquestion.constants.ShipType;
import com.lastquestionsoft.lastquestion.galaxy.StarSystem;
import com.lastquestionsoft.lastquestion.general.InGameEntity;
import com.lastquestionsoft.lastquestion.general.StringDB;
import com.lastquestionsoft.lastquestion.races.Race;
import com.lastquestionsoft.lastquestion.troops.Troop;
import com.lastquestionsoft.lastquestion.troops.TroopInfo;
import com.lastquestionsoft.lastquestion.utils.IntPoint;

public class Ship extends InGameEntity {
	protected Hull hull;								// hull strength of the ship
	protected Shield shield;							// shield strength of the ship
	protected Array<TorpedoWeapons> torpedoWeapons;		// torpedo weapons of the ship
	protected Array<BeamWeapons> beamWeapons;			// beam weapons of the ship;
	protected int ID;					// ID of the ship
	protected int maintenanceCosts;		// maintenance costs of the ship
	protected ShipType type;			// type of the ship
	protected ShipSize size;			// size of the ship
	protected int maneuverabilty;		// maneuverability of the ship
	protected int speed;				// the speed of the ship
	protected ShipRange range;			// range of the ship
	protected int scanPower;			// scan power of the ship
	protected int scanRange;			// scan range of the ship
	protected int storageRoom;			// storage size of the ship
	protected int colonizePoints;		// colony/terraform points -> time to colonize/terraform
	protected int stationBuildPoints;	// outpost build points -> time to build
	protected ShipSpecial[] special;	// the two possible special abilities of the ship
	protected String shipClass;			// name of the ship class

	private int stealthGrade;			// cloak power of the ship - 0 = no cloaking
	private ShipOrder currentOrder;		// the current orders of the ship
	private IntPoint targetCoord;		// the target of the ship
	private Array<IntPoint> path;		// the path of the ship towards the goal
	private boolean cloakOn;			// is the cloak turned on?
	private int terraformingPlanet;		// number of the planet which is currently terraformed
	//correct values: (-1: none, 0 <= m_nTerraformingPlanet <= (planet count -1) otherwise
	private boolean flagShip;			// is this ship a flagship? (only one per Empire)
	private int crewExperience;			// experience of the crew of the ship
	private Array<Troop> troops;		// troops which are transported by the ship
	private int[] loadedResources;		// the resources which are loaded on the ship

	protected CombatTactics combatTactics;	// tactics of the ship in combat

	public Ship(ResourceManager res) {
		super(res);
		type = ShipType.PROBE;
	}
	public Hull getHull() {
		return hull;
	}
	public Shield getShield() {
		return shield;
	}
	public Array<TorpedoWeapons> getTorpedoWeapons() {
		return torpedoWeapons;
	}
	public Array<BeamWeapons> getBeamWeapons() {
		return beamWeapons;
	}
	public Array<Troop> getTroops() {
		return troops;
	}
	public int getID() {
		return ID;
	}
	public IntPoint getTargetCoord() {
		return targetCoord;
	}
	public Array<IntPoint> getPath() {
		return path;
	}
	public int getMaintenanceCosts() {
		return maintenanceCosts;
	}
	public int getStealthGrade() {
		return stealthGrade;
	}
	public boolean isCloakOn() {
		return cloakOn;
	}
	public ShipType getShipType() {
		return type;
	}
	public ShipSize getSize() {
		return size;
	}
	public int getManeuverabilty() {
		return maneuverabilty;
	}
	public ShipRange getRange() {
		return range;
	}
	public int getSpeed() {
		return speed;
	}
	public int getScanPower() {
		return scanPower;
	}
	public int getScanRange() {
		return scanRange;
	}
	public int getColonizePoints() {
		return colonizePoints;
	}
	public int getStationBuildPoints() {
		return stationBuildPoints;
	}
	public ShipOrder getCurrentOrder() {
		return currentOrder;
	}
	public int getTerraformingPlanet() {
		return terraformingPlanet;
	}
	public String getShipClass() {
		return shipClass;
	}
	public String getShipTypeAsString() {
		return getShipTypeAsString(false);
	}
	public String getShipTypeAsString(boolean plural) {
		if(plural)
			return StringDB.getString(type.getPluralName());
		else
			return StringDB.getString(type.getName());
	}
	public String getCurrentOrderAsString() {
		return StringDB.getString(currentOrder.getName());
	}
	public String getCurrentTacticsAsString() {
		return StringDB.getString(combatTactics.getName());
	}
	public String getCurrentTargetAsString(Race forRace) {
		String target;
		if(forRace.getRaceId() == owner.getRaceId()
			|| forRace.getAgreement(owner.getRaceId()).getType() >= DiplomaticAgreement.ALLIANCE.getType()) {
			if(hasTarget()) {
				StarSystem system = resourceManager.getUniverseMap().getStarSystemAt(targetCoord.x, targetCoord.y);
				target = system.getName();
			} else
				target = StringDB.getString(ShipOrder.NONE.getName());
		} else
			target = StringDB.getString("UNKNOWN");
		return target;
	}
	public boolean isFlagShip() {
		return flagShip;
	}
	public int getCrewExperience() {
		return crewExperience;
	}
	public int getStorageRoom() {
		return storageRoom;
	}
	public int[] getLoadedResources() {
		return loadedResources;
	}
	public CombatTactics getCombatTactics() {
		return combatTactics;
	}
	public void setID(int iD) {
		ID = iD + 10000;
	}
	public void setHull(Hull hull) {
		this.hull = hull;
	}
	public void setCoordinates(int x, int y) {
		coordinates = new IntPoint(x, y);
	}
	public void setTargetCoord(IntPoint targetCoord) {
		setTargetCoord(targetCoord, false);
	}
	//when setting a ship target, some running orders need to be unset if they're active
	//this function calculates whether that's needed
	private static boolean shouldUnsetOrder(ShipOrder order) {
		switch(order) {
		case ATTACK_SYSTEM:
		case BLOCKADE_SYSTEM:
		case DESTROY_SHIP:
		case COLONIZE:
		case TERRAFORM:
		case BUILD_OUTPOST:
		case BUILD_STARBASE:
		case UPGRADE_OUTPOST:
		case UPGRADE_STARBASE:
		case WAIT_SHIP_ORDER:
		case SENTRY_SHIP_ORDER:
		case REPAIR:
		case IMPROVE_SHIELDS:
		case EXTRACT_DEUTERIUM:
			return true;
		default:
			return false;
		}
	}
	public void setTargetCoord(IntPoint targetCoord, boolean simpleSetter) {
		this.targetCoord = targetCoord;
		if(!hasTarget())
			path.clear();

		if(simpleSetter)
			return;
		if(!targetCoord.equals(new IntPoint(-1, -1)) && shouldUnsetOrder(currentOrder)) {
			setTerraform(-1);
			unsetCurrentOrder();
		}
	}
	public void setMaintenanceCosts(int maintenanceCosts) {
		this.maintenanceCosts = maintenanceCosts;
	}
	public void setType(ShipType type) {
		this.type = type;
	}
	public void setSize(ShipSize size) {
		this.size = size;
	}
	public void setManeuverabilty(int maneuverabilty) {
		this.maneuverabilty = maneuverabilty;
	}
	public void setSpeed(int speed) {
		this.speed = speed;
	}
	public void setRange(ShipRange range) {
		this.range = range;
	}
	public void setScanPower(int scanPower) {
		this.scanPower = scanPower;
	}
	public void setScanRange(int scanRange) {
		this.scanRange = scanRange;
	}
	public void setStealthGrade(int stealthGrade) {
		this.stealthGrade = stealthGrade;
	}
	public void setCloak(boolean cloakOn) {
		if(!canCloak()) {
			return;
		}
		this.cloakOn = cloakOn;
	}
	public void setStorageRoom(int storageRoom) {
		this.storageRoom = storageRoom;
	}
	public void setLoadedResource(int add, int res) {
		loadedResources[res] += add;
	}
	public void setColonizePoints(int colonizePoints) {
		this.colonizePoints = colonizePoints;
	}
	public void setStationBuildPoints(int stationBuildPoints) {
		this.stationBuildPoints = stationBuildPoints;
	}
	public void setCurrentOrder(ShipOrder order) {
		if(currentOrder == ShipOrder.TERRAFORM)
			setTerraform(-1);
		currentOrder = order;
	}
	public void setSpecial(int n, ShipSpecial ability) {
		special[n] = ability;
	}
	public void setTerraform() {
		setTerraform(-1);
	}
	public void setTerraform(int planetNumber) {
		if(planetNumber == -1) {
			if(currentOrder == ShipOrder.TERRAFORM)
				currentOrder = ShipOrder.NONE;
		} else
			currentOrder = ShipOrder.TERRAFORM;
		terraformingPlanet = planetNumber;
//TODO:		resourceManager.getUniverseMap().getStarSystemAt(coordinates.x, coordinates.y).recalcPlanetsTerraformingStatus();
	}
	public void setShipClass(String shipClass) {
		this.shipClass = shipClass;
	}
	public void setFlagShip(boolean is) {
		flagShip = is;
	}
	public void setCombatTactics(CombatTactics tactics, boolean alsoIfRetreat) {
		if(!alsoIfRetreat && combatTactics == CombatTactics.CT_RETREAT)
			return;
		combatTactics = tactics;
	}
	public void setCurrentOrderAccordingToType() {
		unsetCurrentOrder();
		setCombatTacticsAccordingToType();
	}
	/**
	 * sets tactics to AVOID if it's a civilian ship, else to ATTACK
	 */
	public void setCombatTacticsAccordingToType() {
		combatTactics = isNonCombat() ? CombatTactics.CT_AVOID : CombatTactics.CT_ATTACK;
	}
	public void unsetCurrentOrder() {
		terraformingPlanet = -1;
		boolean wasTerraform = currentOrder == ShipOrder.TERRAFORM;
		currentOrder = ShipOrder.NONE;
//TODO:		if(wasTerraform)
//			resourceManager.getUniverseMap().getStarSystemAt(coordinates.x, coordinates.y).recalcPlanetsTerraformingStatus();
	}
	public boolean removeDestroyed(Race owner, int round, String event, String status, Array<String> destroyedShips) {
		return removeDestroyed(owner, round, event, status, destroyedShips, "");
	}
	public boolean removeDestroyed(Race owner, int round, String event, String status, Array<String> destroyedShips, String anomaly) {
		if(isAlive())
			return true;
		//TODO: add to lost ship history
		if(destroyedShips != null)
			destroyedShips.add(name + " ( " + getShipTypeAsString() + " , " + shipClass + ":");
		//TODO: if flagship.... etc
		return false;
	}
	/**
	 * This function calculates the experience of the ship after a new turn.
	 * It doesn't includes experience received in combat as those are added after the battle
	 */
	public void calcExp() {
	/*
	 Starts with 0 (except ships created in systems with an Academy built, which start with 250?).
	 0 - inexperienced, experience grows with 10/turn until 250
	 250 - rookie, experience grows with 5/turn until 500
	 500 - normal, experience doesn't grows except in combat
	 1000 - elite
	 2500 - Professional etc.

	 For gaining experience there are several possibilities:
	 1. random events, which give out exp (ie: survived ion storm, diplomatic escort)
	 2. exploration missions (scanned pulsar, neutron star, black hole, wormhole, nebula)
	 3. academy: if a normal or higher ship is in the fleet, the exp gain of inexperienced or rookie crews will be doubled for each turn
	 4. invasion: ships get (population loss in billions) * 100 + active ship defense exp
	 5. system blockades, raids: doubles the exp gain for inexperienced and rookie crews
	 6. system attack: (population loss in billions) * 100 + active ship defense exp
	 7. ship battle: ((medium exp of all enemy ships)/((medium exp of all enemy ships) + (medium exp of own ships)))*(total hull damage of enemy) / 100. This results in a higher exp for damage inflicted to experienced ships
	 */
		int expAdd = 0;
		switch(getExpLevel()) {
		case 0:
			expAdd = 15; break;
		case 1:
			expAdd = 10; break;
		case 2:
			expAdd = 5; break;
		}
		setCrewExperience(expAdd);
	}
	public void adoptOrdersFrom(Ship ship) {
		ShipOrder order = ship.getCurrentOrder();
		setTerraform(ship.terraformingPlanet);
		currentOrder = order;
		combatTactics = ship.getCombatTactics();
		targetCoord = ship.getTargetCoord();
	}
	public void setCrewExperience(int add) {
		if(type != ShipType.PROBE && ! isAlien())
			crewExperience = Math.min(64000, crewExperience + add);
	}
	public void applyTraining(int xp, boolean veteran) {
		if(!veteran || getExpLevel() >= 4)
			setCrewExperience(xp);
		else
			setCrewExperience(xp * 2);
	}
	public boolean applyIonStormEffects() {
		// all crew experience is lost
		crewExperience = 0;
		// maximum shield grows by 3% up to the double of the shield type
		int maxMaxShield = getMaxMaxShield();
		int oldMaxShield = shield.getMaxShield();
		if(oldMaxShield >= maxMaxShield)
			return true;
		int newMaxShield = (int) (oldMaxShield * 1.03);
		boolean improvementFinished = false;
		if(newMaxShield >= maxMaxShield) {
			newMaxShield = maxMaxShield;
			improvementFinished = true;
		}
		shield.modifyShield(newMaxShield, shield.getShieldType(), shield.isRegenerative());
		return improvementFinished;
	}
	public boolean unassignFlagship() {
		boolean is = isFlagShip();
		setFlagShip(false);
		return is;
	}
	public int getCompleteOffensivePower() {
		return getCompleteOffensivePower(true, true);
	}
	/**
	 * Function returns the entire offensive power of the ship (for comparison)
	 * @param beams
	 * @param torpedos
	 * @return
	 */
	public int getCompleteOffensivePower(boolean beams, boolean torpedos) {
		int beamDmg = 0;
		if(beams) {
			for(BeamWeapons bw : beamWeapons) {
				double typeBonus = bw.getBeamType() / 10.0;
				typeBonus *= (100 + bw.getBonus()) / 100.0;
				int tempBeamDmg = bw.getBeamPower() * bw.getBeamNumber() * bw.getShootNumber();
				// if no damage is inflicted to the hull because the damage is too low, reduce the
				// beam damage, except if piercing
				boolean halfdmg = bw.getBeamPower() * GameConstants.DAMAGE_TO_HULL < 1;

				if(bw.isPiercing())
					tempBeamDmg = (int)(tempBeamDmg * 1.5);
				if(bw.isModulating())
					tempBeamDmg *= 3;
				else if(halfdmg)
					tempBeamDmg /= 2;

				tempBeamDmg = bw.getBeamLength() * (100 / (bw.getBeamLength() + bw.getRechargeTime()));
				tempBeamDmg += (bw.getBeamLength() > (100 % (bw.getBeamLength() + bw.getRechargeTime()))) ? (100 % (bw.getBeamLength() + bw.getRechargeTime())) : bw.getBeamLength();

				beamDmg += tempBeamDmg;
				beamDmg = (int)(beamDmg * typeBonus);
			}
			beamDmg /= 2;
		}
		int torpedoDmg = 0;
		if(torpedos) {
			for(TorpedoWeapons tw : torpedoWeapons) {
				int tempTorpedoDmg = tw.getTorpedoPower() * tw.getNumber() * 100 * tw.getNumberOfTubes() / tw.getTubeFirerate();
				boolean halfdmg = tw.getTorpedoPower() * GameConstants.DAMAGE_TO_HULL < 1;

				int type = tw.getTorpedoType();
				// not the real damage, but special abilities do a higher damage
				if(TorpedoInfo.isPenetrating(type))
					tempTorpedoDmg = (int)(tempTorpedoDmg * 1.5);
				if(TorpedoInfo.isIgnoreAllShields(type))
					tempTorpedoDmg *= 3;
				if(TorpedoInfo.isCollapseShields(type))
					tempTorpedoDmg = (int)(tempTorpedoDmg * 1.25);
				if(TorpedoInfo.isDoubleShieldDmg(type))
					tempTorpedoDmg = (int)(tempTorpedoDmg * 1.5);
				if(TorpedoInfo.isDoubleHullDmg(type))
					tempTorpedoDmg = tempTorpedoDmg * 2;
				if(TorpedoInfo.isReduceManeuver(type))
					tempTorpedoDmg = (int)(tempTorpedoDmg * 1.1);

				if(halfdmg && !TorpedoInfo.isIgnoreAllShields(type))
					tempTorpedoDmg /= 2;

				torpedoDmg += tempTorpedoDmg;
			}
		}

		// stations get a bonus because they have no firing angles to consider
		if(isStation()) {
			beamDmg = (int)(beamDmg * 1.5);
			torpedoDmg = (int)(torpedoDmg * 1.5);
		}

		// consider maneuverability
		double man = 1.0;
		if(!isStation())
			man = (maneuverabilty - 4.0)/10.0 * 1.75 + 1.0;

		double cloak = 1.0;
		if(cloakOn)
			cloak = 1.25;

		return (int)((beamDmg + torpedoDmg) * man * cloak);
	}
	public int getCompleteDefensivePower() {
		return getCompleteDefensivePower(true, true);
	}
	/**
	 * Function returns the entire defensive strength of the ship.
	 * The maximum hull and shield values are used, and it doesn't represent a combat info.
	 * @param shields
	 * @param hull
	 * @return
	 */
	public int getCompleteDefensivePower(boolean useShields, boolean useHull) {
		int def = 0;
		if(useHull) {
			def += hull.getMaxHull();
			if(hull.isAblative())
				def = (int)(def * 1.3);
			if(hull.isPolarisation())
				def = (int)(def * 1.3);
			// hull is twice as important as hull
			def *= 2;
		}

		if(useShields)
			def += shield.getMaxShield() + (shield.getMaxShield() / 300 + 2 * shield.getShieldType()) * 100;

		double man = 1.0;
		if(!isStation())
			man = (maneuverabilty - 4.0)/10.0 * 1.75 + 1.0;

		double cloak = 1.0;
		if(cloakOn)
			cloak = 1.25;

		return (int)(def * man * cloak);
	}
	/**
	 * Function returns the experience level of the ship
	 * @return
	 */
	public int getExpLevel() {
		int exp = crewExperience;
		// Inexperienced
		if (exp < 250)
			return 0;
		// Rookie
		else if (exp < 500)
			return 1;
		// Normal
		else if (exp < 1000)
			return 2;
		// Professional
		else if (exp < 2500)
			return 3;
		// Veteran
		else if (exp < 5000)
			return 4;
		// Elite
		else if (exp < 10000)
			return 5;
		// Legendary
		else
			return 6;
	}
	public int getUsedStorageRoom(Array<TroopInfo> troopInfo) {
		return 0;
	}
	public int getMaxMaxShield() {
		return resourceManager.getShipInfos().get(ID - 10000).getShield().getMaxShield();
	}
	public boolean isAlive() {
		return hull.getCurrentHull() >= 1;
	}
	public boolean isNonCombat() {
		return type.getType() <= ShipType.PROBE.getType();
	}

	public boolean isStation() {
		return type == ShipType.OUTPOST || type == ShipType.STARBASE;
	}
	public boolean isAlien(){
		return type == ShipType.ALIEN;
	}
	public boolean hasTarget() {
		return targetCoord.x != -1 && targetCoord.y != -1;
	}
	public boolean canCloak() {
		return stealthGrade >= 4 && !isStation();
	}
}
