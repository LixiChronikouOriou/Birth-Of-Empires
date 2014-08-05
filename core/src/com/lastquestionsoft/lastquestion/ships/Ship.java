package com.lastquestionsoft.lastquestion.ships;

import com.badlogic.gdx.utils.Array;
import com.lastquestionsoft.lastquestion.ResourceManager;
import com.lastquestionsoft.lastquestion.constants.CombatTactics;
import com.lastquestionsoft.lastquestion.constants.DiplomaticAgreement;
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
	/// TODO from setcurrentorderaccordingtotype

	public boolean isStation() {
		return type == ShipType.OUTPOST || type == ShipType.STARBASE;
	}
	public boolean isAlien(){
		return type == ShipType.ALIEN;
	}
	public boolean hasTarget() {
		return targetCoord.x != -1 && targetCoord.y != -1;
	}
	public void unsetCurrentOrder() {
		terraformingPlanet = -1;
		boolean wasTerraform = currentOrder == ShipOrder.TERRAFORM;
		currentOrder = ShipOrder.NONE;
//TODO:		if(wasTerraform)
//			resourceManager.getUniverseMap().getStarSystemAt(coordinates.x, coordinates.y).recalcPlanetsTerraformingStatus();
	}
	public boolean canCloak() {
		return stealthGrade >= 4 && !isStation();
	}
}
