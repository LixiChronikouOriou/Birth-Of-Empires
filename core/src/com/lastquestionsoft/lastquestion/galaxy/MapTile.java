package com.lastquestionsoft.lastquestion.galaxy;

import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

import com.badlogic.gdx.utils.ObjectMap;
import com.badlogic.gdx.utils.ObjectMap.Entry;
import com.lastquestionsoft.lastquestion.GamePreferences;
import com.lastquestionsoft.lastquestion.ResourceManager;
import com.lastquestionsoft.lastquestion.constants.DiplomaticAgreement;
import com.lastquestionsoft.lastquestion.constants.ShipOrder;
import com.lastquestionsoft.lastquestion.constants.ShipType;
import com.lastquestionsoft.lastquestion.general.InGameEntity;
import com.lastquestionsoft.lastquestion.races.Major;
import com.lastquestionsoft.lastquestion.races.Race;
import com.lastquestionsoft.lastquestion.ships.ShipMap;
import com.lastquestionsoft.lastquestion.ships.Ships;

/**
 * @author dragon
 *
 */
public class MapTile extends InGameEntity {
	public enum DiscoverStatus {
		DISCOVER_STATUS_NONE(0),
		DISCOVER_STATUS_SCANNED(1),
		DISCOVER_STATUS_KNOWN(2),
		DISCOVER_STATUS_FULL_KNOWN(3);
		private int status;
		private DiscoverStatus(int status) {
			this.status = status;
		}
		public int getValue() {
			return status;
		}
	};

	private boolean sunSystem;

	/// Variable stores statues of the sector, where 0 -> nothing, 1 -> scanned,
	/// 2 -> name known, 3 -> everything including planets are known
	private ObjectMap<String, DiscoverStatus> statusMap;
	/// Is there a shipyard present
	private Set<String> shipPort;
	//The ships currently in this map tile, by race
	//main shipmap responsible for updating, ships in fleets included inside of the ships in this variable
	protected ObjectMap<String, ShipMap> ships;
	/// Is a major race building a station in the sector?
	private ObjectMap<String, ShipOrder> isStationBuild;
	/// Scan strength of the races in this sector
	private ObjectMap<String, Integer> scanPower;
	/// Scan power needed by a major race in order to detect a ship in this sector
	private ObjectMap<String, Integer> neededScanPower;
	/// The build points which are needed to complete station
	private ObjectMap<String, Integer> neededStationPoints;
	/// The build points which are needed to build station (for percent display)
	private ObjectMap<String, Integer> startStationPoints;
	/// Points which show who has the most influence in this sector. The one with the most points controls
	/// this sector if nobody else has an Outpost or Colony in this sector
	private ObjectMap<String, Integer> ownerPoints;
	/// possible anomaly in this sector. Null if none present
	private Anomaly anomaly;

	MapTile(ResourceManager res) {
		this(-1,-1, res);
	}

	MapTile(int x, int y, ResourceManager res) {
		super(x, y, res);
		sunSystem = false;
		statusMap = new ObjectMap<String, DiscoverStatus>();
		shipPort = new HashSet<String>();
		ships = new ObjectMap<String, ShipMap>();
		isStationBuild = new ObjectMap<String, ShipOrder>();
		scanPower = new ObjectMap<String, Integer>();
		neededScanPower = new ObjectMap<String, Integer>();
		neededStationPoints = new ObjectMap<String, Integer>();
		startStationPoints = new ObjectMap<String, Integer>();
		ownerPoints = new ObjectMap<String, Integer>();
		anomaly = null;
	}
	protected void reset(boolean callUp) {
		if(callUp)
			super.reset();
		sunSystem = false;
		anomaly = null;
		statusMap.clear();
		startStationPoints.clear();
		neededStationPoints.clear();
		clearAllPoints();
	}
	/**
	 * In the beginning of each turn we have to set the isStationBuild to false, later
	 * if ships make actions these will be corrected.
	 */
	protected void clearAllPoints() {
		// Function should be called in the beginning of each turn!!! If no station is built
		// then we can set the used points to null
		ownerPoints.clear();

		for(Iterator<Entry<String, Integer>> iter = startStationPoints.entries().iterator(); iter.hasNext();) {
			Entry<String, Integer> e = iter.next();
			if(e.value == 0)
				iter.remove();
		}

		isStationBuild.clear();
		neededScanPower.clear();
		scanPower.clear();
		shipPort.clear();
	}

	/**
	 * @return true if a star is present
	 */
	public boolean isSunSystem() {
		return sunSystem;
	}

	/**
	 * Returns whether a system was scanned by
	 * @param race
	 * @return true if yes
	 */
	public boolean getScanned(String race) {
		if(GamePreferences.seeAllofMap)
			return true;

		if(statusMap.containsKey(race)) {
			return statusMap.get(race).getValue() >= DiscoverStatus.DISCOVER_STATUS_SCANNED.getValue();
		} else
			return false;
	}
	/**
	 * Returns whether a system is known by
	 * @param race
	 * @return true if yes
	 */
	public boolean getKnown(String race) {
		if(GamePreferences.seeAllofMap)
			return true;

		if(statusMap.containsKey(race)) {
			return statusMap.get(race).getValue() >= DiscoverStatus.DISCOVER_STATUS_KNOWN.getValue();
		} else
			return false;
	}
	/**
	 * Returns whether a system is fully known (including planets) by
	 * @param race
	 * @return true if yes
	 */
	public boolean getFullKnown(String race) {
		if(GamePreferences.seeAllofMap)
			return true;

		if(statusMap.containsKey(race)) {
			return statusMap.get(race).getValue() >= DiscoverStatus.DISCOVER_STATUS_FULL_KNOWN.getValue();
		} else
			return false;
	}
	public DiscoverStatus getDiscoverStatus(String race) {
		if(GamePreferences.seeAllofMap)
			return DiscoverStatus.DISCOVER_STATUS_FULL_KNOWN;

		if(statusMap.containsKey(race)) {
			return statusMap.get(race);
		} else
			return DiscoverStatus.DISCOVER_STATUS_NONE;
	}
	/**
	 * Returns whether a major race possesses a functioning shipyard (or outpost) in this sector
	 * @param race ID
	 * @return true if yes
	 */
	public boolean getShipPort(String race) {
		return shipPort.contains(race);
	}

	/**
	 * @param type
	 * @param race if empty string, returns specified station type of any race, otherwise of that race
	 * @return null if none found
	 */
	public Ships getStation(ShipType type, String race){
		if(race == "") {
			for(Iterator<Entry<String, ShipMap>> iter = ships.entries().iterator(); iter.hasNext();) {
				Entry<String, ShipMap> e = iter.next();
				return e.value.findShipOfType(type);
			}
		} else {
			if(ships.containsKey(race)) {
				ShipMap map = ships.get(race);
				return map.findShipOfType(type);
			}
		}
		return null;
	}
	/**
	 * This function returns if
	 * @param race has a station in the current sector
	 * @return null if none found
	 */
	public Ships getStation(String race){
		Ships outpost = getStation(ShipType.OUTPOST, race);
		Ships starbase = getStation(ShipType.STARBASE, race);
		if(outpost != null)
			return outpost;
		else
			return starbase;
	}
	public Ships getStation(ShipType type) {
		return getStation(type, "");
	}
	public Ships getStation() {
		return getStation("");
	}
	/**
	 * Returns the info about race if it has one ore more ships in the sector
	 * @param race ID
	 * @param stationsAsShips will return false for the owner of the station
	 * unless the owner race also has non-station (neither outpost nor starbase) ships in this sector
	 * @return
	 */
	public boolean getOwnerOfShip(String race, boolean stationsAsShips) {
		if(ships.containsKey(race)) {
			if(stationsAsShips)
				return true;
			else {
				ShipMap map = ships.get(race);
				for(Iterator<Entry<Integer, Ships>> iter = map.getShipMap().entries().iterator(); iter.hasNext();)
					if(!iter.next().value.isStation())
						return true;
			}
		}
		return false;
	}
	public ObjectMap<String, ShipMap> getShipsInSector() {
		return ships;
	}
	/**
	 * @return true if there are ships present in the sector
	 */
	public boolean getIsShipInSector() {
		return ships.size != 0;
	}
	/**
	 * Returns if a major race builds a station in the sector
	 * @param race ID
	 * @return
	 */
	public boolean getIsStationBuilding(String race) {
		return isStationBuild.containsKey(race);
	}
	public ShipOrder stationWork(String race) {
		if(getIsStationBuilding(race))
			return isStationBuild.get(race);
		return ShipOrder.NONE;
	}
	/**
	 * Returns the number of points needed for race to complete station building in this sector
	 * @param race ID
	 * @return
	 */
	public int getNeededStationPoints(String race) {
		if(neededStationPoints.containsKey(race))
			return neededStationPoints.get(race);
		return 0;
	}
	/**
	 * Returns the number of points needed for race to start building a station in this sector
	 * @param race ID
	 * @return
	 */
	public int getStartStationPoints(String race) {
		if(startStationPoints.containsKey(race))
			return startStationPoints.get(race);
		return 0;
	}
	/**
	 * Returns the scan power of the major race in this sector
	 * @param race
	 * @return
	 */
	public int getScanPower(String race)
	{
		return getScanPower(race, true);
	}
	public int getScanPower(String race, boolean withShips) {
		if(GamePreferences.seeAllofMap)
			return 200;
		int scanPowerDueToShipNumber = 0;
		if(withShips) {
			Race r = resourceManager.getRaceController().getRace(race);
			for(Iterator<Entry<String, ShipMap>> iter = ships.entries().iterator(); iter.hasNext();) {
				Entry<String, ShipMap> e = iter.next();
				if(e.key == r.getRaceId() || r.getAgreement(e.key).getType() >= DiplomaticAgreement.ALLIANCE.getType()) {
					scanPowerDueToShipNumber += e.value.getSize();
					for(Iterator<Entry<Integer, Ships>> iter2 = e.value.getShipMap().entries().iterator(); iter2.hasNext();)
						scanPowerDueToShipNumber += iter2.next().value.getFleetSize();
				}
			}
		}
		if(scanPower.containsKey(race))
			scanPowerDueToShipNumber += scanPower.get(race);
		return scanPowerDueToShipNumber;
	}
	/**
	 * This function returns the needed scan power to reveal the ships of
	 * @param race major race in this sector
	 * @return the value of the needed scan power
	 */
	public int getNeededScanPower(String race) {
		return neededScanPower.get(race, Integer.MAX_VALUE);
	}
	/**
	 * This function returns a possible anomaly
	 * @return anomaly or null if none exist
	 */
	public Anomaly getAnomaly() {
		return anomaly;
	}
	/**
	 * This function sets a sun into the sector
	 * @param is
	 */
	public void setSunsystem(boolean is) {
		sunSystem = is;
	}
	/**
	 * Sets whether a major race has scanned this sector
	 * @param race race id
	 */
	public void setScanned(String race) {
		if(getScanned(race) == false)
			statusMap.put(race, DiscoverStatus.DISCOVER_STATUS_SCANNED);
	}
	/**
	 * Sets whether a major race knows the name of the sector
	 * @param race race id
	 */
	public void setKnown(String race) {
		if(getKnown(race) == false)
			statusMap.put(race, DiscoverStatus.DISCOVER_STATUS_KNOWN);
	}
	/**
	 * Sets whether a major race knows the sector including planets
	 * @param race race id
	 */
	public void setFullKnown(String race) {
		statusMap.put(race, DiscoverStatus.DISCOVER_STATUS_FULL_KNOWN);
	}
	private boolean StationBuildContinuable(String race){
		return (getOwnerId() == "") || (getOwnerId() == race) || getIsStationBuilding(race);
	}
	/**
	 * Is station buildable in this sector by race according to whatever station exists ?
	 * @param order
	 * @param race
	 * @return true if yes, false otherwise
	 */
	public boolean isStationBuildable(ShipOrder order, String race) {
		if(order == ShipOrder.BUILD_OUTPOST && getStation() == null)
			return StationBuildContinuable(race);
		if(order == ShipOrder.BUILD_STARBASE && getStation(ShipType.OUTPOST,  race) != null)
			return StationBuildContinuable(race);
		if((order == ShipOrder.UPGRADE_OUTPOST && getStation(ShipType.OUTPOST, race) != null)
			|| (order == ShipOrder.UPGRADE_STARBASE && getStation(ShipType.STARBASE, race) != null)) {
			Major major = (Major)resourceManager.getRaceController().getRace(race);
			ShipType type = (order == ShipOrder.UPGRADE_OUTPOST) ? ShipType.OUTPOST : ShipType.STARBASE;
			//int bestBuildableID = major.get
			// TODO: continue race stuff
		}
		return false;
	}

	public boolean isFree() {
		return ownerID == null;
	}
	//TODO: rest
}
